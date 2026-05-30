package com.athenialabs.reserix.ui.movies

import androidx.lifecycle.ViewModel
import com.athenialabs.reserix.domain.model.Movie
import com.athenialabs.reserix.domain.model.Screening
import com.athenialabs.reserix.domain.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MovieViewModel @Inject constructor(
    private val movieRepository: MovieRepository
) : ViewModel() {

    fun getMovies(): List<Movie> {
        return movieRepository.getMovies()
    }

    fun getMovieById(
        movieId: Long
    ): Movie? {
        return movieRepository.getMovieById(movieId)
    }

    fun getScreeningById(
        screeningId: Long
    ): Screening? {
        return movieRepository.getScreeningById(screeningId)
    }

    fun getScreeningsByMovieId(
        movieId: Long
    ): List<Screening> {
        return movieRepository.getScreeningsByMovieId(movieId)
    }
}