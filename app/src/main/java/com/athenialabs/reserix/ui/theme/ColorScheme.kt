package com.athenialabs.reserix.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme

val ReserixDarkColorScheme = darkColorScheme(
    primary = ReserixColors.Primary,
    onPrimary = ReserixColors.DarkTextPrimary,
    background = ReserixColors.DarkBackground,
    onBackground = ReserixColors.DarkTextPrimary,
    surface = ReserixColors.DarkSurface,
    onSurface = ReserixColors.DarkTextPrimary,
    surfaceVariant = ReserixColors.DarkSurfaceVariant,
    onSurfaceVariant = ReserixColors.DarkTextSecondary,
    error = ReserixColors.Error
)

val ReserixLightColorScheme = lightColorScheme(
    primary = ReserixColors.PrimaryDark,
    onPrimary = ReserixColors.LightSurface,
    background = ReserixColors.LightBackground,
    onBackground = ReserixColors.LightTextPrimary,
    surface = ReserixColors.LightSurface,
    onSurface = ReserixColors.LightTextPrimary,
    surfaceVariant = ReserixColors.LightSurfaceVariant,
    onSurfaceVariant = ReserixColors.LightTextSecondary,
    error = ReserixColors.Error
)