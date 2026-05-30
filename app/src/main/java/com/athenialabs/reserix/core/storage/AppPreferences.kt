package com.athenialabs.reserix.core.storage

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(
    name = "reserix_preferences"
)

class AppPreferences(
    private val context: Context
) {

    private val themeModeKey = stringPreferencesKey(PreferenceKeys.THEME_MODE)

    val themeMode: Flow<String> =
        context.dataStore.data.map { preferences ->
            preferences[themeModeKey] ?: PreferenceDefaults.DEFAULT_THEME_MODE
        }

    suspend fun saveThemeMode(
        themeMode: String
    ) {
        context.dataStore.edit { preferences ->
            preferences[themeModeKey] = themeMode
        }
    }
}