package com.dur1al.os10test.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dur1al.os10test.domain.model.AppMode
import com.dur1al.os10test.domain.model.ThemeMode
import com.dur1al.os10test.domain.repository.QuizRepository
import com.dur1al.os10test.util.DataStoreManager
import com.dur1al.os10test.util.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuestionBankCounts(val os10: Int = 0, val cctv: Int = 0)

/** Eventos de una sola vez (mensajes) para la pantalla. */
enum class SettingsEvent { RESET_OK, RESET_FAILED }

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: QuizRepository,
    private val dataStoreManager: DataStoreManager
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = dataStoreManager.userPreferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())

    private val _counts = MutableStateFlow(QuestionBankCounts())
    val counts: StateFlow<QuestionBankCounts> = _counts.asStateFlow()

    private val _events = Channel<SettingsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            runCatching {
                QuestionBankCounts(
                    os10 = repository.getQuestionCount(AppMode.OS10),
                    cctv = repository.getQuestionCount(AppMode.CCTV)
                )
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
