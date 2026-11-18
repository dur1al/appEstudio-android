/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dur1al.appestudio.domain.model.Attempt
import com.dur1al.appestudio.domain.model.ExamRules
import com.dur1al.appestudio.domain.model.ModuleStat
import com.dur1al.appestudio.domain.model.Question
import com.dur1al.appestudio.domain.model.StudyModule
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
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class BadgeType { FIRST_STEP, PASSED, STREAK, PERFECTIONIST }

data class Badge(
    val type: BadgeType,
    val isUnlocked: Boolean,
)

/** Dominio de un área: [accuracy] es null si aún no se respondió ninguna pregunta. */
data class ModuleProgress(
    val module: StudyModule,
    val totalQuestions: Int,
    val seenQuestions: Int,
    val answeredCount: Int,
    val accuracy: Float?,
)

data class HistoryUiState(
    val mostFailedQuestions: List<Question> = emptyList(),
    val recentAttempts: List<Attempt> = emptyList(),
    val averageScore: Float = 0f,
    val program: StudyProgram? = null,
    val badges: List<Badge> = emptyList(),
    val moduleProgress: List<ModuleProgress> = emptyList(),
    val pendingReviewCount: Int = 0,
    val isLoading: Boolean = true,
) {
    /** Área con peor porcentaje de acierto (entre las ya practicadas) para sugerir repaso. */
    val weakestModule: ModuleProgress?
        get() {
            val measured = moduleProgress.filter { it.answeredCount >= MIN_ANSWERS_FOR_WEAKEST && it.accuracy != null }
            if (measured.size < 2) return null
            val passRatio = program?.exam?.passRatio ?: ExamRules.DEFAULT_PASS_RATIO
            return measured.minBy { it.accuracy!! }.takeIf { it.accuracy!! < passRatio }
        }

    companion object {
        /** Respuestas mínimas en un área para considerarla en "tu área más débil". */
        const val MIN_ANSWERS_FOR_WEAKEST = 5
    }
}

/**
 * Rendimiento reactivo: se actualiza solo al terminar un examen/práctica, al cambiar
 * de programa o al reiniciar el progreso, sin necesidad de recargar la pestaña.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: QuizRepository,
    private val programRepository: ProgramRepository,
    private val dataStoreManager: DataStoreManager,
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = programRepository.observeActiveProgram()
        .flatMapLatest { program ->
            if (program == null) return@flatMapLatest flowOf(HistoryUiState(isLoading = false))
            val id = program.id
            combine(
                repository.observeRecentAttempts(id),
                repository.observeMostFailedQuestions(id),
                repository.observeAverageScore(id),
                repository.observeModuleStats(id),
                combine(dataStoreManager.bestStreakFlow(id), repository.observeReviewCount(id).catch { emit(0) }, ::Pair),
            ) { attempts, failed, avg, moduleStats, (bestStreak, reviewCount) ->
                HistoryUiState(
                    mostFailedQuestions = failed,
                    recentAttempts = attempts,
                    averageScore = avg ?: 0f,
                    program = program,
                    badges = buildBadges(attempts, bestStreak, program.exam.passRatio),
                    moduleProgress = buildModuleProgress(program, moduleStats),
                    pendingReviewCount = reviewCount,
                    isLoading = false,
                )
            }
        }
        .catch { emit(HistoryUiState(isLoading = false)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HistoryUiState(),
        )

    private fun buildBadges(attempts: List<Attempt>, bestStreak: Int, passRatio: Float): List<Badge> {
        // Solo intentos completos cuentan para las insignias de nota (no una práctica de 3 preguntas)
        fun passed(a: Attempt, ratio: Float) =
            a.totalQuestions >= ExamRules.MIN_QUESTIONS_FOR_GRADE && a.score.toFloat() / a.totalQuestions >= ratio
        return listOf(
            Badge(BadgeType.FIRST_STEP, attempts.isNotEmpty()),
            Badge(BadgeType.PASSED, attempts.any { passed(it, passRatio) }),
            Badge(BadgeType.STREAK, bestStreak >= 3),
            Badge(BadgeType.PERFECTIONIST, attempts.any { passed(it, 0.9f) }),
        )
    }

    /** Una fila por área declarada en el programa, en el orden del contenido. */
    private fun buildModuleProgress(program: StudyProgram, stats: List<ModuleStat>): List<ModuleProgress> {
        val byCode = stats.associateBy { it.module }
        return program.modules.mapNotNull { module ->
            val stat = byCode[module.code] ?: return@mapNotNull null
            val answered = stat.correct + stat.failed
            ModuleProgress(
                module = module,
                totalQuestions = stat.total,
                seenQuestions = stat.seen,
                answeredCount = answered,
                accuracy = if (answered > 0) stat.correct.toFloat() / answered else null,
            )
        }
    }
}
