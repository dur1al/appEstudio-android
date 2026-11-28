/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dur1al.appestudio.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

/** Preferencias de experiencia que leen varias pantallas a la vez. */
data class UserPreferences(
    val animationsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val celebrationEffectsEnabled: Boolean = true,
    val hasReviewed: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)

/** Recibe el DataStore por constructor para poder usar uno temporal en los tests. */
class DataStoreManager(private val dataStore: DataStore<Preferences>) {

    companion object {
        private const val BEST_STREAK_PREFIX = "best_streak_"
        private val ANIMATIONS_ENABLED_KEY = booleanPreferencesKey("animations_enabled")
        private val HAPTICS_ENABLED_KEY = booleanPreferencesKey("haptics_enabled")
        private val CELEBRATION_EFFECTS_KEY = booleanPreferencesKey("celebration_effects")
        private val HAS_REVIEWED_KEY = booleanPreferencesKey("has_reviewed")
        private val ACTIVE_PROGRAM_KEY = stringPreferencesKey("active_program")
        private val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        private val CONTENT_VERSION_KEY = intPreferencesKey("content_version")
        private val CONTENT_FINGERPRINT_KEY = intPreferencesKey("content_fingerprint")

        private fun bestStreakKey(programId: String) = intPreferencesKey(BEST_STREAK_PREFIX + programId)
    }

    private val safeData: Flow<Preferences> = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    /** id del programa elegido; null si nunca se eligió. Puede apuntar a un programa retirado. */
    val activeProgramIdFlow: Flow<String?> = safeData.map { it[ACTIVE_PROGRAM_KEY] }.distinctUntilChanged()

    /** Mejor racha de Supervivencia en un programa: cada programa lleva la suya. */
    fun bestStreakFlow(programId: String): Flow<Int> = safeData.map { it[bestStreakKey(programId)] ?: 0 }.distinctUntilChanged()

    val userPreferencesFlow: Flow<UserPreferences> = safeData.map { preferences ->
        UserPreferences(
            animationsEnabled = preferences[ANIMATIONS_ENABLED_KEY] ?: true,
            hapticsEnabled = preferences[HAPTICS_ENABLED_KEY] ?: true,
            celebrationEffectsEnabled = preferences[CELEBRATION_EFFECTS_KEY] ?: true,
            hasReviewed = preferences[HAS_REVIEWED_KEY] ?: false,
            themeMode = preferences[THEME_MODE_KEY]
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
        )
    }.distinctUntilChanged()

    suspend fun saveActiveProgramId(id: String) {
        dataStore.edit { preferences ->
            preferences[ACTIVE_PROGRAM_KEY] = id
        }
    }

    suspend fun saveBestSurvivalStreak(programId: String, streak: Int) {
        val key = bestStreakKey(programId)
        dataStore.edit { preferences ->
            if (streak > (preferences[key] ?: 0)) preferences[key] = streak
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

    suspend fun getContentVersion(): Int = safeData.first()[CONTENT_VERSION_KEY] ?: 0

    /** Huella del paquete instalado (ver ContentSync); null si nunca se registró. */
    suspend fun getContentFingerprint(): Int? = safeData.first()[CONTENT_FINGERPRINT_KEY]

    suspend fun setInstalledContent(version: Int, fingerprint: Int) {
        dataStore.edit { preferences ->
            preferences[CONTENT_VERSION_KEY] = version
            preferences[CONTENT_FINGERPRINT_KEY] = fingerprint
        }
    }

    /** Borra el progreso de todos los programas; conserva ajustes y el registro del contenido instalado. */
    suspend fun clearAllData() {
        dataStore.edit { preferences ->
            preferences.asMap().keys.filter { it.name.startsWith(BEST_STREAK_PREFIX) }.forEach { preferences.remove(it) }
            preferences[HAS_REVIEWED_KEY] = false
        }
    }
}
