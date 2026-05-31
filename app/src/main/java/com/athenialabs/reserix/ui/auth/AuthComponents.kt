package com.athenialabs.reserix.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.athenialabs.reserix.core.design.ReserixPrimaryButton
import com.athenialabs.reserix.ui.theme.AccentPurple
import com.athenialabs.reserix.ui.theme.BackgroundDark
import com.athenialabs.reserix.ui.theme.BorderDark
import com.athenialabs.reserix.ui.theme.BorderStrongDark
import com.athenialabs.reserix.ui.theme.ErrorRed
import com.athenialabs.reserix.ui.theme.PrimaryBlue
import com.athenialabs.reserix.ui.theme.SurfaceDark
import com.athenialabs.reserix.ui.theme.SurfaceMutedDark
import com.athenialabs.reserix.ui.theme.SurfaceVariantDark
import com.athenialabs.reserix.ui.theme.TextMutedDark
import com.athenialabs.reserix.ui.theme.TextPrimaryDark
import com.athenialabs.reserix.ui.theme.TextSecondaryDark

@Composable
fun AuthScreenScaffold(
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        PrimaryBlue.copy(alpha = 0.11f),
                        AccentPurple.copy(alpha = 0.07f),
                        Color.Transparent
                    ),
                    radius = 980f
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            PrimaryBlue.copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            contentPadding = PaddingValues(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 34.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SurfaceMutedDark)
                            .border(1.dp, BorderDark, RoundedCornerShape(14.dp)),
                        onClick = onBack
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(19.dp),
                            tint = TextPrimaryDark
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = PrimaryBlue.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.18f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(PrimaryBlue, CircleShape)
                            )
                            Text(
                                text = "SECURE DEMO",
                                color = PrimaryBlue,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            item {
                content()
            }
        }
    }
}

@Composable
fun AuthBrandHeader(
    title: String,
    subtitle: String,
    icon: ImageVector
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            PrimaryBlue.copy(alpha = 0.16f),
                            AccentPurple.copy(alpha = 0.16f)
                        )
                    )
                )
                .border(1.dp, PrimaryBlue.copy(alpha = 0.20f), RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(25.dp),
                tint = PrimaryBlue
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                color = TextPrimaryDark,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black
            )

            Text(
                text = subtitle,
                color = TextSecondaryDark,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun AuthCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PrimaryBlue.copy(alpha = 0.32f),
                        BorderDark
                    )
                ),
                shape = RoundedCornerShape(28.dp)
            ),
        shape = RoundedCornerShape(28.dp),
        color = SurfaceDark
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            content()
        }
    }
}

@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        modifier = modifier.fillMaxWidth(),
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        leadingIcon = {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = PrimaryBlue
            )
        },
        trailingIcon = trailingIcon,
        singleLine = true,
        isError = isError,
        supportingText = {
            if (isError && errorText != null) {
                Text(errorText)
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(17.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TextPrimaryDark,
            unfocusedTextColor = TextPrimaryDark,
            focusedLabelColor = PrimaryBlue,
            unfocusedLabelColor = TextSecondaryDark,
            focusedPlaceholderColor = TextMutedDark,
            unfocusedPlaceholderColor = TextMutedDark,
            cursorColor = PrimaryBlue,
            errorCursorColor = ErrorRed,
            focusedBorderColor = PrimaryBlue,
            unfocusedBorderColor = BorderStrongDark,
            errorBorderColor = ErrorRed,
            focusedContainerColor = Color(0xFF090D18),
            unfocusedContainerColor = Color(0xFF090D18),
            errorContainerColor = Color(0xFF090D18)
        )
    )
}

@Composable
fun AuthPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector,
    passwordVisible: Boolean,
    onToggleVisible: () -> Unit,
    isError: Boolean = false,
    errorText: String? = null
) {
    AuthTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        isError = isError,
        errorText = errorText,
        keyboardType = KeyboardType.Password,
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            Text(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(SurfaceVariantDark)
                    .clickable(onClick = onToggleVisible)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                text = if (passwordVisible) "HIDE" else "SHOW",
                color = PrimaryBlue,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Black
            )
        }
    )
}

@Composable
fun AuthPrimaryAction(
    text: String,
    enabled: Boolean,
    icon: ImageVector,
    onClick: () -> Unit
) {
    ReserixPrimaryButton(
        text = text,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        leadingIcon = icon,
        onClick = onClick
    )
}

@Composable
fun AuthDivider(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(BorderDark)
        )
        Text(
            modifier = Modifier.padding(horizontal = 10.dp),
            text = text,
            color = TextMutedDark,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(BorderDark)
        )
    }
}

@Composable
fun DemoAccountButton(
    label: String,
    description: String,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        color = accent.copy(alpha = 0.07f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label.take(1),
                    color = accent,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    color = accent,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = description,
                    color = TextSecondaryDark,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun AuthBottomLink(
    text: String,
    actionText: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            color = TextSecondaryDark,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 6.dp, vertical = 6.dp),
                text = actionText,
                color = PrimaryBlue,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.ExtraBold
            )
    }
}

@Composable
fun PasswordStrengthMeter(password: String) {
    val strength = when {
        password.length >= 10 && password.any { it.isDigit() } && password.any { !it.isLetterOrDigit() } -> 3
        password.length >= 8 -> 2
        password.length >= 1 -> 1
        else -> 0
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            when {
                                index >= strength -> SurfaceVariantDark
                                strength == 1 -> ErrorRed.copy(alpha = 0.85f)
                                strength == 2 -> Color(0xFFF59E0B)
                                else -> Color(0xFF34D399)
                            }
                        )
                )
            }
        }

        Text(
            text = when (strength) {
                0 -> "Use at least 8 characters for the mock account."
                1 -> "Weak password"
                2 -> "Good password"
                else -> "Strong password"
            },
            color = TextMutedDark,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
fun AuthErrorBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ErrorRed.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.30f))
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            text = message,
            color = ErrorRed,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}
