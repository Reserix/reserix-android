package com.athenialabs.reserix.data.repository

import com.athenialabs.reserix.core.config.AppEnvironment
import com.athenialabs.reserix.data.remote.api.ReserixApiService
import com.athenialabs.reserix.data.remote.core.ApiResultParser
import com.athenialabs.reserix.data.remote.dto.RoomDto
import com.athenialabs.reserix.data.remote.dto.TheaterDto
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
    private val mappers: RemoteMappers,
    private val environment: AppEnvironment,
    private val fallbackRepository: MockMovieRepository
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

        safeRemoteList(
            remote = {
                mappers.movieList(parser.body(api.getMovies()))
            },
            fallback = {
                if (movieCache.isNotEmpty()) movieCache else fallbackRepository.getMovies()
            }
        ).also { movies ->
            if (movies.isNotEmpty()) {
                movieCache = movies
                movieCacheAt = System.currentTimeMillis()
                movies.forEach { movie -> movieDetailCache[movie.id] = movie }
            }
        }
    }

    override fun getMovieById(
        movieId: Long
    ): Movie? = runBlocking {
        movieCache.firstOrNull { it.id == movieId }
            ?: movieDetailCache[movieId]
            ?: safeRemoteNullable(
                remote = {
                    mappers.movie(parser.body(api.getMovieById(movieId)))
                },
                fallback = {
                    fallbackRepository.getMovieById(movieId)
                }
            )?.also { movie ->
                movieDetailCache[movie.id] = movie
            }
    }

    override fun getScreeningsByMovieId(
        movieId: Long
    ): List<Screening> {
        val screenings = getScreenings().filter { it.movieId == movieId }
        return screenings.ifEmpty {
            fallbackRepository.getScreeningsByMovieId(movieId)
        }
    }

    override fun getScreeningById(
        screeningId: Long
    ): Screening? = runBlocking {
        screeningCache.firstOrNull { it.id == screeningId }
            ?: screeningDetailCache[screeningId]
            ?: safeRemoteNullable(
                remote = {
                    val lookups = loadLookups()
                    mappers.screening(
                        element = parser.body(api.getScreeningById(screeningId)),
                        movies = lookups.movies,
                        theaters = lookups.theaters,
                        rooms = lookups.rooms
                    )
                },
                fallback = {
                    fallbackRepository.getScreeningById(screeningId)
                }
            )?.also { screening ->
                screeningDetailCache[screening.id] = screening
            }
    }

    private fun getScreenings(): List<Screening> = runBlocking {
        if (screeningCache.isNotEmpty() && isFresh(screeningCacheAt, SCREENINGS_TTL_MS)) {
            return@runBlocking screeningCache
        }

        safeRemoteList(
            remote = {
                val lookups = loadLookups()
                mappers.screeningList(
                    element = parser.body(api.getScreenings()),
                    movies = lookups.movies,
                    theaters = lookups.theaters,
                    rooms = lookups.rooms
                )
            },
            fallback = {
                if (screeningCache.isNotEmpty()) screeningCache else emptyList()
            }
        ).also { screenings ->
            if (screenings.isNotEmpty()) {
                screeningCache = screenings
                screeningCacheAt = System.currentTimeMillis()
                screenings.forEach { screening -> screeningDetailCache[screening.id] = screening }
            }
        }
    }

    private suspend fun loadLookups(): ScreeningLookups {
        val movies = movieCache.ifEmpty {
            runCatching {
                mappers.movieList(parser.body(api.getMovies()))
            }.getOrDefault(fallbackRepository.getMovies())
        }

        if (movieCache.isEmpty() && movies.isNotEmpty()) {
            movieCache = movies
            movieCacheAt = System.currentTimeMillis()
            movies.forEach { movie -> movieDetailCache[movie.id] = movie }
        }

        val theaters = runCatching {
            mappers.theaterList(parser.body(api.getTheaters()))
        }.getOrDefault(emptyList())

        val rooms = runCatching {
            mappers.roomList(parser.body(api.getRooms()))
        }.getOrDefault(emptyList())

        return ScreeningLookups(
            movies = movies,
            theaters = theaters,
            rooms = rooms
        )
    }

    private inline fun <T> safeRemoteList(
        remote: () -> List<T>,
        fallback: () -> List<T>
    ): List<T> {
        return runCatching(remote).getOrElse {
            if (environment.allowMockFallback) fallback() else throw it
        }
    }

    private inline fun <T> safeRemoteNullable(
        remote: () -> T?,
        fallback: () -> T?
    ): T? {
        return runCatching(remote).getOrElse {
            if (environment.allowMockFallback) fallback() else throw it
        }
    }

    private fun isFresh(
        loadedAt: Long,
        ttlMs: Long
    ): Boolean {
        return loadedAt > 0L && System.currentTimeMillis() - loadedAt < ttlMs
    }

    private data class ScreeningLookups(
        val movies: List<Movie>,
        val theaters: List<TheaterDto>,
        val rooms: List<RoomDto>
    )
}
