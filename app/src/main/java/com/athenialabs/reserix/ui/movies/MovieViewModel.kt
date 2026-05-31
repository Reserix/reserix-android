package com.athenialabs.reserix.ui.movies

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.athenialabs.reserix.domain.model.Movie
import com.athenialabs.reserix.domain.model.Screening
import com.athenialabs.reserix.domain.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val MOVIE_CACHE_TTL_MS = 5 * 60 * 1000L
private const val SCREENING_CACHE_TTL_MS = 90 * 1000L

@HiltViewModel
class MovieViewModel @Inject constructor(
    private val movieRepository: MovieRepository
) : ViewModel() {

    var uiState by mutableStateOf(MovieUiState(isInitialLoading = true))
        private set

    private val movieDetails = mutableStateMapOf<Long, Movie>()
    private val screeningsByMovieId = mutableStateMapOf<Long, List<Screening>>()
    private val screeningsById = mutableStateMapOf<Long, Screening>()
    private val screeningLoadedAtByMovieId = mutableMapOf<Long, Long>()

    private var moviesLoadedAt: Long = 0L
    private var movieLoadJob: Job? = null
    private val screeningLoadJobs = mutableMapOf<Long, Job>()
    private val movieLoadJobs = mutableMapOf<Long, Job>()

    init {
        requestMoviesIfNeeded()
    }

    fun requestMoviesIfNeeded(
        force: Boolean = false
    ) {
        val hasCache = uiState.movies.isNotEmpty()
        val cacheFresh = hasCache && System.currentTimeMillis() - moviesLoadedAt < MOVIE_CACHE_TTL_MS

        if (!force && cacheFresh) return
        if (movieLoadJob?.isActive == true) return

        movieLoadJob = viewModelScope.launch {
            uiState = uiState.copy(
                isInitialLoading = !hasCache,
                isRefreshing = hasCache,
                errorMessage = null
            )

            val result = withContext(Dispatchers.IO) {
                runCatching { movieRepository.getMovies() }
            }

            result.onSuccess { movies ->
                moviesLoadedAt = System.currentTimeMillis()
                movies.forEach { movie ->
                    movieDetails[movie.id] = movie
                }
                uiState = uiState.copy(
                    movies = movies,
                    isInitialLoading = false,
                    isRefreshing = false,
                    errorMessage = null
                )
            }.onFailure { throwable ->
                uiState = uiState.copy(
                    isInitialLoading = false,
                    isRefreshing = false,
                    errorMessage = throwable.toUserMessage()
                )
            }
        }
    }

    fun refreshMovies() {
        requestMoviesIfNeeded(force = true)
    }

    fun getMovies(): List<Movie> {
        return uiState.movies
    }

    fun getMovieById(
        movieId: Long
    ): Movie? {
        return uiState.movies.firstOrNull { it.id == movieId }
            ?: movieDetails[movieId]
    }

    fun requestMovie(
        movieId: Long
    ) {
        if (getMovieById(movieId) != null) return
        if (movieLoadJobs[movieId]?.isActive == true) return

        movieLoadJobs[movieId] = viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { movieRepository.getMovieById(movieId) }
            }

            result.getOrNull()?.let { movie ->
                movieDetails[movie.id] = movie
            }
        }
    }

    fun getScreeningById(
        screeningId: Long
    ): Screening? {
        return screeningsById[screeningId]
            ?: screeningsByMovieId.values
                .asSequence()
                .flatten()
                .firstOrNull { it.id == screeningId }
    }

    fun requestScreeningById(
        screeningId: Long
    ) {
        if (getScreeningById(screeningId) != null) return

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { movieRepository.getScreeningById(screeningId) }
            }

            result.getOrNull()?.let { screening ->
                screeningsById[screening.id] = screening
                requestMovie(screening.movieId)
            }
        }
    }

    fun getScreeningsByMovieId(
        movieId: Long
    ): List<Screening> {
        return screeningsByMovieId[movieId].orEmpty()
    }

    fun requestScreeningsByMovieId(
        movieId: Long,
        force: Boolean = false
    ) {
        val cached = screeningsByMovieId[movieId]
        val loadedAt = screeningLoadedAtByMovieId[movieId] ?: 0L
        val cacheFresh = !cached.isNullOrEmpty() && System.currentTimeMillis() - loadedAt < SCREENING_CACHE_TTL_MS

        if (!force && cacheFresh) return
        if (screeningLoadJobs[movieId]?.isActive == true) return

        screeningLoadJobs[movieId] = viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { movieRepository.getScreeningsByMovieId(movieId) }
            }

            result.getOrNull()?.let { screenings ->
                screeningLoadedAtByMovieId[movieId] = System.currentTimeMillis()
                screeningsByMovieId[movieId] = screenings
                screenings.forEach { screening ->
                    screeningsById[screening.id] = screening
                }
            }
        }
    }

    fun isMovieLoading(): Boolean {
        return uiState.isInitialLoading || uiState.isRefreshing
    }

    private fun Throwable.toUserMessage(): String {
        return message?.takeIf { it.isNotBlank() }
            ?: "Unable to load movies. Please try again."
    }
}

data class MovieUiState(
    val movies: List<Movie> = emptyList(),
    val isInitialLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)
