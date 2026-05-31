package com.athenialabs.reserix.domain.repository

import com.athenialabs.reserix.domain.model.Seat
import com.athenialabs.reserix.domain.model.SeatStatus

interface SeatRepository {

    fun getSeats(
        screeningId: Long
    ): List<Seat>

    fun updateSeatStatus(
        screeningId: Long,
        seatLabels: List<String>,
        status: SeatStatus
    )
}
