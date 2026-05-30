package com.athenialabs.reserix.domain.model

data class ReservationDraft(
    val screeningId: Long,
    val movieId: Long,
    val movieTitle: String,
    val theaterName: String,
    val roomName: String,
    val startTime: String,
    val seatLabels: List<String>,
    val totalPrice: Int
)
