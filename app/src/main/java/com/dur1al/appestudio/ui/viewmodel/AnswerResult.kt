/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import com.dur1al.appestudio.domain.model.Question

/**
 * Respuesta del usuario a una pregunta. [userAnswer] es null si no respondió
 * (examen entregado con preguntas en blanco o tiempo agotado en Supervivencia).
 */
data class AnswerResult(
    val question: Question,
    val userAnswer: Boolean?,
) {
    val isAnswered: Boolean get() = userAnswer != null
    val isCorrect: Boolean get() = userAnswer == question.isTrue
}
