/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain.model

/**
 * Enunciado verdadero/falso del banco, junto con las estadísticas locales del usuario.
 *
 * @property module código de un [StudyModule] de su programa.
 * @property reference fuente opcional que respalda la explicación (ley, libro, documentación).
 * @property program id del [StudyProgram] al que pertenece.
 */
data class Question(
    val id: Int,
    val text: String,
    val isTrue: Boolean,
    val explanation: String,
    val reference: String = "",
    val program: String = "",
    val module: String = "",
    val timesFailed: Int = 0,
    val timesCorrect: Int = 0,
) {
    /** El usuario la ha fallado más veces de las que la ha acertado. */
    val needsReview: Boolean get() = timesFailed > timesCorrect
}

/** Intento terminado (práctica o examen) guardado en el historial. */
data class Attempt(
    val id: Int,
    val date: Long,
    val score: Int,
    val totalQuestions: Int,
    /** Etiqueta visible: "Examen", "Práctica libre", "Área · Redes"... */
    val label: String,
    val programId: String,
)

/** Término del glosario. [program] `null` = se muestra en todos los programas. */
data class GlossaryTerm(
    val term: String,
    val definition: String,
    val category: String,
    val program: String? = null,
)

/** Resumen de dominio por área temática. */
data class ModuleStat(
    val module: String,
    val total: Int,
    val seen: Int,
    val correct: Int,
    val failed: Int,
)
