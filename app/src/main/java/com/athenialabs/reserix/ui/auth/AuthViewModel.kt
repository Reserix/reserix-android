package com.athenialabs.reserix.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor() : ViewModel() {

    var isSignedIn by mutableStateOf(false)
        private set

    var username by mutableStateOf("Guest User")
        private set

    var role by mutableStateOf("GUEST")
        private set

    fun signIn(email: String) {
        isSignedIn = true
        role = "USER"
        username = email
            .substringBefore("@")
            .replace(".", " ")
            .replace("_", " ")
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                word.replaceFirstChar { char -> char.uppercase() }
            }
            .ifBlank { "Reserix User" }
    }

    fun register(username: String) {
        isSignedIn = true
        role = "USER"
        this.username = username.ifBlank {
            "Reserix User"
        }
    }

    fun signOut() {
        isSignedIn = false
        username = "Guest User"
        role = "GUEST"
    }
}
