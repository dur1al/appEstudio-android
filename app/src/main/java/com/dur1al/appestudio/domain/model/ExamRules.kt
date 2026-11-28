/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain.model

/**
 * Reglas de evaluación compartidas por práctica, examen e historial. La cantidad de preguntas,
 * la duración y el porcentaje de aprobación de cada examen vienen del programa ([ExamConfig]).
 */
object ExamRules {
    /** Aprobación cuando no hay un programa que fije otra (60 %). */
    const val DEFAULT_PASS_RATIO = 0.6f

    fun isPassing(score: Int, total: Int, passRatio: Float = DEFAULT_PASS_RATIO): Boolean =
        total > 0 && score.toFloat() / total >= passRatio

    fun percentage(score: Int, total: Int): Int = if (total <= 0) 0 else (score * 100) / total

    /**
     * Desglose de un examen por área, ordenado de peor a mejor porcentaje.
     * @param answers pares (código de módulo, acertada).
     */
    fun breakdownByModule(answers: List<Pair<String, Boolean>>): List<ModuleScore> = answers.groupBy({ it.first }, { it.second })
        .map { (module, hits) -> ModuleScore(module, correct = hits.count { it }, total = hits.size) }
        .sortedWith(compareBy<ModuleScore> { it.ratio }.thenBy { it.module })

    /** Mínimo de preguntas para que un intento cuente para insignias de nota. */
    const val MIN_QUESTIONS_FOR_GRADE = 15

    /** Tiempo por pregunta en práctica libre. */
    const val PRACTICE_MILLIS_PER_QUESTION = 60_000L
}

/** Resultado de un área dentro de un examen. */
data class ModuleScore(
    val module: String,
    val correct: Int,
    val total: Int,
) {
    val ratio: Float get() = if (total == 0) 0f else correct.toFloat() / total
    fun isPassing(passRatio: Float = ExamRules.DEFAULT_PASS_RATIO): Boolean = ExamRules.isPassing(correct, total, passRatio)
}

/** De dónde salen las preguntas de una práctica. */
enum class QuizSource {
    RANDOM,

    /** Repaso de errores (preguntas con más fallos que aciertos). */
    REVIEW,

    /** Un área temática concreta ([StudyModule] del programa activo). */
    MODULE,
}
