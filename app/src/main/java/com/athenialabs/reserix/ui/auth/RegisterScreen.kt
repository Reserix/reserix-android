package com.athenialabs.reserix.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.athenialabs.reserix.ui.theme.PrimaryBlue
import com.athenialabs.reserix.ui.theme.TextSecondaryDark

@Composable
fun RegisterScreen(
    onRegisterSuccess: (username: String, email: String, password: String) -> Unit,
    onLoginClick: () -> Unit,
    onBack: () -> Unit,
    isSubmitting: Boolean = false,
    errorMessage: String? = null
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var submitAttempted by remember { mutableStateOf(false) }

    val isUsernameValid = username.trim().length >= 3
    val isEmailValid = email.contains("@") && email.contains(".")
    val isPasswordValid = password.length >= 8
    val canSubmit = isUsernameValid && isEmailValid && isPasswordValid

    AuthScreenScaffold(onBack = onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            AuthBrandHeader(
                title = "Create account",
                subtitle = "Join Reserix and keep every ticket synced",
                icon = Icons.Rounded.PersonAdd
            )

            AuthCard {
                if (!errorMessage.isNullOrBlank()) {
                    AuthErrorBanner(message = errorMessage)
                }

                AuthTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = "Username",
                    placeholder = "cinephile42",
                    leadingIcon = Icons.Rounded.Person,
                    isError = (submitAttempted || username.isNotBlank()) && !isUsernameValid,
                    errorText = "Username must be at least 3 characters"
                )

                AuthTextField(
                    value = email,
                    onValueChange = { email = it.trim() },
                    label = "Email",
                    placeholder = "you@example.com",
                    leadingIcon = Icons.Rounded.Mail,
                    keyboardType = KeyboardType.Email,
                    isError = (submitAttempted || email.isNotBlank()) && !isEmailValid,
                    errorText = "Enter a valid email address"
                )

                AuthPasswordField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Password",
                    placeholder = "At least 8 characters",
                    leadingIcon = Icons.Rounded.Lock,
                    passwordVisible = passwordVisible,
                    onToggleVisible = { passwordVisible = !passwordVisible },
                    isError = (submitAttempted || password.isNotBlank()) && !isPasswordValid,
                    errorText = "Password must be at least 8 characters"
                )

                PasswordStrengthMeter(password = password)

                AuthPrimaryAction(
                    text = if (isSubmitting) "Creating Account..." else "Create Account",
                    enabled = canSubmit && !isSubmitting,
                    icon = Icons.Rounded.PersonAdd,
                    onClick = {
                        submitAttempted = true
                        if (canSubmit) {
                            onRegisterSuccess(username.trim(), email, password)
                        }
                    }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "API account creation",
                    color = PrimaryBlue,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = "Registration now calls the configured Reserix API and persists the returned session token when available.",
                    color = TextSecondaryDark,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            AuthBottomLink(
                text = "Already have an account?",
                actionText = "Sign in",
                onClick = onLoginClick
            )
        }
    }
}
