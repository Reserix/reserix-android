package com.athenialabs.reserix.data.remote.core

import android.content.Context
import com.athenialabs.reserix.domain.model.AuthUser
import com.athenialabs.reserix.domain.model.UserRole
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionStore @Inject constructor(
    @ApplicationContext context: Context
) {
    private val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getAccessToken(): String? {
        return preferences.getString(KEY_ACCESS_TOKEN, null)?.takeIf { it.isNotBlank() }
    }

    fun setAccessToken(token: String?) {
        preferences.edit()
            .putString(KEY_ACCESS_TOKEN, token?.takeIf { it.isNotBlank() })
            .apply()
    }

    fun setUser(user: AuthUser) {
        preferences.edit()
            .putLong(KEY_USER_ID, user.id)
            .putString(KEY_USERNAME, user.username)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_ROLE, user.role.name)
            .putString(KEY_ACCESS_TOKEN, user.accessToken?.takeIf { it.isNotBlank() })
            .apply()
    }

    fun getUser(): AuthUser {
        val token = getAccessToken()
        val role = preferences.getString(KEY_ROLE, null)
            ?.let { runCatching { UserRole.valueOf(it) }.getOrNull() }
            ?: if (token.isNullOrBlank()) UserRole.GUEST else UserRole.USER

        if (role == UserRole.GUEST && token.isNullOrBlank()) {
            return AuthUser.guest()
        }

        return AuthUser(
            id = preferences.getLong(KEY_USER_ID, 1L),
            username = preferences.getString(KEY_USERNAME, null)?.takeIf { it.isNotBlank() }
                ?: preferences.getString(KEY_EMAIL, null)?.substringBefore("@")
                ?: "Reserix User",
            email = preferences.getString(KEY_EMAIL, null),
            role = role,
            accessToken = token
        )
    }

    fun clear() {
        preferences.edit().clear().apply()
    }

    private companion object {
        const val PREFS_NAME = "reserix_session"
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_USER_ID = "user_id"
        const val KEY_USERNAME = "username"
        const val KEY_EMAIL = "email"
        const val KEY_ROLE = "role"
    }
}
