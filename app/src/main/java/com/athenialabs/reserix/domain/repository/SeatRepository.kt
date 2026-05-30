package com.athenialabs.reserix.domain.repository

import androidx.compose.runtime.snapshots.SnapshotStateList
import com.athenialabs.reserix.domain.model.Seat
import com.athenialabs.reserix.domain.model.SeatStatus

interface SeatRepository {

    fun getSeats(
        screeningId: Long
    ): SnapshotStateList<Seat>

    fun updateSeatStatus(
        screeningId: Long,
        seatLabels: List<String>,
        status: SeatStatus
    )
}
