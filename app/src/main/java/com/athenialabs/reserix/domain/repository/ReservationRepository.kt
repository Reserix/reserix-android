package com.athenialabs.reserix.domain.repository

import androidx.compose.runtime.snapshots.SnapshotStateList
import com.athenialabs.reserix.domain.model.Reservation

interface ReservationRepository {

    val reservations: SnapshotStateList<Reservation>

    fun addReservation(
        reservation: Reservation
    )
}