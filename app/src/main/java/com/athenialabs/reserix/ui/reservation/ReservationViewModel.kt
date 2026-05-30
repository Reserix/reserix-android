package com.athenialabs.reserix.ui.reservation

import androidx.lifecycle.ViewModel
import com.athenialabs.reserix.domain.model.Movie
import com.athenialabs.reserix.domain.model.Reservation
import com.athenialabs.reserix.domain.model.ReservationDraft
import com.athenialabs.reserix.domain.model.ReservationStatus
import com.athenialabs.reserix.domain.model.Screening
import com.athenialabs.reserix.domain.model.Seat
import com.athenialabs.reserix.domain.model.SeatStatus
import com.athenialabs.reserix.domain.repository.ReservationRepository
import com.athenialabs.reserix.domain.repository.SeatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ReservationViewModel @Inject constructor(
    private val reservationRepository: ReservationRepository,
    private val seatRepository: SeatRepository
) : ViewModel() {

    var currentDraft: ReservationDraft? = null
        private set

    val reservations: List<Reservation>
        get() = reservationRepository.reservations

    fun getSeats(
        screeningId: Long
    ): List<Seat> {
        return seatRepository.getSeats(screeningId)
    }

    fun createDraft(
        movie: Movie,
        screening: Screening,
        seatLabels: List<String>,
        totalPrice: Int
    ) {
        val normalizedSeatLabels = seatLabels
            .map { it.trim() }
            .filter { it.isNotBlank() }

        currentDraft = ReservationDraft(
            screeningId = screening.id,
            movieId = movie.id,
            movieTitle = movie.title,
            theaterName = screening.theaterName,
            roomName = screening.roomName,
            startTime = screening.startTime,
            seatLabels = normalizedSeatLabels,
            totalPrice = totalPrice
        )

        seatRepository.updateSeatStatus(
            screeningId = screening.id,
            seatLabels = normalizedSeatLabels,
            status = SeatStatus.PENDING
        )
    }

    fun confirm() {
        val draft = currentDraft ?: return

        reservationRepository.addReservation(
            Reservation(
                id = System.currentTimeMillis(),
                movieTitle = draft.movieTitle,
                theaterName = draft.theaterName,
                roomName = draft.roomName,
                startTime = draft.startTime,
                seats = draft.seatLabels,
                totalPrice = draft.totalPrice,
                status = ReservationStatus.CONFIRMED
            )
        )

        seatRepository.updateSeatStatus(
            screeningId = draft.screeningId,
            seatLabels = draft.seatLabels,
            status = SeatStatus.CONFIRMED
        )

        currentDraft = null
    }

    fun cancel() {
        val draft = currentDraft ?: return

        seatRepository.updateSeatStatus(
            screeningId = draft.screeningId,
            seatLabels = draft.seatLabels,
            status = SeatStatus.AVAILABLE
        )

        currentDraft = null
    }

    fun fail() {
        val draft = currentDraft ?: return

        reservationRepository.addReservation(
            Reservation(
                id = System.currentTimeMillis(),
                movieTitle = draft.movieTitle,
                theaterName = draft.theaterName,
                roomName = draft.roomName,
                startTime = draft.startTime,
                seats = draft.seatLabels,
                totalPrice = draft.totalPrice,
                status = ReservationStatus.FAILED
            )
        )

        seatRepository.updateSeatStatus(
            screeningId = draft.screeningId,
            seatLabels = draft.seatLabels,
            status = SeatStatus.AVAILABLE
        )

        currentDraft = null
    }
}
