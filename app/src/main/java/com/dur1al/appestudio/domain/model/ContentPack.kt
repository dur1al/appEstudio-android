/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain.model

/**
 * Paquete de contenido ya leído. Preguntas y glosario se instalan en la base; programas y
 * lecciones se sirven desde memoria porque son contenido estático del APK.
 */
data class ContentPack(
    val contentVersion: Int,
    val programs: List<StudyProgram>,
    val questions: List<Question>,
    val glossary: List<GlossaryTerm>,
    val lessons: LessonBook = LessonBook.EMPTY,
)

enum class IssueSeverity {
    /** El paquete no se instala. */
    ERROR,

    /** Se instala, pero la experiencia de estudio queda coja. */
    WARNING,
}

data class ContentIssue(
    val severity: IssueSeverity,
    val message: String,
)
