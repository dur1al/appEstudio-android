package com.dur1al.os10test.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class Screen {
    @Serializable
    data object Home : Screen()

    /**
     * Práctica. [source] es un [com.dur1al.os10test.domain.model.QuizSource] y
     * [module] un código de [com.dur1al.os10test.domain.model.StudyModule]; los nombres
     * de las propiedades son las claves que lee QuizViewModel desde SavedStateHandle.
     */
    @Serializable
    data class Quiz(
        val count: Int,
        val source: String = "RANDOM",
        val module: String? = null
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

    @Serializable
    data object SPDPortal : Screen()

    @Serializable
    data object Exam : Screen()

    @Serializable
    data object Settings : Screen()

    @Serializable
    data object CctvStudy : Screen()
}
