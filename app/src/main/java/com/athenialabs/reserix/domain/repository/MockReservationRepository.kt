package com.athenialabs.reserix.data.repository

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.athenialabs.reserix.data.mock.MockData
import com.athenialabs.reserix.domain.model.Reservation
import com.athenialabs.reserix.domain.repository.ReservationRepository
import javax.inject.Inject

class MockReservationRepository @Inject constructor() : ReservationRepository {

    override val reservations: SnapshotStateList<Reservation> =
        mutableStateListOf<Reservation>().apply {
            addAll(MockData.reservations)
        }

    override fun addReservation(
        reservation: Reservation
    ) {
        reservations.add(
            0,
            reservation
        )
    }
}