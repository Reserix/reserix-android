package com.athenialabs.reserix.data.repository

import androidx.compose.runtime.mutableStateListOf
import com.athenialabs.reserix.data.mock.MockData
import com.athenialabs.reserix.domain.model.Reservation
import com.athenialabs.reserix.domain.model.ReservationDraft
import com.athenialabs.reserix.domain.model.ReservationStatus
import com.athenialabs.reserix.domain.repository.ReservationRepository
import javax.inject.Inject

class MockReservationRepository @Inject constructor() : ReservationRepository {

    private val reservationState = mutableStateListOf<Reservation>().apply {
        addAll(MockData.reservations)
    }

    override fun getReservations(): List<Reservation> {
        return reservationState
    }

    override fun addReservation(
        reservation: Reservation
    ) {
        reservationState.add(
            0,
            reservation
        )
    }

    override fun createReservation(
        draft: ReservationDraft,
        status: ReservationStatus
    ): Reservation {
        val reservation = Reservation(
            id = System.currentTimeMillis(),
            movieTitle = draft.movieTitle,
            theaterName = draft.theaterName,
            roomName = draft.roomName,
            startTime = draft.startTime,
            seats = draft.seatLabels,
            totalPrice = draft.totalPrice,
            status = status
        )

        addReservation(reservation)
        return reservation
    }
}
