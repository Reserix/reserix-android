package com.athenialabs.reserix.domain.repository

import com.athenialabs.reserix.domain.model.Reservation
import com.athenialabs.reserix.domain.model.ReservationDraft
import com.athenialabs.reserix.domain.model.ReservationStatus

interface ReservationRepository {

    fun getReservations(): List<Reservation>

    fun addReservation(
        reservation: Reservation
    )

    fun createReservation(
        draft: ReservationDraft,
        status: ReservationStatus
    ): Reservation
}
