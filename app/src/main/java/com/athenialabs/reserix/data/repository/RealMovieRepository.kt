package com.athenialabs.reserix.data.repository

import com.athenialabs.reserix.data.remote.api.ReserixApiService
import com.athenialabs.reserix.data.remote.core.ApiResultParser
import com.athenialabs.reserix.data.remote.mapper.RemoteMappers
import com.athenialabs.reserix.domain.model.Movie
import com.athenialabs.reserix.domain.model.Screening
import com.athenialabs.reserix.domain.repository.MovieRepository
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

private const val MOVIES_TTL_MS = 5 * 60 * 1000L
private const val SCREENINGS_TTL_MS = 90 * 1000L

class RealMovieRepository @Inject constructor(
    private val api: ReserixApiService,
    private val parser: ApiResultParser,
    private val mappers: RemoteMappers
) : MovieRepository {

    private var movieCache: List<Movie> = emptyList()
    private var movieCacheAt: Long = 0L
    private val movieDetailCache = mutableMapOf<Long, Movie>()

    private var screeningCache: List<Screening> = emptyList()
    private var screeningCacheAt: Long = 0L
    private val screeningDetailCache = mutableMapOf<Long, Screening>()

    override fun getMovies(): List<Movie> = runBlocking {
        if (movieCache.isNotEmpty() && isFresh(movieCacheAt, MOVIES_TTL_MS)) {
            return@runBlocking movieCache
        }

        mappers.movieList(
            parser.body(api.getMovies())
        ).also { movies ->
            movieCache = movies
            movieCacheAt = System.currentTimeMillis()
            movies.forEach { movie -> movieDetailCache[movie.id] = movie }
        }
    }

    override fun getMovieById(
        movieId: Long
    ): Movie? = runBlocking {
        movieCache.firstOrNull { it.id == movieId }
            ?: movieDetailCache[movieId]
            ?: mappers.movie(
                parser.body(api.getMovieById(movieId))
            )?.also { movie ->
                movieDetailCache[movie.id] = movie
            }
    }

    override fun getScreeningsByMovieId(
        movieId: Long
    ): List<Screening> {
        return getScreenings().filter { it.movieId == movieId }
    }

    override fun getScreeningById(
        screeningId: Long
    ): Screening? = runBlocking {
        screeningCache.firstOrNull { it.id == screeningId }
            ?: screeningDetailCache[screeningId]
            ?: mappers.screening(
                parser.body(api.getScreeningById(screeningId))
            )?.also { screening ->
                screeningDetailCache[screening.id] = screening
            }
    }

    private fun getScreenings(): List<Screening> = runBlocking {
        if (screeningCache.isNotEmpty() && isFresh(screeningCacheAt, SCREENINGS_TTL_MS)) {
            return@runBlocking screeningCache
        }

        mappers.screeningList(
            parser.body(api.getScreenings())
        ).also { screenings ->
            screeningCache = screenings
            screeningCacheAt = System.currentTimeMillis()
            screenings.forEach { screening -> screeningDetailCache[screening.id] = screening }
        }
    }

    private fun isFresh(
        loadedAt: Long,
        ttlMs: Long
    ): Boolean {
        return loadedAt > 0L && System.currentTimeMillis() - loadedAt < ttlMs
    }
}
