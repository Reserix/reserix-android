package com.athenialabs.reserix.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class AppState {

    var themeMode by mutableStateOf(AppThemeMode.DARK)

    fun toggleTheme() {
        themeMode = when (themeMode) {
            AppThemeMode.DARK -> AppThemeMode.LIGHT
            AppThemeMode.LIGHT -> AppThemeMode.DARK
        }
    }

    var pendingScreeningId: Long? by mutableStateOf(null)

    var pendingSeatLabels: String? by mutableStateOf(null)

    var pendingTotalPrice: Int? by mutableStateOf(null)

    fun savePendingReservationIntent(
        screeningId: Long,
        seatLabels: String,
        totalPrice: Int
    ) {
        pendingScreeningId = screeningId
        pendingSeatLabels = seatLabels
        pendingTotalPrice = totalPrice
    }

    fun clearPendingReservationIntent() {
        pendingScreeningId = null
        pendingSeatLabels = null
        pendingTotalPrice = null
    }
}