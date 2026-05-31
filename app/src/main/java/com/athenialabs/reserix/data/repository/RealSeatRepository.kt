package com.athenialabs.reserix.data.repository

import com.athenialabs.reserix.core.config.AppEnvironment
import com.athenialabs.reserix.data.remote.api.ReserixApiService
import com.athenialabs.reserix.data.remote.core.ApiResultParser
import com.athenialabs.reserix.data.remote.mapper.RemoteMappers
import com.athenialabs.reserix.domain.model.Seat
import com.athenialabs.reserix.domain.model.SeatStatus
import com.athenialabs.reserix.domain.repository.SeatRepository
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

private const val SEATS_TTL_MS = 15 * 1000L

class RealSeatRepository @Inject constructor(
    private val api: ReserixApiService,
    private val parser: ApiResultParser,
    private val mappers: RemoteMappers,
    private val environment: AppEnvironment,
    private val fallbackRepository: MockSeatRepository
) : SeatRepository {

    private val localOverrides = mutableMapOf<Long, MutableMap<String, SeatStatus>>()
    private val seatCache = mutableMapOf<Long, List<Seat>>()
    private val seatCacheAt = mutableMapOf<Long, Long>()

    override fun getSeats(
        screeningId: Long
    ): List<Seat> = runBlocking {
        val cachedSeats = seatCache[screeningId]
        val cachedAt = seatCacheAt[screeningId] ?: 0L

        val baseSeats = if (!cachedSeats.isNullOrEmpty() && isFresh(cachedAt, SEATS_TTL_MS)) {
            cachedSeats
        } else {
            runCatching {
                mappers.seatList(
                    element = parser.body(api.getSeats(screeningId)),
                    screeningId = screeningId
                )
            }.getOrElse {
                if (environment.allowMockFallback) {
                    cachedSeats ?: fallbackRepository.getSeats(screeningId)
                } else {
                    throw it
                }
            }.also { seats ->
                if (seats.isNotEmpty()) {
                    seatCache[screeningId] = seats
                    seatCacheAt[screeningId] = System.currentTimeMillis()
                }
            }
        }

        applyOverrides(
            screeningId = screeningId,
            seats = baseSeats
        )
    }

    override fun updateSeatStatus(
        screeningId: Long,
        seatLabels: List<String>,
        status: SeatStatus
    ) {
        fallbackRepository.updateSeatStatus(
            screeningId = screeningId,
            seatLabels = seatLabels,
            status = status
        )

        val overrides = localOverrides.getOrPut(screeningId) {
            mutableMapOf()
        }

        seatLabels.forEach { label ->
            val normalized = label.trim()
            if (normalized.isNotBlank()) {
                overrides[normalized] = status
            }
        }

        seatCache[screeningId]?.let { cached ->
            seatCache[screeningId] = applyOverrides(
                screeningId = screeningId,
                seats = cached
            )
            seatCacheAt[screeningId] = System.currentTimeMillis()
        }
    }

    private fun applyOverrides(
        screeningId: Long,
        seats: List<Seat>
    ): List<Seat> {
        val overrides = localOverrides[screeningId].orEmpty()

        return seats.map { seat ->
            val label = "${seat.row}${seat.number}"
            val overrideStatus = overrides[label]
            if (overrideStatus == null) seat else seat.copy(status = overrideStatus)
        }
    }

    private fun isFresh(
        loadedAt: Long,
        ttlMs: Long
    ): Boolean {
        return loadedAt > 0L && System.currentTimeMillis() - loadedAt < ttlMs
    }
}
