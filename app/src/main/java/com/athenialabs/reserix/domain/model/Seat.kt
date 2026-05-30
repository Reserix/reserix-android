package com.athenialabs.reserix.domain.model

data class Seat(
    val id: Long,
    val row: String,
    val number: Int,
    val type: SeatType,
    val status: SeatStatus
)

enum class SeatType {
    STANDARD,
    PREMIUM,
    VIP,
    DISABLED
}

enum class SeatStatus {
    AVAILABLE,
    SELECTED,
    PENDING,
    CONFIRMED,
    DISABLED
}