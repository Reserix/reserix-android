package com.athenialabs.reserix.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.athenialabs.reserix.ui.theme.PrimaryBlue
import com.athenialabs.reserix.ui.theme.TextSecondaryDark

@Composable
fun LoginScreen(
    onLoginSuccess: (email: String, password: String) -> Unit,
    onRegisterClick: () -> Unit,
    onBack: () -> Unit,
    isSubmitting: Boolean = false,
    errorMessage: String? = null
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var submitAttempted by remember { mutableStateOf(false) }

    val isEmailValid = email.contains("@") && email.contains(".")
    val isPasswordValid = password.length >= 6
    val canSubmit = isEmailValid && isPasswordValid

    AuthScreenScaffold(onBack = onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            AuthBrandHeader(
                title = "Welcome back",
                subtitle = "Sign in to your Reserix account",
                icon = Icons.Rounded.Movie
            )

            AuthCard {
                if (!errorMessage.isNullOrBlank()) {
                    AuthErrorBanner(message = errorMessage)
                }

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
                    placeholder = "••••••••",
                    leadingIcon = Icons.Rounded.Lock,
                    passwordVisible = passwordVisible,
                    onToggleVisible = { passwordVisible = !passwordVisible },
                    isError = (submitAttempted || password.isNotBlank()) && !isPasswordValid,
                    errorText = "Password must be at least 6 characters"
                )

                AuthPrimaryAction(
                    text = if (isSubmitting) "Signing In..." else "Sign In",
                    enabled = canSubmit && !isSubmitting,
                    icon = Icons.Rounded.Login,
                    onClick = {
                        submitAttempted = true
                        if (canSubmit) {
                            onLoginSuccess(email, password)
                        }
                    }
                )
            }

            AuthDivider(text = "DEVELOPMENT")

            DemoAccountButton(
                label = "Continue as User",
                description = "Use local fallback while API integration is being tested",
                accent = PrimaryBlue,
                onClick = { onLoginSuccess("demo.user@reserix.app", "demo1234") }
            )

            Spacer(modifier = androidx.compose.ui.Modifier.height(2.dp))

            Text(
                text = "API mode is enabled. If the server rejects login, the message will appear above.",
                color = TextSecondaryDark,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )

            AuthBottomLink(
                text = "New here?",
                actionText = "Create an account",
                onClick = onRegisterClick
            )
        }
    }
}
