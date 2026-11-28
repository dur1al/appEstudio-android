/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dur1al.appestudio.domain.model.StudyModule
import com.dur1al.appestudio.domain.model.StudyProgram
import com.dur1al.appestudio.domain.repository.LessonRepository
import com.dur1al.appestudio.domain.repository.ProgramRepository
import com.dur1al.appestudio.domain.repository.QuizRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Un área con las preguntas que tiene instaladas. */
data class ModuleEntry(
    val module: StudyModule,
    val questionCount: Int,
)

data class StudyUiState(
    val isLoading: Boolean = true,
    val program: StudyProgram? = null,
    val modules: List<ModuleEntry> = emptyList(),
    val hasLessons: Boolean = false,
) {
    val hasLinks: Boolean get() = program?.links?.isNotEmpty() == true
}

/** Centro de estudio: qué áreas tiene el programa activo y qué materiales extra trae. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StudyViewModel @Inject constructor(
    private val repository: QuizRepository,
    private val programRepository: ProgramRepository,
    private val lessonRepository: LessonRepository,
) : ViewModel() {

    val uiState: StateFlow<StudyUiState> = programRepository.observeActiveProgram()
        .flatMapLatest { program ->
            if (program == null) return@flatMapLatest flowOf(StudyUiState(isLoading = false))
            val hasLessons = flow { emit(!lessonRepository.getLessons(program.id).isEmpty) }
            hasLessons.flatMapLatest { lessons ->
                repository.observeModuleStats(program.id).map { stats ->
                    val totals = stats.associate { it.module to it.total }
                    StudyUiState(
                        isLoading = false,
                        program = program,
                        modules = program.modules.map { ModuleEntry(it, totals[it.code] ?: 0) },
                        hasLessons = lessons,
                    )
                }
            }
        }
        .catch { emit(StudyUiState(isLoading = false)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StudyUiState())
}
