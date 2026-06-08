package com.athenialabs.reserix.data.repository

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
    private val mappers: RemoteMappers
) : ReservationRepository {

    private val localCache = mutableListOf<Reservation>()
    private var localCacheAt: Long = 0L

    override fun getReservations(): List<Reservation> = runBlocking {
        if (localCache.isNotEmpty() && isFresh(localCacheAt, RESERVATIONS_TTL_MS)) {
            return@runBlocking localCache.toList()
        }

        val remoteReservations = mappers.reservationList(
            parser.body(api.getMyReservations())
        )

        localCache.clear()
        localCache.addAll(remoteReservations)
        localCacheAt = System.currentTimeMillis()

        localCache.toList()
    }

    override fun addReservation(
        reservation: Reservation
    ) {
        localCache.removeAll { it.id == reservation.id }
        localCache.add(0, reservation)
        localCacheAt = System.currentTimeMillis()
    }

    override fun createReservation(
        draft: ReservationDraft,
        status: ReservationStatus
    ): Reservation = runBlocking {
        val seatIds = resolveSeatIds(draft)

        val reservation = mappers.reservation(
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

        addReservation(reservation)
        reservation
    }

    private suspend fun resolveSeatIds(draft: ReservationDraft): List<Long> {
        val seats = mappers.seatList(
            element = parser.body(api.getSeats(draft.screeningId)),
            screeningId = draft.screeningId
        )

        val byLabel = seats.associateBy { seat ->
            "${seat.row}${seat.number}"
        }

        val seatIds = draft.seatLabels.mapNotNull { label ->
            byLabel[label.trim()]?.id
        }

        if (seatIds.size != draft.seatLabels.size) {
            throw IllegalStateException("One or more selected seats are no longer available. Please refresh the seat map.")
        }

        return seatIds
    }

    private fun isFresh(
        loadedAt: Long,
        ttlMs: Long
    ): Boolean {
        return loadedAt > 0L && System.currentTimeMillis() - loadedAt < ttlMs
    }
}
