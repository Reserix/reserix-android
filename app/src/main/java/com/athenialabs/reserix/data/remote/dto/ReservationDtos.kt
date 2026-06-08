package com.athenialabs.reserix.data.remote.dto

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class CreateReservationRequestDto(
    val screeningId: Long,
    val seatIds: List<Long>
)

data class ReservationDto(
    val id: Long? = null,
    val reservationId: Long? = null,
    val userId: Long? = null,
    val screeningId: Long? = null,
    val movieId: Long? = null,
    @SerializedName(value = "movieName", alternate = ["movieTitle", "title"])
    val movieName: String? = null,
    val theaterName: String? = null,
    val roomName: String? = null,
    @SerializedName(value = "startTime", alternate = ["startsAt", "screeningTime", "scheduledAt"])
    val startTime: String? = null,
    val endTime: String? = null,
    val seats: JsonElement? = null,
    val seatLabels: List<String>? = null,
    val status: String? = null,
    val totalPrice: Int? = null,
    val expiresAt: String? = null,
    val expireAt: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)
