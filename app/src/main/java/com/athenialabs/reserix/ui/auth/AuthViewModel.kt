package com.athenialabs.reserix.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.athenialabs.reserix.data.remote.core.ApiException
import com.athenialabs.reserix.domain.model.UserRole
import com.athenialabs.reserix.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private var currentUser by mutableStateOf(authRepository.currentUser())

    var isBusy by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    val isSignedIn: Boolean
        get() = currentUser.role == UserRole.USER

    val username: String
        get() = currentUser.username

    val email: String?
        get() = currentUser.email

    val role: String
        get() = currentUser.role.name

    fun signIn(
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        if (isBusy) return

        errorMessage = null
        isBusy = true

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    authRepository.signIn(
                        email = email,
                        password = password
                    )
                }
            }

            result.onSuccess { user ->
                currentUser = user
                errorMessage = null
                onSuccess()
            }.onFailure { throwable ->
                errorMessage = throwable.toUserMessage()
            }

            isBusy = false
        }
    }

    fun register(
        username: String,
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        if (isBusy) return

        errorMessage = null
        isBusy = true

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    authRepository.register(
                        username = username,
                        email = email,
                        password = password
                    )
                }
            }

            result.onSuccess { user ->
                currentUser = user
                errorMessage = null
                onSuccess()
            }.onFailure { throwable ->
                errorMessage = throwable.toUserMessage()
            }

            isBusy = false
        }
    }

    fun clearError() {
        errorMessage = null
    }

    fun signOut() {
        currentUser = authRepository.signOut()
        errorMessage = null
    }

    private fun Throwable.toUserMessage(): String {
        return when (this) {
            is ApiException -> message
            else -> message?.takeIf { it.isNotBlank() }
                ?: "Unable to connect to Reserix API. Please try again."
        }
    }
}
