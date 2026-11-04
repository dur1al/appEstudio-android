package com.dur1al.os10test.ui.viewmodel

import com.dur1al.os10test.data.local.QuestionEntity

/**
 * Respuesta del usuario a una pregunta. [userAnswer] es null si no respondió
 * (examen entregado con preguntas en blanco o tiempo agotado en Supervivencia).
 */
data class AnswerResult(
    val question: QuestionEntity,
    val userAnswer: Boolean?
) {
    val isAnswered: Boolean get() = userAnswer != null
    val isCorrect: Boolean get() = userAnswer == question.isTrue
}
