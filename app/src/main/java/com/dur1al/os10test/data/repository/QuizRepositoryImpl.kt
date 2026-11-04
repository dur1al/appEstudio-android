package com.dur1al.os10test.data.repository

import com.dur1al.os10test.data.local.ContentSeeder
import com.dur1al.os10test.data.local.GlossaryEntity
import com.dur1al.os10test.data.local.ModuleStat
import com.dur1al.os10test.data.local.QuestionEntity
import com.dur1al.os10test.data.local.QuizAttempt
import com.dur1al.os10test.data.local.QuizDao
import com.dur1al.os10test.domain.model.AppMode
import com.dur1al.os10test.domain.model.ExamBlueprint
import com.dur1al.os10test.domain.repository.QuizRepository
import com.dur1al.os10test.util.TimeSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementación sobre Room. Cada lectura espera a que [ContentSeeder] termine, así ninguna
 * pantalla ve la base vacía en el primer arranque (antes el glosario podía salir vacío).
 * Room ejecuta sus consultas suspend fuera del hilo principal.
 */
@Singleton
class QuizRepositoryImpl @Inject constructor(
    private val dao: QuizDao,
    private val seeder: ContentSeeder,
    private val timeSource: TimeSource
) : QuizRepository {

    private val AppMode.isCctv get() = this == AppMode.CCTV

    override suspend fun getRandomQuestions(count: Int, mode: AppMode): List<QuestionEntity> {
        seeder.ensureSeeded()
        return balanced(count) { isTrue -> dao.getRandomQuestionsByAnswer(count, mode.isCctv, isTrue) }
    }

    override suspend fun getExamQuestions(count: Int, mode: AppMode): List<QuestionEntity> {
        seeder.ensureSeeded()
        val available = dao.getModuleCounts(mode.isCctv).associate { it.module to it.count }
        return ExamBlueprint.allocate(available, count)
            .flatMap { (module, take) ->
                balanced(take) { isTrue -> dao.getRandomQuestionsByModuleAndAnswer(take, module, isTrue) }
            }
            .shuffled()
    }

    override suspend fun getQuestionsByModule(count: Int, moduleCode: String): List<QuestionEntity> {
        seeder.ensureSeeded()
        return balanced(count) { isTrue -> dao.getRandomQuestionsByModuleAndAnswer(count, moduleCode, isTrue) }
    }

    /** Mezcla verdaderas y falsas en partes iguales según [ExamBlueprint.splitByAnswer]. */
    private suspend fun balanced(count: Int, candidates: suspend (isTrue: Boolean) -> List<QuestionEntity>): List<QuestionEntity> {
        val trues = candidates(true)
        val falses = candidates(false)
        val (takeTrue, takeFalse) = ExamBlueprint.splitByAnswer(count, trues.size, falses.size)
        return (trues.take(takeTrue) + falses.take(takeFalse)).shuffled()
    }

    override suspend fun getReviewQuestions(count: Int, mode: AppMode): List<QuestionEntity> {
        seeder.ensureSeeded()
        return dao.getReviewQuestions(count, mode.isCctv)
    }

    override suspend fun getQuestionsByIds(ids: List<Int>): List<QuestionEntity> {
        seeder.ensureSeeded()
        val byId = dao.getQuestionsByIds(ids).associateBy { it.id }
        return ids.mapNotNull { byId[it] }
    }

    override suspend fun getQuestionCount(mode: AppMode): Int {
        seeder.ensureSeeded()
        return dao.getQuestionCount(mode.isCctv)
    }

    override suspend fun recordAnswer(questionId: Int, isCorrect: Boolean) {
        dao.recordAnswer(
            id = questionId,
            correct = if (isCorrect) 1 else 0,
            failed = if (isCorrect) 0 else 1,
            answeredAt = timeSource.wallClockMillis()
        )
    }

    override suspend fun insertAttempt(score: Int, total: Int, label: String, mode: AppMode) {
        dao.insertAttempt(
            QuizAttempt(
                date = timeSource.wallClockMillis(),
                score = score,
                totalQuestions = total,
                mode = label,
                appMode = mode.name
            )
        )
    }

    override fun observeReviewCount(mode: AppMode): Flow<Int> =
        dao.observeReviewCount(mode.isCctv).onStart { seeder.ensureSeeded() }

    override fun observeRecentAttempts(mode: AppMode): Flow<List<QuizAttempt>> =
        dao.observeRecentAttempts(mode.name)

    override fun observeAverageScore(mode: AppMode): Flow<Float?> =
        dao.observeAverageScore(mode.name)

    override fun observeMostFailedQuestions(mode: AppMode): Flow<List<QuestionEntity>> =
        dao.observeMostFailedQuestions(mode.isCctv)

    override fun observeModuleStats(): Flow<List<ModuleStat>> =
        dao.observeModuleStats().onStart { seeder.ensureSeeded() }

    override suspend fun getGlossary(): List<GlossaryEntity> {
        seeder.ensureSeeded()
        return dao.getAllGlossary()
    }

    override suspend fun resetProgress() {
        dao.clearAttempts()
        dao.resetQuestionStats()
    }
}
