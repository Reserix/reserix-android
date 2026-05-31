package com.athenialabs.reserix.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequestDto(
    val email: String,
    val password: String
)

data class RegisterRequestDto(
    val email: String,
    val username: String,
    val password: String
)

data class LoginResponseDto(
    @SerializedName(value = "accessToken", alternate = ["token", "jwt", "access_token"])
    val accessToken: String? = null,
    @SerializedName(value = "tokenType", alternate = ["type", "token_type"])
    val tokenType: String? = null,
    val id: Long? = null,
    val email: String? = null,
    val username: String? = null,
    val role: String? = null
)

data class RegisterResponseDto(
    val id: Long? = null,
    val email: String? = null,
    val username: String? = null,
    val role: String? = null,
    val status: String? = null,
    @SerializedName(value = "accessToken", alternate = ["token", "jwt", "access_token"])
    val accessToken: String? = null,
    @SerializedName(value = "tokenType", alternate = ["type", "token_type"])
    val tokenType: String? = null
)
