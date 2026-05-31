package com.athenialabs.reserix.domain.repository

import com.athenialabs.reserix.domain.model.AuthUser

interface AuthRepository {

    fun currentUser(): AuthUser

    fun signIn(
        email: String,
        password: String? = null
    ): AuthUser

    fun register(
        username: String,
        email: String? = null,
        password: String? = null
    ): AuthUser

    fun signOut(): AuthUser
}
