package com.athenialabs.reserix.data.repository

import androidx.compose.runtime.mutableStateListOf
import com.athenialabs.reserix.domain.model.Seat
import com.athenialabs.reserix.domain.model.SeatStatus
import com.athenialabs.reserix.domain.model.SeatType
import com.athenialabs.reserix.domain.repository.SeatRepository
import javax.inject.Inject

class MockSeatRepository @Inject constructor() : SeatRepository {

    private val seatMaps = mutableMapOf<Long, MutableList<Seat>>()

    override fun getSeats(
        screeningId: Long
    ): List<Seat> {
        return getMutableSeats(screeningId)
    }

    private fun getMutableSeats(
        screeningId: Long
    ): MutableList<Seat> {
        return seatMaps.getOrPut(screeningId) {
            mutableStateListOf<Seat>().apply {
                addAll(createSeatsForScreening(screeningId))
            }
        }
    }

    override fun updateSeatStatus(
        screeningId: Long,
        seatLabels: List<String>,
        status: SeatStatus
    ) {
        val seats = getMutableSeats(screeningId)

        seatLabels.forEach { label ->
            val normalizedLabel = label.trim()

            val index = seats.indexOfFirst { seat ->
                "${seat.row}${seat.number}" == normalizedLabel
            }

            if (index >= 0) {
                seats[index] = seats[index].copy(
                    status = status
                )
            }
        }
    }

    private fun createSeatsForScreening(
        screeningId: Long
    ): List<Seat> {
        val rows = listOf("A", "B", "C", "D", "E", "F", "G", "H")

        return buildList {
            rows.forEachIndexed { rowIndex, row ->
                for (number in 1..10) {
                    add(
                        Seat(
                            id = screeningId * 1000L + rowIndex * 10L + number,
                            row = row,
                            number = number,
                            type = when (row) {
                                "E", "F" -> SeatType.PREMIUM
                                "G" -> SeatType.VIP
                                else -> SeatType.STANDARD
                            },
                            status = getInitialSeatStatus(
                                screeningId = screeningId,
                                row = row,
                                number = number
                            )
                        )
                    )
                }
            }
        }
    }

    private fun getInitialSeatStatus(
        screeningId: Long,
        row: String,
        number: Int
    ): SeatStatus {
        val seed = ((screeningId * 31) + (row.first().code * 7) + number) % 17

        if (row == "H" && number == 10) {
            return SeatStatus.DISABLED
        }

        return when {
            seed == 0L || seed == 3L -> SeatStatus.CONFIRMED
            seed == 6L -> SeatStatus.PENDING
            else -> SeatStatus.AVAILABLE
        }
    }
}
