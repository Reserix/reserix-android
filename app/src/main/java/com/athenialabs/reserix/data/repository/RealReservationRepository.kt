package com.athenialabs.reserix.data.repository

import com.athenialabs.reserix.core.config.AppEnvironment
import com.athenialabs.reserix.data.remote.api.ReserixApiService
import com.athenialabs.reserix.data.remote.core.ApiResultParser
import com.athenialabs.reserix.data.remote.dto.CreateReservationRequestDto
import com.athenialabs.reserix.data.remote.mapper.RemoteMappers
import com.athenialabs.reserix.domain.model.Reservation
import com.athenialabs.reserix.domain.model.ReservationDraft
import com.athenialabs.reserix.domain.model.ReservationStatus
import com.athenialabs.reserix.domain.repository.ReservationRepository
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

private const val RESERVATIONS_TTL_MS = 60 * 1000L

class RealReservationRepository @Inject constructor(
    private val api: ReserixApiService,
    private val parser: ApiResultParser,
    private val mappers: RemoteMappers,
    private val environment: AppEnvironment,
    private val fallbackRepository: MockReservationRepository
) : ReservationRepository {

    private val localCache = mutableListOf<Reservation>()
    private var localCacheAt: Long = 0L

    override fun getReservations(): List<Reservation> = runBlocking {
        if (localCache.isNotEmpty() && isFresh(localCacheAt, RESERVATIONS_TTL_MS)) {
            return@runBlocking localCache.toList()
        }

        val remoteReservations = runCatching {
            mappers.reservationList(
                parser.body(api.getMyReservations())
            )
        }.getOrElse {
            if (environment.allowMockFallback) {
                if (localCache.isNotEmpty()) localCache.toList() else fallbackRepository.getReservations()
            } else {
                throw it
            }
        }

        if (remoteReservations.isNotEmpty()) {
            localCache.clear()
            localCache.addAll(remoteReservations)
            localCacheAt = System.currentTimeMillis()
        }

        if (localCache.isEmpty() && environment.allowMockFallback) {
            fallbackRepository.getReservations()
        } else {
            localCache.toList()
        }
    }

    override fun addReservation(
        reservation: Reservation
    ) {
        localCache.removeAll { it.id == reservation.id }
        localCache.add(0, reservation)
        localCacheAt = System.currentTimeMillis()
        fallbackRepository.addReservation(reservation)
    }

    override fun createReservation(
        draft: ReservationDraft,
        status: ReservationStatus
    ): Reservation = runBlocking {
        val seatIds = resolveSeatIds(draft)

        val reservation = runCatching {
            mappers.reservation(
                element = parser.body(
                    api.createReservation(
                        CreateReservationRequestDto(
                            screeningId = draft.screeningId,
                            seatIds = seatIds
                        )
                    )
                ),
                fallbackDraft = draft
            )
        }.getOrElse {
            if (environment.allowMockFallback) {
                fallbackRepository.createReservation(
                    draft = draft,
                    status = status
                )
            } else {
                throw it
            }
        }

        addReservation(reservation)
        reservation
    }

    private suspend fun resolveSeatIds(draft: ReservationDraft): List<Long> {
        val seats = runCatching {
            mappers.seatList(
                element = parser.body(api.getSeats(draft.screeningId)),
                screeningId = draft.screeningId
            )
        }.getOrDefault(emptyList())

        if (seats.isEmpty()) {
            return draft.seatLabels.mapIndexed { index, _ ->
                draft.screeningId * 1000L + index + 1
            }
        }

        val byLabel = seats.associateBy { seat ->
            "${seat.row}${seat.number}"
        }

        return draft.seatLabels.mapNotNull { label ->
            byLabel[label.trim()]?.id
        }.ifEmpty {
            draft.seatLabels.mapIndexed { index, _ ->
                draft.screeningId * 1000L + index + 1
            }
        }
    }

    private fun isFresh(
        loadedAt: Long,
        ttlMs: Long
    ): Boolean {
        return loadedAt > 0L && System.currentTimeMillis() - loadedAt < ttlMs
    }
}
