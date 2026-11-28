/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import com.dur1al.appestudio.domain.model.ExamRules
import com.dur1al.appestudio.domain.model.Question
import com.dur1al.appestudio.domain.model.QuizSource

sealed interface QuizUiState {
    data object Loading : QuizUiState

    data class Active(
        val currentQuestion: Question,
        val questionIndex: Int,
        val totalQuestions: Int,
        val score: Int,
        val isAnswerSelected: Boolean,
        val timeLeftMillis: Long,
        val results: List<AnswerResult>,
        val programTitle: String = "",
        val source: QuizSource = QuizSource.RANDOM,
    ) : QuizUiState {
        val lastResult: AnswerResult? get() = if (isAnswerSelected) results.lastOrNull() else null
    }

    data class GameOver(
        val score: Int,
        val totalQuestions: Int,
        val results: List<AnswerResult>,
        val passed: Boolean,
        val percentage: Int,
        val source: QuizSource = QuizSource.RANDOM,
        val programTitle: String = "",
        val passRatio: Float = ExamRules.DEFAULT_PASS_RATIO,
    ) : QuizUiState

    /** No hay preguntas para lo pedido (p. ej. repaso de errores sin errores pendientes). */
    data class Empty(val source: QuizSource) : QuizUiState

    data object Error : QuizUiState
}
