package com.athenialabs.reserix.data.repository

import com.athenialabs.reserix.domain.model.AuthUser
import com.athenialabs.reserix.domain.model.UserRole
import com.athenialabs.reserix.domain.repository.AuthRepository
import javax.inject.Inject

class MockAuthRepository @Inject constructor() : AuthRepository {

    private var activeUser: AuthUser = AuthUser.guest()

    override fun currentUser(): AuthUser {
        return activeUser
    }

    override fun signIn(
        email: String,
        password: String?
    ): AuthUser {
        activeUser = AuthUser(
            id = 1L,
            username = email.toDisplayName(),
            email = email.trim().ifBlank { null },
            role = UserRole.USER
        )

        return activeUser
    }

    override fun register(
        username: String,
        email: String?,
        password: String?
    ): AuthUser {
        activeUser = AuthUser(
            id = 1L,
            username = username.trim().ifBlank { "Reserix User" },
            email = email?.trim()?.ifBlank { null },
            role = UserRole.USER
        )

        return activeUser
    }

    override fun signOut(): AuthUser {
        activeUser = AuthUser.guest()
        return activeUser
    }

    private fun String.toDisplayName(): String {
        return substringBefore("@")
            .replace(".", " ")
            .replace("_", " ")
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                word.replaceFirstChar { char -> char.uppercase() }
            }
            .ifBlank { "Reserix User" }
    }
}
