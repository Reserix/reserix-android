package com.athenialabs.reserix.domain.model

data class Movie(
    val id: Long,
    val title: String,
    val description: String,
    val genre: String,
    val durationMinutes: Int,
    val rating: Double,
    val posterUrl: String? = null,
    val releaseYear: Int = 2026,
    val ageRating: String = "PG-13",
    val language: String = "English",
    val director: String = "Reserix Studios"
)
