/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.data.content

import kotlinx.serialization.Serializable

/*
 * Formato del paquete de contenido. Está documentado en docs/CONTENT_FORMAT.md y validado por
 * los JSON Schema de content/schema/. Cualquier cambio aquí debe reflejarse en ambos.
 * Un campo con valor por defecto es opcional en el JSON.
 */

/** programs.json */
@Serializable
data class ProgramsFileDto(
    val schemaVersion: Int = 1,
    val contentVersion: Int,
    val programs: List<ProgramDto>,
)

@Serializable
data class ProgramDto(
    val id: String,
    val title: String,
    val description: String = "",
    val exam: ExamDto = ExamDto(),
    val modules: List<ModuleDto> = emptyList(),
    val links: List<LinkDto> = emptyList(),
)

@Serializable
data class ExamDto(
    val questionCount: Int = 40,
    val durationMinutes: Int = 45,
    val passPercent: Int = 60,
)

@Serializable
data class ModuleDto(
    val code: String,
    val title: String,
)

@Serializable
data class LinkDto(
    val title: String,
    val url: String,
    val description: String = "",
)

/** questions.json */
@Serializable
data class QuestionsFileDto(val questions: List<QuestionDto>)

@Serializable
data class QuestionDto(
    val id: Int,
    val program: String,
    val module: String,
    val isTrue: Boolean,
    val text: String,
    val explanation: String,
    val reference: String = "",
    /** Solo para el autor del contenido: marca datos que conviene verificar. La app lo ignora. */
    val needsReview: Boolean = false,
)

/** glossary.json es un arreglo de estos términos. */
@Serializable
data class GlossaryDto(
    val term: String,
    val definition: String,
    val category: String,
    val program: String? = null,
)

/** lessons.json (opcional) */
@Serializable
data class LessonsFileDto(
    val lessons: List<LessonDto> = emptyList(),
    val quiz: List<LessonQuizDto> = emptyList(),
)

@Serializable
data class LessonDto(
    val id: Int,
    val program: String,
    val title: String,
    val category: String,
    val summary: String,
    val content: String,
    val keyTips: List<String> = emptyList(),
)

@Serializable
data class LessonQuizDto(
    val id: Int,
    val program: String,
    val text: String,
    val isTrue: Boolean,
    val explanation: String,
)
