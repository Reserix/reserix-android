package com.athenialabs.reserix.data.remote.mapper

import android.util.Base64
import com.athenialabs.reserix.data.remote.dto.LoginResponseDto
import com.athenialabs.reserix.data.remote.dto.MovieDto
import com.athenialabs.reserix.data.remote.dto.RegisterResponseDto
import com.athenialabs.reserix.data.remote.dto.ReservationDto
import com.athenialabs.reserix.data.remote.dto.RoomDto
import com.athenialabs.reserix.data.remote.dto.ScreeningDto
import com.athenialabs.reserix.data.remote.dto.SeatDto
import com.athenialabs.reserix.data.remote.dto.TheaterDto
import com.athenialabs.reserix.domain.model.AuthUser
import com.athenialabs.reserix.domain.model.Movie
import com.athenialabs.reserix.domain.model.Reservation
import com.athenialabs.reserix.domain.model.ReservationDraft
import com.athenialabs.reserix.domain.model.ReservationStatus
import com.athenialabs.reserix.domain.model.Screening
import com.athenialabs.reserix.domain.model.Seat
import com.athenialabs.reserix.domain.model.SeatStatus
import com.athenialabs.reserix.domain.model.SeatType
import com.athenialabs.reserix.domain.model.UserRole
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

@Singleton
class RemoteMappers @Inject constructor(
    private val gson: Gson
) {
    private val movieListType = object : TypeToken<List<MovieDto>>() {}.type
    private val screeningListType = object : TypeToken<List<ScreeningDto>>() {}.type
    private val theaterListType = object : TypeToken<List<TheaterDto>>() {}.type
    private val roomListType = object : TypeToken<List<RoomDto>>() {}.type
    private val seatListType = object : TypeToken<List<SeatDto>>() {}.type
    private val reservationListType = object : TypeToken<List<ReservationDto>>() {}.type

    fun movieList(element: JsonElement): List<Movie> {
        return listOfDtos<MovieDto>(element, movieListType, "movies")
            .map { it.toDomain() }
    }

    fun movie(element: JsonElement): Movie {
        return dtoObject(element, MovieDto::class.java).toDomain()
    }

    fun theaterList(element: JsonElement): List<TheaterDto> {
        return listOfDtos(element, theaterListType, "theaters")
    }

    fun roomList(element: JsonElement): List<RoomDto> {
        return listOfDtos(element, roomListType, "rooms")
    }

    fun screeningList(
        element: JsonElement,
        movies: List<Movie>,
        theaters: List<TheaterDto>,
        rooms: List<RoomDto>
    ): List<Screening> {
        return listOfDtos<ScreeningDto>(element, screeningListType, "screenings")
            .map {
                it.toDomain(
                    movies = movies,
                    theaters = theaters,
                    rooms = rooms
                )
            }
    }

    fun screening(
        element: JsonElement,
        movies: List<Movie>,
        theaters: List<TheaterDto>,
        rooms: List<RoomDto>
    ): Screening {
        return dtoObject(element, ScreeningDto::class.java).toDomain(
            movies = movies,
            theaters = theaters,
            rooms = rooms
        )
    }

    fun seatList(element: JsonElement, screeningId: Long): List<Seat> {
        val remoteSeats = listOfDtos<SeatDto>(element, seatListType, "seats")

        if (remoteSeats.isEmpty()) {
            return fallbackSeats(screeningId)
        }

        return remoteSeats.mapIndexed { index, dto ->
            dto.toDomain(index = index, screeningId = screeningId)
        }
    }

    fun reservationList(element: JsonElement): List<Reservation> {
        return listOfDtos<ReservationDto>(element, reservationListType, "reservations")
            .map { it.toDomain() }
            .sortedByDescending { it.id }
    }

    fun reservation(element: JsonElement, fallbackDraft: ReservationDraft? = null): Reservation {
        return dtoObject(element, ReservationDto::class.java).toDomain(fallbackDraft)
    }

    fun authUserFromLogin(email: String, response: LoginResponseDto): AuthUser {
        val token = response.accessToken.orEmpty()
        val payload = decodeJwtPayload(token)
        val tokenEmail = payload.optString("email").takeIf { it.isNotBlank() }
        val rawSub = payload.optString("sub")
        val responseEmail = response.email?.takeIf { it.isNotBlank() }
        val resolvedEmail = tokenEmail ?: responseEmail ?: email

        return AuthUser(
            id = rawSub.toLongOrNull() ?: response.id ?: 1L,
            username = response.username?.takeIf { it.isNotBlank() }
                ?: resolvedEmail.toDisplayName(),
            email = resolvedEmail,
            role = normalizeUserRole(response.role ?: payload.optString("role")),
            accessToken = token.takeIf { it.isNotBlank() }
        )
    }

    fun authUserFromRegister(response: RegisterResponseDto): AuthUser {
        val email = response.email
        return AuthUser(
            id = response.id ?: 1L,
            username = response.username?.takeIf { it.isNotBlank() }
                ?: email?.toDisplayName()
                ?: "Reserix User",
            email = email,
            role = normalizeUserRole(response.role),
            accessToken = response.accessToken?.takeIf { it.isNotBlank() }
        )
    }

    private fun MovieDto.toDomain(): Movie {
        val fallbackYear = createdAt?.take(4)?.toIntOrNull() ?: 2026
        return Movie(
            id = id ?: 0L,
            title = title?.takeIf { it.isNotBlank() } ?: "Untitled Movie",
            description = description?.takeIf { it.isNotBlank() }
                ?: "No description has been provided for this movie yet.",
            genre = genre.toGenreText(),
            durationMinutes = durationMinutes ?: 120,
            rating = rating ?: seededRating(id ?: title.orEmpty()),
            posterUrl = posterUrl,
            releaseYear = releaseYear ?: fallbackYear,
            ageRating = ageRating?.takeIf { it.isNotBlank() } ?: "PG-13",
            language = language?.takeIf { it.isNotBlank() } ?: "English",
            director = director?.takeIf { it.isNotBlank() } ?: "Reserix Studios"
        )
    }

    private fun ScreeningDto.toDomain(
        movies: List<Movie>,
        theaters: List<TheaterDto>,
        rooms: List<RoomDto>
    ): Screening {
        val resolvedMovie = movies.firstOrNull { it.id == movieId }
        val resolvedTheater = theaters.firstOrNull { it.id == theaterId }
        val resolvedRoom = rooms.firstOrNull { it.id == roomId }
        val minimumPrice = priceMin ?: seatPrices?.values?.minOrNull() ?: 12

        return Screening(
            id = id ?: 0L,
            movieId = movieId ?: resolvedMovie?.id ?: 0L,
            theaterName = theaterName?.takeIf { it.isNotBlank() }
                ?: resolvedTheater?.name
                ?: "Reserix Cinema",
            roomName = roomName?.takeIf { it.isNotBlank() }
                ?: resolvedRoom?.name
                ?: "Room 1",
            startTime = startsAt ?: "TBA",
            availableSeats = availableSeats ?: ((totalSeats ?: resolvedRoom?.totalSeats ?: 80) * 72 / 100),
            minPrice = minimumPrice
        )
    }

    private fun SeatDto.toDomain(index: Int, screeningId: Long): Seat {
        val resolvedId = id ?: seatId ?: (screeningId * 1000L + index + 1)
        val resolvedLabel = label?.takeIf { it.isNotBlank() } ?: normalizeSeatLabel(index + 1)
        val rowText = row?.takeIf { it.isNotBlank() }
            ?: resolvedLabel.takeWhile { !it.isDigit() }.ifBlank { "A" }
        val seatNumber = number ?: column ?: resolvedLabel.dropWhile { !it.isDigit() }.toIntOrNull() ?: index + 1
        val resolvedType = normalizeSeatType(type)

        return Seat(
            id = resolvedId,
            row = rowText,
            number = seatNumber,
            type = resolvedType,
            status = normalizeSeatStatus(status)
        )
    }

    private fun ReservationDto.toDomain(fallbackDraft: ReservationDraft? = null): Reservation {
        val resolvedSeats = seats.orEmpty().mapIndexed { index, seat ->
            seat.label?.takeIf { it.isNotBlank() }
                ?: "${seat.row ?: "A"}${seat.number ?: seat.column ?: index + 1}"
        }.ifEmpty {
            seatLabels.orEmpty()
        }.ifEmpty {
            fallbackDraft?.seatLabels.orEmpty()
        }

        return Reservation(
            id = id ?: reservationId ?: System.currentTimeMillis(),
            movieTitle = movieName ?: fallbackDraft?.movieTitle ?: "Movie",
            theaterName = theaterName ?: fallbackDraft?.theaterName ?: "Reserix Cinema",
            roomName = roomName ?: fallbackDraft?.roomName ?: "Room 1",
            startTime = startTime ?: fallbackDraft?.startTime ?: "TBA",
            seats = resolvedSeats,
            totalPrice = totalPrice ?: fallbackDraft?.totalPrice ?: 0,
            status = normalizeReservationStatus(status)
        )
    }

    private fun <T> listOfDtos(
        element: JsonElement,
        type: java.lang.reflect.Type,
        namedField: String
    ): List<T> {
        val arrayElement = extractArray(
            element = element,
            namedField = namedField
        )

        return runCatching {
            gson.fromJson<List<T>>(arrayElement, type).orEmpty()
        }.getOrDefault(emptyList())
    }

    private fun <T> dtoObject(element: JsonElement, type: Class<T>): T {
        val objectElement = extractObject(element)
        return gson.fromJson(objectElement, type)
    }

    private fun extractArray(element: JsonElement, namedField: String): JsonElement {
        if (element.isJsonArray) return element
        if (!element.isJsonObject) return JsonArray()

        val obj = element.asJsonObject
        val fieldCandidates = listOf(
            namedField,
            "content",
            "items",
            "results",
            "list",
            "records",
            "data",
            "result",
            "payload",
            "body"
        )

        for (field in fieldCandidates) {
            val child = obj.get(field) ?: continue
            if (child.isJsonArray) return child
            if (child.isJsonObject) {
                val nested = extractArray(child, namedField)
                if (nested.isJsonArray && nested.asJsonArray.size() > 0) return nested
            }
        }

        return JsonArray()
    }

    private fun extractObject(element: JsonElement): JsonElement {
        if (!element.isJsonObject) return element

        val obj = element.asJsonObject
        for (field in listOf("data", "result", "payload", "body", "item")) {
            val child = obj.get(field) ?: continue
            if (child.isJsonObject) return child
        }
        return element
    }

    private fun normalizeSeatType(value: String?): SeatType {
        return when (value?.uppercase()) {
            "PREMIUM" -> SeatType.PREMIUM
            "VIP" -> SeatType.VIP
            "DISABLED", "WHEELCHAIR", "ACCESSIBLE" -> SeatType.DISABLED
            else -> SeatType.STANDARD
        }
    }

    private fun normalizeSeatStatus(value: String?): SeatStatus {
        return when (value?.uppercase()) {
            "SELECTED" -> SeatStatus.SELECTED
            "PENDING", "LOCKED", "HELD" -> SeatStatus.PENDING
            "CONFIRMED", "RELEASED", "BOOKED", "RESERVED", "SOLD" -> SeatStatus.CONFIRMED
            "DISABLED", "UNAVAILABLE", "BLOCKED" -> SeatStatus.DISABLED
            else -> SeatStatus.AVAILABLE
        }
    }

    private fun normalizeReservationStatus(value: String?): ReservationStatus {
        return when (value?.uppercase()) {
            "CONFIRMED", "SUCCESS", "PAID", "COMPLETED" -> ReservationStatus.CONFIRMED
            "CANCELED", "CANCELLED" -> ReservationStatus.CANCELED
            "EXPIRED" -> ReservationStatus.EXPIRED
            "FAILED" -> ReservationStatus.FAILED
            else -> ReservationStatus.PENDING
        }
    }

    private fun normalizeUserRole(value: String?): UserRole {
        return when (value?.uppercase()) {
            "USER", "CUSTOMER", "MEMBER", "TRADER" -> UserRole.USER
            else -> UserRole.USER
        }
    }

    private fun fallbackSeats(screeningId: Long): List<Seat> {
        val rows = listOf("A", "B", "C", "D", "E", "F", "G", "H")
        return buildList {
            rows.forEachIndexed { rowIndex, row ->
                for (number in 1..10) {
                    add(
                        Seat(
                            id = screeningId * 1000L + rowIndex * 10L + number,
                            row = row,
                            number = number,
                            type = when (row) {
                                "E", "F" -> SeatType.PREMIUM
                                "G" -> SeatType.VIP
                                else -> SeatType.STANDARD
                            },
                            status = SeatStatus.AVAILABLE
                        )
                    )
                }
            }
        }
    }

    private fun normalizeSeatLabel(flatIndex: Int): String {
        val zeroBased = (flatIndex - 1).coerceAtLeast(0)
        val row = ('A'.code + zeroBased / 10).toChar()
        val number = zeroBased % 10 + 1
        return "$row$number"
    }

    private fun Any?.toGenreText(): String {
        return when (this) {
            is String -> takeIf { it.isNotBlank() } ?: "Drama"
            is List<*> -> filterIsInstance<String>().joinToString(" • ").ifBlank { "Drama" }
            else -> "Drama"
        }
    }

    private fun seededRating(seed: Any): Double {
        val base = abs(seed.toString().hashCode() % 15) / 10.0
        return 7.2 + base
    }

    private fun String.toDisplayName(): String {
        return substringBefore("@")
            .replace(".", " ")
            .replace("_", " ")
            .replace("-", " ")
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                word.replaceFirstChar { it.uppercase() }
            }
            .ifBlank { "Reserix User" }
    }

    private fun decodeJwtPayload(token: String): JSONObject {
        return runCatching {
            val part = token.split(".").getOrNull(1).orEmpty()
            if (part.isBlank()) return@runCatching JSONObject()

            val decoded = Base64.decode(
                part,
                Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
            ).toString(Charsets.UTF_8)

            JSONObject(decoded)
        }.getOrDefault(JSONObject())
    }
}
