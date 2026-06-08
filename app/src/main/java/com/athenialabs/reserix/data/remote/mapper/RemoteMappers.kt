package com.athenialabs.reserix.data.remote.mapper

import android.util.Base64
import com.athenialabs.reserix.core.config.AppEnvironment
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

@Singleton
class RemoteMappers @Inject constructor(
    private val gson: Gson,
    private val environment: AppEnvironment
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

    fun screeningList(element: JsonElement): List<Screening> {
        return listOfDtos<ScreeningDto>(element, screeningListType, "screenings")
            .map { it.toDomain() }
    }

    fun screening(element: JsonElement): Screening {
        return dtoObject(element, ScreeningDto::class.java).toDomain()
    }

    fun seatList(element: JsonElement, screeningId: Long): List<Seat> {
        val remoteSeats = listOfDtos<SeatDto>(element, seatListType, "seats")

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
        val fallbackYear = releaseDate?.take(4)?.toIntOrNull()
            ?: createdAt?.take(4)?.toIntOrNull()
            ?: 2026
        val resolvedPosterUrl = posterUrl
            ?: thumbnailUrls.orEmpty().firstOrNull { it.isNotBlank() }

        return Movie(
            id = id ?: 0L,
            title = title?.takeIf { it.isNotBlank() } ?: "Untitled Movie",
            description = description?.takeIf { it.isNotBlank() }
                ?: "No description has been provided for this movie yet.",
            genre = genre.toGenreText(),
            durationMinutes = durationMinutes ?: 0,
            rating = rating ?: 0.0,
            posterUrl = resolvedPosterUrl.toAbsoluteUrl(),
            releaseYear = releaseYear ?: fallbackYear,
            ageRating = ageRating?.takeIf { it.isNotBlank() }
                ?: minimumAge?.let { "$it+" }
                ?: "N/A",
            language = language?.takeIf { it.isNotBlank() } ?: "Unknown",
            director = director?.takeIf { it.isNotBlank() } ?: "Unknown"
        )
    }

    private fun ScreeningDto.toDomain(): Screening {
        val prices = seatPrices.toSeatPriceMap()
        val minimumPrice = priceMin
            ?: prices.values.minOrNull()
            ?: 0

        return Screening(
            id = id ?: 0L,
            movieId = movieId ?: 0L,
            theaterName = theaterName?.takeIf { it.isNotBlank() } ?: "Unknown theater",
            roomName = roomName?.takeIf { it.isNotBlank() } ?: "Unknown room",
            startTime = startsAt ?: "TBA",
            availableSeats = availableSeats ?: totalSeats ?: 0,
            minPrice = minimumPrice,
            seatPrices = prices
        )
    }

    private fun SeatDto.toDomain(index: Int, screeningId: Long): Seat {
        val resolvedId = id ?: seatId ?: (screeningId * 1000L + index + 1)
        val resolvedLabel = label?.takeIf { it.isNotBlank() } ?: normalizeSeatLabel(index + 1)
        val normalizedRowText = row
            ?.takeIf { it.isNotBlank() }
            ?.takeWhile { !it.isDigit() }
            ?.ifBlank { null }
        val rowText = rowNumber?.toRowLabel()
            ?: normalizedRowText
            ?: resolvedLabel.takeWhile { !it.isDigit() }.ifBlank { "A" }
        val seatNumber = columnNumber
            ?: number
            ?: column
            ?: resolvedLabel.dropWhile { !it.isDigit() }.toIntOrNull()
            ?: index + 1
        val resolvedType = normalizeSeatType(type)

        return Seat(
            id = resolvedId,
            row = rowText,
            number = seatNumber,
            type = resolvedType,
            status = normalizeSeatStatus(status, active)
        )
    }

    private fun ReservationDto.toDomain(fallbackDraft: ReservationDraft? = null): Reservation {
        val resolvedSeats = resolveSeatLabels(fallbackDraft)

        return Reservation(
            id = id ?: reservationId ?: System.currentTimeMillis(),
            movieTitle = movieName ?: fallbackDraft?.movieTitle ?: "Movie",
            theaterName = theaterName ?: fallbackDraft?.theaterName ?: "Unknown theater",
            roomName = roomName ?: fallbackDraft?.roomName ?: "Unknown room",
            startTime = startTime ?: fallbackDraft?.startTime ?: "TBA",
            seats = resolvedSeats,
            totalPrice = totalPrice ?: fallbackDraft?.totalPrice ?: 0,
            status = normalizeReservationStatus(status)
        )
    }

    private fun ReservationDto.resolveSeatLabels(
        fallbackDraft: ReservationDraft?
    ): List<String> {
        val explicitLabels = seatLabels.orEmpty()
            .map { it.trim() }
            .filter { it.isNotBlank() }

        if (explicitLabels.isNotEmpty()) return explicitLabels

        val rawSeats = seats
        if (rawSeats != null && rawSeats.isJsonArray) {
            val array = rawSeats.asJsonArray
            val labels = array.mapIndexedNotNull { index, item ->
                when {
                    item.isJsonObject -> {
                        val seat = runCatching {
                            gson.fromJson(item, SeatDto::class.java)
                        }.getOrNull()
                        seat?.toSeatLabel(index)
                    }
                    item.isJsonPrimitive -> {
                        val value = item.asJsonPrimitive
                        when {
                            value.isString -> value.asString.takeIf { it.isNotBlank() }
                            value.isNumber -> null
                            else -> null
                        }
                    }
                    else -> null
                }
            }

            if (labels.isNotEmpty()) return labels
        }

        return fallbackDraft?.seatLabels.orEmpty()
    }

    private fun SeatDto.toSeatLabel(index: Int): String {
        val directLabel = label?.takeIf { it.isNotBlank() }
        if (!directLabel.isNullOrBlank()) return directLabel

        val rowText = rowNumber?.toRowLabel()
            ?: row?.takeIf { it.isNotBlank() }?.takeWhile { !it.isDigit() }?.ifBlank { null }
            ?: normalizeSeatLabel(index + 1).takeWhile { !it.isDigit() }.ifBlank { "A" }
        val seatNumber = columnNumber ?: number ?: column ?: index + 1
        return "$rowText$seatNumber"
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
            "seatsStatus",
            "seats",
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

    private fun normalizeSeatStatus(value: String?, active: Boolean? = null): SeatStatus {
        if (active == false) return SeatStatus.DISABLED

        return when (value?.uppercase()) {
            "SELECTED" -> SeatStatus.SELECTED
            "PENDING", "LOCKED", "HELD" -> SeatStatus.PENDING
            "CONFIRMED", "BOOKED", "RESERVED", "SOLD" -> SeatStatus.CONFIRMED
            "DISABLED", "UNAVAILABLE", "BLOCKED", "INACTIVE" -> SeatStatus.DISABLED
            "RELEASED", "AVAILABLE", null, "" -> SeatStatus.AVAILABLE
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

    private fun Map<String, Int>?.toSeatPriceMap(): Map<SeatType, Int> {
        if (isNullOrEmpty()) return emptyMap()
        return mapNotNull { (key, value) ->
            normalizeSeatType(key) to value
        }.toMap()
    }

    private fun Int.toRowLabel(): String? {
        if (this <= 0) return null
        var value = this
        val builder = StringBuilder()
        while (value > 0) {
            value--
            builder.insert(0, ('A'.code + value % 26).toChar())
            value /= 26
        }
        return builder.toString()
    }

    private fun normalizeSeatLabel(flatIndex: Int): String {
        val zeroBased = (flatIndex - 1).coerceAtLeast(0)
        val row = ('A'.code + zeroBased / 10).toChar()
        val number = zeroBased % 10 + 1
        return "$row$number"
    }

    private fun Any?.toGenreText(): String {
        return when (this) {
            is String -> takeIf { it.isNotBlank() }?.replace(",", " • ") ?: "Drama"
            is List<*> -> filterIsInstance<String>().joinToString(" • ").ifBlank { "Drama" }
            else -> "Drama"
        }
    }

    private fun String?.toAbsoluteUrl(): String? {
        val raw = this?.trim()?.takeIf { it.isNotBlank() } ?: return null
        if (raw.startsWith("http://") || raw.startsWith("https://")) return raw
        val baseUrl = environment.baseUrl.trimEnd('/')
        return if (raw.startsWith("/")) {
            "$baseUrl$raw"
        } else {
            "$baseUrl/$raw"
        }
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
