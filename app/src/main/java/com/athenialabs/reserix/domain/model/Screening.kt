package com.athenialabs.reserix.domain.model

data class Screening(
    val id: Long,
    val movieId: Long,
    val theaterName: String,
    val roomName: String,
    val startTime: String,
    val availableSeats: Int,
    val minPrice: Int,
    val seatPrices: Map<SeatType, Int> = emptyMap()
)
