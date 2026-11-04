package com.dur1al.os10test.ui.viewmodel

import com.dur1al.os10test.data.local.QuestionEntity
import com.dur1al.os10test.domain.model.AppMode
import com.dur1al.os10test.domain.model.QuizSource

sealed interface QuizUiState {
    data object Loading : QuizUiState

    data class Active(
        val currentQuestion: QuestionEntity,
        val questionIndex: Int,
        val totalQuestions: Int,
        val score: Int,
        val isAnswerSelected: Boolean,
        val timeLeftMillis: Long,
        val results: List<AnswerResult>,
        val appMode: AppMode = AppMode.OS10,
        val source: QuizSource = QuizSource.RANDOM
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
        val appMode: AppMode = AppMode.OS10
    ) : QuizUiState

    /** No hay preguntas para lo pedido (p. ej. repaso de errores sin errores pendientes). */
    data class Empty(val source: QuizSource) : QuizUiState

    data object Error : QuizUiState
}
