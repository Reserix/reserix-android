package com.athenialabs.reserix.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.athenialabs.reserix.core.storage.AppPreferences
import com.athenialabs.reserix.ui.theme.ReserixTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppRoot() {

    val context = LocalContext.current

    val appState = remember {
        AppState()
    }

    val preferences = remember {
        AppPreferences(context)
    }

    LaunchedEffect(Unit) {
        preferences.themeMode.collectLatest { savedMode ->
            appState.themeMode = runCatching {
                AppThemeMode.valueOf(savedMode)
            }.getOrDefault(AppThemeMode.DARK)
        }
    }

    ReserixTheme(
        darkTheme = appState.themeMode == AppThemeMode.DARK
    ) {
        MainScreen(
            appState = appState,
            preferences = preferences
        )
    }
}