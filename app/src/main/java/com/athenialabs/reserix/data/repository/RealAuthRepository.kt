package com.athenialabs.reserix.data.repository

import com.athenialabs.reserix.data.remote.api.ReserixApiService
import com.athenialabs.reserix.data.remote.core.ApiResultParser
import com.athenialabs.reserix.data.remote.core.SessionStore
import com.athenialabs.reserix.data.remote.dto.LoginRequestDto
import com.athenialabs.reserix.data.remote.dto.LoginResponseDto
import com.athenialabs.reserix.data.remote.dto.RegisterRequestDto
import com.athenialabs.reserix.data.remote.dto.RegisterResponseDto
import com.athenialabs.reserix.data.remote.mapper.RemoteMappers
import com.athenialabs.reserix.domain.model.AuthUser
import com.athenialabs.reserix.domain.repository.AuthRepository
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

class RealAuthRepository @Inject constructor(
    private val api: ReserixApiService,
    private val parser: ApiResultParser,
    private val mappers: RemoteMappers,
    private val sessionStore: SessionStore
) : AuthRepository {

    private var activeUser: AuthUser = sessionStore.getUser()

    override fun currentUser(): AuthUser {
        return activeUser
    }

    override fun signIn(
        email: String,
        password: String?
    ): AuthUser = runBlocking {
        val user = loginRemote(
            email = email,
            password = password.orEmpty()
        )

        sessionStore.setUser(user)
        activeUser = user
        user
    }

    override fun register(
        username: String,
        email: String?,
        password: String?
    ): AuthUser = runBlocking {
        val normalizedEmail = email.orEmpty().trim()
        val normalizedPassword = password.orEmpty()

        val body = parser.body(
            api.register(
                RegisterRequestDto(
                    username = username.trim(),
                    email = normalizedEmail,
                    password = normalizedPassword
                )
            )
        )

        val response = parser.fromJson(body, RegisterResponseDto::class.java)
        val registeredUser = mappers.authUserFromRegister(response)

        val user = if (registeredUser.accessToken.isNullOrBlank() && normalizedEmail.isNotBlank()) {
            runCatching {
                loginRemote(
                    email = normalizedEmail,
                    password = normalizedPassword
                )
            }.getOrDefault(registeredUser)
        } else {
            registeredUser
        }

        sessionStore.setUser(user)
        activeUser = user
        user
    }

    override fun signOut(): AuthUser {
        sessionStore.clear()
        activeUser = AuthUser.guest()
        return activeUser
    }

    private suspend fun loginRemote(
        email: String,
        password: String
    ): AuthUser {
        val body = parser.body(
            api.login(
                LoginRequestDto(
                    email = email.trim(),
                    password = password
                )
            )
        )

        val response = parser.fromJson(body, LoginResponseDto::class.java)
        return mappers.authUserFromLogin(
            email = email.trim(),
            response = response
        )
    }
}
