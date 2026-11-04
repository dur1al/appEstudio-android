package com.dur1al.os10test.domain.repository

import com.dur1al.os10test.data.local.GlossaryEntity
import com.dur1al.os10test.data.local.ModuleStat
import com.dur1al.os10test.data.local.QuestionEntity
import com.dur1al.os10test.data.local.QuizAttempt
import com.dur1al.os10test.domain.model.AppMode
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de acceso a preguntas, intentos y glosario. Los ViewModels dependen de esta
 * interfaz (no de Room), lo que permite probarlos con un repositorio falso.
 */
interface QuizRepository {
    suspend fun getRandomQuestions(count: Int, mode: AppMode): List<QuestionEntity>
    /** Examen balanceado: reparte [count] preguntas entre áreas según el temario. */
    suspend fun getExamQuestions(count: Int, mode: AppMode): List<QuestionEntity>
    suspend fun getQuestionsByModule(count: Int, moduleCode: String): List<QuestionEntity>
    suspend fun getReviewQuestions(count: Int, mode: AppMode): List<QuestionEntity>
    /** Devuelve las preguntas en el mismo orden que [ids] (para restaurar un examen). */
    suspend fun getQuestionsByIds(ids: List<Int>): List<QuestionEntity>
    suspend fun getQuestionCount(mode: AppMode): Int

    suspend fun recordAnswer(questionId: Int, isCorrect: Boolean)
    suspend fun insertAttempt(score: Int, total: Int, label: String, mode: AppMode)

    fun observeReviewCount(mode: AppMode): Flow<Int>
    fun observeRecentAttempts(mode: AppMode): Flow<List<QuizAttempt>>
    fun observeAverageScore(mode: AppMode): Flow<Float?>
    fun observeMostFailedQuestions(mode: AppMode): Flow<List<QuestionEntity>>
    fun observeModuleStats(): Flow<List<ModuleStat>>

    suspend fun getGlossary(): List<GlossaryEntity>

    suspend fun resetProgress()
}
