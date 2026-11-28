/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain.model

/** Lectura breve de un programa, agrupada por una categoría de texto libre. */
data class Lesson(
    val id: Int,
    val program: String,
    val title: String,
    val category: String,
    val summary: String,
    val content: String,
    val keyTips: List<String>,
) {
    fun matches(query: String): Boolean = query.isBlank() ||
        title.contains(query, ignoreCase = true) ||
        summary.contains(query, ignoreCase = true) ||
        content.contains(query, ignoreCase = true)
}

/** Pregunta de autoevaluación al final de las lecciones; no suma estadísticas. */
data class LessonQuizQuestion(
    val id: Int,
    val program: String,
    val text: String,
    val isTrue: Boolean,
    val explanation: String,
)

/** Lecciones y autoevaluación de un programa. */
data class LessonBook(
    val lessons: List<Lesson>,
    val quiz: List<LessonQuizQuestion>,
) {
    val isEmpty: Boolean get() = lessons.isEmpty() && quiz.isEmpty()

    /** Categorías sin repetir, en el orden en que aparecen en el contenido. */
    val categories: List<String> get() = lessons.map { it.category }.distinct()

    companion object {
        val EMPTY = LessonBook(emptyList(), emptyList())
    }
}
