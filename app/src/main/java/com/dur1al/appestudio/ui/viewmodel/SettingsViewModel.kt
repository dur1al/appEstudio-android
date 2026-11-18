/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dur1al.appestudio.domain.model.ThemeMode
import com.dur1al.appestudio.domain.repository.ProgramRepository
import com.dur1al.appestudio.domain.repository.QuizRepository
import com.dur1al.appestudio.util.DataStoreManager
import com.dur1al.appestudio.util.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Preguntas instaladas de un programa, para mostrar en Ajustes qué trae esta compilación. */
data class ProgramCount(
    val title: String,
    val questions: Int,
)

/** Eventos de una sola vez (mensajes) para la pantalla. */
enum class SettingsEvent { RESET_OK, RESET_FAILED }

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: QuizRepository,
    private val programRepository: ProgramRepository,
    private val dataStoreManager: DataStoreManager,
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = dataStoreManager.userPreferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())

    private val _counts = MutableStateFlow<List<ProgramCount>>(emptyList())
    val counts: StateFlow<List<ProgramCount>> = _counts.asStateFlow()

    private val _events = Channel<SettingsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            runCatching {
                programRepository.observePrograms().first().map { ProgramCount(it.title, repository.getQuestionCount(it.id)) }
            }.onSuccess { counts -> _counts.update { counts } }
                .onFailure { Log.e(TAG, "No se pudo contar el banco de preguntas", it) }
        }
    }

    fun setAnimationsEnabled(enabled: Boolean) = launchEdit { dataStoreManager.setAnimationsEnabled(enabled) }

    fun setHapticsEnabled(enabled: Boolean) = launchEdit { dataStoreManager.setHapticsEnabled(enabled) }

    fun setCelebrationEffectsEnabled(enabled: Boolean) = launchEdit { dataStoreManager.setCelebrationEffectsEnabled(enabled) }

    fun setThemeMode(mode: ThemeMode) = launchEdit { dataStoreManager.setThemeMode(mode) }

    /** Borra rachas, intentos y estadísticas por pregunta (el contenido se conserva). */
    fun resetProgress() {
        viewModelScope.launch {
            val event = try {
                dataStoreManager.clearAllData()
                repository.resetProgress()
                SettingsEvent.RESET_OK
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "No se pudo restablecer el progreso", e)
                SettingsEvent.RESET_FAILED
            }
            _events.send(event)
        }
    }

    private fun launchEdit(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }

    private companion object {
        const val TAG = "SettingsViewModel"
    }
}
