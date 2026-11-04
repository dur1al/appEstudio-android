package com.dur1al.os10test.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dur1al.os10test.data.local.QuizAttempt
import com.dur1al.os10test.domain.model.AppMode
import com.dur1al.os10test.domain.repository.QuizRepository
import com.dur1al.os10test.util.DataStoreManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val appMode: AppMode = AppMode.OS10,
    val bestStreak: Int = 0,
    /** Último intento del modo activo (práctica o examen). */
    val lastAttempt: QuizAttempt? = null,
    val animationsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: QuizRepository,
    private val dataStoreManager: DataStoreManager
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = dataStoreManager.appModeFlow
        .flatMapLatest { mode ->
            combine(
                dataStoreManager.bestStreakFlow,
                repository.observeRecentAttempts(mode).map { it.firstOrNull() }.catch { emit(null) },
                dataStoreManager.userPreferencesFlow
            ) { bestStreak, lastAttempt, prefs ->
                HomeUiState(
                    appMode = mode,
                    bestStreak = bestStreak,
                    lastAttempt = lastAttempt,
                    animationsEnabled = prefs.animationsEnabled,
                    hapticsEnabled = prefs.hapticsEnabled
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun selectMode(mode: AppMode) {
        viewModelScope.launch { dataStoreManager.saveAppMode(mode) }
    }
}
