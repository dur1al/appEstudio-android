/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain.model

/**
 * Estado del banco de preguntas del programa activo.
 *
 * Una compilación puede no traer contenido (`-Pcontent.dir=nonexistent`) o traer un programa
 * con menos preguntas que su examen: la app debe arrancar y navegar igual.
 */
sealed interface ContentStatus {
    /** No hay preguntas instaladas para el programa (o no hay programa). */
    data object Missing : ContentStatus

    /** Hay preguntas, pero menos de las que pide un examen completo. */
    data class Partial(
        val available: Int,
        val required: Int,
    ) : ContentStatus

    /** El banco alcanza para un examen completo. */
    data class Ready(val available: Int) : ContentStatus

    val hasQuestions: Boolean get() = this !is Missing

    companion object {
        /** @param required preguntas que pide el examen del programa ([ExamConfig.questionCount]). */
        fun of(available: Int, required: Int): ContentStatus = when {
            available <= 0 -> Missing
            available < required -> Partial(available, required)
            else -> Ready(available)
        }
    }
}
