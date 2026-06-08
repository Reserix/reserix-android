package com.athenialabs.reserix.ui.reservation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val RESERVATION_CACHE_TTL_MS = 60 * 1000L
private const val SEAT_CACHE_TTL_MS = 15 * 1000L

@HiltViewModel
class ReservationViewModel @Inject constructor(
    private val reservationRepository: ReservationRepository,
    private val seatRepository: SeatRepository
) : ViewModel() {

    var currentDraft: ReservationDraft? = null
        private set

    var uiState by mutableStateOf(ReservationUiState(isInitialLoading = true))
        private set

    private val seatsByScreeningId = mutableStateMapOf<Long, List<Seat>>()
    private val seatLoadedAtByScreeningId = mutableMapOf<Long, Long>()
    private val seatLoadingByScreeningId = mutableStateMapOf<Long, Boolean>()
    private val seatErrorByScreeningId = mutableStateMapOf<Long, String?>()
    private val seatJobs = mutableMapOf<Long, Job>()

    private var reservationsLoadedAt: Long = 0L
    private var reservationsJob: Job? = null

    val reservations: List<Reservation>
        get() = uiState.reservations

    fun requestReservationsIfNeeded(
        force: Boolean = false
    ) {
        val hasCache = uiState.reservations.isNotEmpty()
        val cacheFresh = hasCache && System.currentTimeMillis() - reservationsLoadedAt < RESERVATION_CACHE_TTL_MS

        if (!force && cacheFresh) return
        if (reservationsJob?.isActive == true) return

        reservationsJob = viewModelScope.launch {
            uiState = uiState.copy(
                isInitialLoading = !hasCache,
                isRefreshing = hasCache,
                errorMessage = null
            )

            val result = withContext(Dispatchers.IO) {
                runCatching { reservationRepository.getReservations() }
            }

            result.onSuccess { reservations ->
                reservationsLoadedAt = System.currentTimeMillis()
                uiState = uiState.copy(
                    reservations = reservations,
                    isInitialLoading = false,
                    isRefreshing = false,
                    errorMessage = null
                )
            }.onFailure { throwable ->
                uiState = uiState.copy(
                    isInitialLoading = false,
                    isRefreshing = false,
                    errorMessage = throwable.toUserMessage()
                )
            }
        }
    }

    fun refreshReservations() {
        requestReservationsIfNeeded(force = true)
    }

    fun clearUserData() {
        currentDraft = null
        reservationsLoadedAt = 0L
        reservationsJob?.cancel()
        uiState = ReservationUiState(isInitialLoading = false)
    }

    fun requestSeats(
        screeningId: Long,
        force: Boolean = false
    ) {
        val cached = seatsByScreeningId[screeningId]
        val loadedAt = seatLoadedAtByScreeningId[screeningId] ?: 0L
        val cacheFresh = !cached.isNullOrEmpty() && System.currentTimeMillis() - loadedAt < SEAT_CACHE_TTL_MS

        if (!force && cacheFresh) return
        if (seatJobs[screeningId]?.isActive == true) return

        seatJobs[screeningId] = viewModelScope.launch {
            seatLoadingByScreeningId[screeningId] = cached.isNullOrEmpty()
            seatErrorByScreeningId[screeningId] = null

            val result = withContext(Dispatchers.IO) {
                runCatching { seatRepository.getSeats(screeningId) }
            }

            result.onSuccess { seats ->
                seatLoadedAtByScreeningId[screeningId] = System.currentTimeMillis()
                seatsByScreeningId[screeningId] = seats
                seatErrorByScreeningId[screeningId] = null
            }.onFailure { throwable ->
                seatErrorByScreeningId[screeningId] = throwable.toUserMessage()
            }

            seatLoadingByScreeningId[screeningId] = false
        }
    }

    fun getSeats(
        screeningId: Long
    ): List<Seat> {
        return seatsByScreeningId[screeningId].orEmpty()
    }

    fun isSeatLoading(
        screeningId: Long
    ): Boolean {
        return seatLoadingByScreeningId[screeningId] == true
    }

    fun getSeatError(
        screeningId: Long
    ): String? {
        return seatErrorByScreeningId[screeningId]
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

        updateSeatStatusLocalFirst(
            screeningId = screening.id,
            seatLabels = normalizedSeatLabels,
            status = SeatStatus.PENDING
        )
    }

    fun confirm() {
        val draft = currentDraft ?: return

        updateSeatStatusLocalFirst(
            screeningId = draft.screeningId,
            seatLabels = draft.seatLabels,
            status = SeatStatus.CONFIRMED
        )

        currentDraft = null

        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                reservationRepository.createReservation(
                    draft = draft,
                    status = ReservationStatus.CONFIRMED
                )
            }

            withContext(Dispatchers.Main) {
                requestReservationsIfNeeded(force = true)
            }
        }
    }

    fun cancel() {
        val draft = currentDraft ?: return

        updateSeatStatusLocalFirst(
            screeningId = draft.screeningId,
            seatLabels = draft.seatLabels,
            status = SeatStatus.AVAILABLE
        )

        currentDraft = null
    }

    fun fail() {
        val draft = currentDraft ?: return

        updateSeatStatusLocalFirst(
            screeningId = draft.screeningId,
            seatLabels = draft.seatLabels,
            status = SeatStatus.AVAILABLE
        )

        currentDraft = null

        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                reservationRepository.createReservation(
                    draft = draft,
                    status = ReservationStatus.FAILED
                )
            }

            withContext(Dispatchers.Main) {
                requestReservationsIfNeeded(force = true)
            }
        }
    }

    private fun updateSeatStatusLocalFirst(
        screeningId: Long,
        seatLabels: List<String>,
        status: SeatStatus
    ) {
        val normalizedSeatLabels = seatLabels
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val currentSeats = seatsByScreeningId[screeningId].orEmpty()
        if (currentSeats.isNotEmpty()) {
            val labels = normalizedSeatLabels.toSet()
            seatsByScreeningId[screeningId] = currentSeats.map { seat ->
                val label = "${seat.row}${seat.number}"
                if (label in labels) seat.copy(status = status) else seat
            }
        }

        seatRepository.updateSeatStatus(
            screeningId = screeningId,
            seatLabels = normalizedSeatLabels,
            status = status
        )
    }

    private fun Throwable.toUserMessage(): String {
        return message?.takeIf { it.isNotBlank() }
            ?: "Unable to load data. Please try again."
    }
}

data class ReservationUiState(
    val reservations: List<Reservation> = emptyList(),
    val isInitialLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)
