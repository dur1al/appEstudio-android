package com.dur1al.os10test.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dur1al.os10test.domain.model.AppMode
import com.dur1al.os10test.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "os10_settings")

/** Preferencias de experiencia que leen varias pantallas a la vez. */
data class UserPreferences(
    val animationsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val celebrationEffectsEnabled: Boolean = true,
    val hasReviewed: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.DARK
)

/** Recibe el DataStore por constructor para poder usar uno temporal en los tests. */
class DataStoreManager(private val dataStore: DataStore<Preferences>) {

    companion object {
        private val BEST_STREAK_KEY = intPreferencesKey("best_streak")
        private val ANIMATIONS_ENABLED_KEY = booleanPreferencesKey("animations_enabled")
        private val HAPTICS_ENABLED_KEY = booleanPreferencesKey("haptics_enabled")
        private val CELEBRATION_EFFECTS_KEY = booleanPreferencesKey("celebration_effects")
        private val HAS_REVIEWED_KEY = booleanPreferencesKey("has_reviewed")
        private val APP_MODE_KEY = stringPreferencesKey("app_mode")
        private val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        private val CONTENT_VERSION_KEY = intPreferencesKey("content_version")
    }

    val appModeFlow: Flow<AppMode> = dataStore.data.map { preferences ->
        val modeName = preferences[APP_MODE_KEY] ?: AppMode.OS10.name
        runCatching { AppMode.valueOf(modeName) }.getOrDefault(AppMode.OS10)
    }.distinctUntilChanged()

    val bestStreakFlow: Flow<Int> = dataStore.data.map { preferences ->
        preferences[BEST_STREAK_KEY] ?: 0
    }

    val userPreferencesFlow: Flow<UserPreferences> = dataStore.data.map { preferences ->
        UserPreferences(
            animationsEnabled = preferences[ANIMATIONS_ENABLED_KEY] ?: true,
            hapticsEnabled = preferences[HAPTICS_ENABLED_KEY] ?: true,
            celebrationEffectsEnabled = preferences[CELEBRATION_EFFECTS_KEY] ?: true,
            hasReviewed = preferences[HAS_REVIEWED_KEY] ?: false,
            themeMode = preferences[THEME_MODE_KEY]
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.DARK
        )
    }.distinctUntilChanged()

    suspend fun saveAppMode(mode: AppMode) {
        dataStore.edit { preferences ->
            preferences[APP_MODE_KEY] = mode.name
        }
    }

    suspend fun saveBestSurvivalStreak(streak: Int) {
        dataStore.edit { preferences ->
            val currentBest = preferences[BEST_STREAK_KEY] ?: 0
            if (streak > currentBest) {
                preferences[BEST_STREAK_KEY] = streak
            }
        }
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[ANIMATIONS_ENABLED_KEY] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[HAPTICS_ENABLED_KEY] = enabled
        }
    }

    suspend fun setCelebrationEffectsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[CELEBRATION_EFFECTS_KEY] = enabled
        }
    }

    suspend fun setHasReviewed(hasReviewed: Boolean) {
        dataStore.edit { preferences ->
            preferences[HAS_REVIEWED_KEY] = hasReviewed
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[THEME_MODE_KEY] = mode.name
        }
    }

    suspend fun getContentVersion(): Int =
        dataStore.data.first()[CONTENT_VERSION_KEY] ?: 0

    suspend fun setContentVersion(version: Int) {
        dataStore.edit { preferences ->
            preferences[CONTENT_VERSION_KEY] = version
        }
    }

    suspend fun clearAllData() {
        dataStore.edit { preferences ->
            preferences[BEST_STREAK_KEY] = 0
            preferences[HAS_REVIEWED_KEY] = false
        }
    }
}
