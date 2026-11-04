package com.dur1al.os10test.domain.model

/** Reglas de evaluación compartidas por práctica, examen e historial. */
object ExamRules {
    /** Nota mínima de aprobación (60 %). */
    const val PASS_RATIO = 0.6f

    fun isPassing(score: Int, total: Int): Boolean =
        total > 0 && score.toFloat() / total >= PASS_RATIO

    fun percentage(score: Int, total: Int): Int =
        if (total <= 0) 0 else (score * 100) / total

    fun examQuestionCount(mode: AppMode): Int = if (mode == AppMode.CCTV) 40 else 60

    fun examDurationMinutes(mode: AppMode): Int = if (mode == AppMode.CCTV) 45 else 60

    fun examDurationMillis(mode: AppMode): Long = examDurationMinutes(mode) * 60_000L

    /**
     * Desglose de un examen por área, ordenado de peor a mejor porcentaje.
     * @param answers pares (código de módulo, acertada).
     */
    fun breakdownByModule(answers: List<Pair<String, Boolean>>): List<ModuleScore> =
        answers.groupBy({ it.first }, { it.second })
            .map { (module, hits) -> ModuleScore(module, correct = hits.count { it }, total = hits.size) }
            .sortedWith(compareBy<ModuleScore> { it.ratio }.thenBy { it.module })

    /** Mínimo de preguntas para que un intento cuente para insignias de nota. */
    const val MIN_QUESTIONS_FOR_GRADE = 15

    /** Tiempo por pregunta en práctica libre. */
    const val PRACTICE_MILLIS_PER_QUESTION = 60_000L
}

/** Resultado de un área dentro de un examen. */
data class ModuleScore(val module: String, val correct: Int, val total: Int) {
    val ratio: Float get() = if (total == 0) 0f else correct.toFloat() / total
    val isPassing: Boolean get() = ExamRules.isPassing(correct, total)
}

/** De dónde salen las preguntas de una práctica. */
enum class QuizSource {
    RANDOM,
    /** Repaso de errores (preguntas con más fallos que aciertos). */
    REVIEW,
    /** Un área temática concreta ([StudyModule]). */
    MODULE
}
