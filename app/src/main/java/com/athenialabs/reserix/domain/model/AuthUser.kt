package com.athenialabs.reserix.domain.model

data class AuthUser(
    val id: Long,
    val username: String,
    val email: String?,
    val role: UserRole,
    val accessToken: String? = null
) {
    companion object {
        fun guest(): AuthUser {
            return AuthUser(
                id = 0L,
                username = "Guest User",
                email = null,
                role = UserRole.GUEST,
                accessToken = null
            )
        }
    }
}

enum class UserRole {
    GUEST,
    USER
}
