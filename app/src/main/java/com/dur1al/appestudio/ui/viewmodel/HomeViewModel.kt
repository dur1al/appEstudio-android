/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dur1al.appestudio.domain.model.Attempt
import com.dur1al.appestudio.domain.model.ContentStatus
import com.dur1al.appestudio.domain.model.StudyProgram
import com.dur1al.appestudio.domain.repository.ProgramRepository
import com.dur1al.appestudio.domain.repository.QuizRepository
import com.dur1al.appestudio.util.DataStoreManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val programs: List<StudyProgram> = emptyList(),
    /** Programa que se está estudiando; null solo si la compilación no trae contenido. */
    val program: StudyProgram? = null,
    val bestStreak: Int = 0,
    /** Último intento del programa activo (práctica o examen). */
    val lastAttempt: Attempt? = null,
    /** null mientras se consulta la base; evita mostrar el aviso de banco vacío por un instante. */
    val contentStatus: ContentStatus? = null,
    val animationsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: QuizRepository,
    private val programRepository: ProgramRepository,
    private val dataStoreManager: DataStoreManager,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(programRepository.observePrograms(), programRepository.observeActiveProgram(), ::Pair)
        .flatMapLatest { (programs, program) ->
            val lastAttempt = program?.let { p -> repository.observeRecentAttempts(p.id).map { it.firstOrNull() }.catch { emit(null) } }
            val status = program?.let { p ->
                repository.observeQuestionCount(p.id)
                    .map { ContentStatus.of(it, p.exam.questionCount) }
                    .catch { emit(ContentStatus.Missing) }
            }
            combine(
                program?.let { dataStoreManager.bestStreakFlow(it.id) } ?: flowOf(0),
                lastAttempt ?: flowOf(null),
                status ?: flowOf(ContentStatus.Missing),
                dataStoreManager.userPreferencesFlow,
            ) { bestStreak, attempt, contentStatus, prefs ->
                HomeUiState(
                    programs = programs,
                    program = program,
                    bestStreak = bestStreak,
                    lastAttempt = attempt,
                    contentStatus = contentStatus,
                    animationsEnabled = prefs.animationsEnabled,
                    hapticsEnabled = prefs.hapticsEnabled,
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun selectProgram(id: String) {
        viewModelScope.launch { programRepository.setActiveProgram(id) }
    }
}
