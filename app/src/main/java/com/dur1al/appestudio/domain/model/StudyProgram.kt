/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain.model

/**
 * Reglas del simulacro de un programa. Cada paquete de contenido fija las suyas: un examen de
 * conducir no se rinde igual que una certificación técnica.
 */
data class ExamConfig(
    val questionCount: Int = 40,
    val durationMinutes: Int = 45,
    val passPercent: Int = 60,
) {
    val passRatio: Float get() = passPercent / 100f
    val durationMillis: Long get() = durationMinutes * 60_000L
}

/** Área temática de un programa. [code] es el valor que usan las preguntas en `module`. */
data class StudyModule(
    val code: String,
    val title: String,
)

/** Recurso externo que el programa recomienda. Se abre en el navegador del sistema. */
data class ProgramLink(
    val title: String,
    val url: String,
    val description: String = "",
)

/**
 * Un temario completo: lo que alguien quiere aprobar o dominar. Todo lo que la app sabe de él
 * viene del paquete de contenido; el código no conoce ningún programa en particular.
 */
data class StudyProgram(
    val id: String,
    val title: String,
    val description: String = "",
    val exam: ExamConfig = ExamConfig(),
    val modules: List<StudyModule> = emptyList(),
    val links: List<ProgramLink> = emptyList(),
) {
    fun module(code: String): StudyModule? = modules.firstOrNull { it.code == code }
}
