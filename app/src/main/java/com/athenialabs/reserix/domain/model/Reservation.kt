package com.athenialabs.reserix.domain.model

data class Reservation(
    val id: Long,
    val movieTitle: String,
    val theaterName: String,
    val roomName: String,
    val startTime: String,
    val seats: List<String>,
    val totalPrice: Int,
    val status: ReservationStatus
)

enum class ReservationStatus {
    PENDING,
    CONFIRMED,
    CANCELED,
    EXPIRED,
    FAILED
}