package com.athenialabs.reserix.data.remote.dto

import com.google.gson.annotations.SerializedName

data class MovieDto(
    val id: Long? = null,
    @SerializedName(value = "title", alternate = ["name", "movieTitle"])
    val title: String? = null,
    @SerializedName(value = "description", alternate = ["overview", "synopsis"])
    val description: String? = null,
    val genre: Any? = null,
    @SerializedName(value = "durationMinutes", alternate = ["duration", "runtime", "runtimeMinutes"])
    val durationMinutes: Int? = null,
    @SerializedName(value = "rating", alternate = ["score", "imdbRating"])
    val rating: Double? = null,
    @SerializedName(value = "posterUrl", alternate = ["poster", "thumbnailUrl", "thumbnail", "imageUrl"])
    val posterUrl: String? = null,
    @SerializedName(value = "releaseYear", alternate = ["year"])
    val releaseYear: Int? = null,
    @SerializedName(value = "ageRating", alternate = ["rated", "certification"])
    val ageRating: String? = null,
    val language: String? = null,
    val director: String? = null,
    val createdAt: String? = null
)

data class TheaterDto(
    val id: Long? = null,
    val name: String? = null,
    val address: String? = null,
    val city: String? = null
)

data class RoomDto(
    val id: Long? = null,
    val theaterId: Long? = null,
    val name: String? = null,
    @SerializedName(value = "totalSeats", alternate = ["seatCount", "capacity"])
    val totalSeats: Int? = null,
    val rows: Int? = null,
    val rowCount: Int? = null,
    val columns: Int? = null,
    val columnCount: Int? = null
)

data class ScreeningDto(
    val id: Long? = null,
    val movieId: Long? = null,
    val theaterId: Long? = null,
    val roomId: Long? = null,
    val movieTitle: String? = null,
    val theaterName: String? = null,
    val roomName: String? = null,
    @SerializedName(value = "startsAt", alternate = ["startTime", "startAt", "screeningTime", "scheduledAt"])
    val startsAt: String? = null,
    @SerializedName(value = "endsAt", alternate = ["endTime", "endAt"])
    val endsAt: String? = null,
    @SerializedName(value = "priceMin", alternate = ["minPrice", "basePrice", "price"])
    val priceMin: Int? = null,
    @SerializedName(value = "priceMax", alternate = ["maxPrice"])
    val priceMax: Int? = null,
    val availableSeats: Int? = null,
    val totalSeats: Int? = null,
    val status: String? = null,
    val seatPrices: Map<String, Int>? = null
)
