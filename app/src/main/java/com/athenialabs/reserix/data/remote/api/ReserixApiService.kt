package com.athenialabs.reserix.data.remote.api

import com.athenialabs.reserix.data.remote.dto.ConfirmPaymentRequestDto
import com.athenialabs.reserix.data.remote.dto.CreatePaymentIntentRequestDto
import com.athenialabs.reserix.data.remote.dto.CreateReservationRequestDto
import com.athenialabs.reserix.data.remote.dto.LoginRequestDto
import com.athenialabs.reserix.data.remote.dto.RegisterRequestDto
import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ReserixApiService {

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): Response<JsonElement>

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequestDto
    ): Response<JsonElement>

    @GET("api/v1/movies")
    suspend fun getMovies(): Response<JsonElement>

    @GET("api/v1/movies/{id}")
    suspend fun getMovieById(
        @Path("id") id: Long
    ): Response<JsonElement>

    @GET("api/v1/theaters")
    suspend fun getTheaters(): Response<JsonElement>

    @GET("api/v1/rooms")
    suspend fun getRooms(): Response<JsonElement>

    @GET("api/v1/screenings")
    suspend fun getScreenings(): Response<JsonElement>

    @GET("api/v1/screenings/{id}")
    suspend fun getScreeningById(
        @Path("id") id: Long
    ): Response<JsonElement>

    @GET("api/v1/screenings/{id}/seats")
    suspend fun getSeats(
        @Path("id") screeningId: Long
    ): Response<JsonElement>

    @POST("api/v1/reservations")
    suspend fun createReservation(
        @Body request: CreateReservationRequestDto
    ): Response<JsonElement>

    @GET("api/v1/reservations/me")
    suspend fun getMyReservations(): Response<JsonElement>

    @GET("api/v1/reservations/{id}")
    suspend fun getReservationById(
        @Path("id") id: Long
    ): Response<JsonElement>

    @POST("api/v1/reservations/{id}/cancel")
    suspend fun cancelReservation(
        @Path("id") id: Long
    ): Response<JsonElement>

    @POST("api/v1/payments/mock/intent")
    suspend fun createPaymentIntent(
        @Body request: CreatePaymentIntentRequestDto
    ): Response<JsonElement>

    @POST("api/v1/payments/mock/webhook")
    suspend fun confirmPayment(
        @Body request: ConfirmPaymentRequestDto
    ): Response<JsonElement>
}
