/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class Screen {
    @Serializable
    data object Home : Screen()

    /**
     * Práctica. [source] es un [com.dur1al.appestudio.domain.model.QuizSource] y
     * [module] un código de [com.dur1al.appestudio.domain.model.StudyModule] del programa activo; los nombres
     * de las propiedades son las claves que lee QuizViewModel desde SavedStateHandle.
     */
    @Serializable
    data class Quiz(
        val count: Int,
        val source: String = "RANDOM",
        val module: String? = null,
    ) : Screen()

    @Serializable
    data object StudyHub : Screen()

    @Serializable
    data object Glossary : Screen()

    @Serializable
    data object Flashcards : Screen()

    @Serializable
    data object History : Screen()

    @Serializable
    data object Survival : Screen()

    /** Recursos externos del programa activo. */
    @Serializable
    data object Links : Screen()

    @Serializable
    data object Exam : Screen()

    @Serializable
    data object Settings : Screen()

    /** Lecciones y autoevaluación del programa activo. */
    @Serializable
    data object Lessons : Screen()
}
