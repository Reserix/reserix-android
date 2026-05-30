package com.athenialabs.reserix.domain.repository

import com.athenialabs.reserix.domain.model.Movie
import com.athenialabs.reserix.domain.model.Screening

interface MovieRepository {

    fun getMovies(): List<Movie>

    fun getMovieById(
        movieId: Long
    ): Movie?

    fun getScreeningsByMovieId(
        movieId: Long
    ): List<Screening>

    fun getScreeningById(
        screeningId: Long
    ): Screening?
}