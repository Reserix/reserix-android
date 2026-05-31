package com.athenialabs.reserix.data.repository

import com.athenialabs.reserix.data.mock.MockData
import com.athenialabs.reserix.domain.model.Movie
import com.athenialabs.reserix.domain.model.Screening
import com.athenialabs.reserix.domain.repository.MovieRepository
import javax.inject.Inject

class MockMovieRepository @Inject constructor() : MovieRepository {

    override fun getMovies(): List<Movie> {
        return MockData.movies
    }

    override fun getMovieById(
        movieId: Long
    ): Movie? {
        return MockData.movies.firstOrNull {
            it.id == movieId
        }
    }

    override fun getScreeningsByMovieId(
        movieId: Long
    ): List<Screening> {
        return MockData.screenings.filter {
            it.movieId == movieId
        }
    }

    override fun getScreeningById(
        screeningId: Long
    ): Screening? {
        return MockData.screenings.firstOrNull {
            it.id == screeningId
        }
    }
}