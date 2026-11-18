/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.data.repository

import com.dur1al.appestudio.data.local.ContentSeeder
import com.dur1al.appestudio.data.local.QuestionEntity
import com.dur1al.appestudio.data.local.QuizAttempt
import com.dur1al.appestudio.data.local.QuizDao
import com.dur1al.appestudio.data.mapper.toDomain
import com.dur1al.appestudio.domain.model.Attempt
import com.dur1al.appestudio.domain.model.ExamBlueprint
import com.dur1al.appestudio.domain.model.GlossaryTerm
import com.dur1al.appestudio.domain.model.ModuleStat
import com.dur1al.appestudio.domain.model.Question
import com.dur1al.appestudio.domain.repository.QuizRepository
import com.dur1al.appestudio.util.TimeSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementación sobre Room. Cada lectura espera a que [ContentSeeder] termine, así ninguna
 * pantalla ve la base vacía en el primer arranque. Room ejecuta sus consultas suspend fuera
 * del hilo principal. Las entidades nunca salen de esta capa: se devuelven modelos de dominio.
 */
@Singleton
class QuizRepositoryImpl @Inject constructor(
    private val dao: QuizDao,
    private val seeder: ContentSeeder,
    private val timeSource: TimeSource,
) : QuizRepository {

    override suspend fun getRandomQuestions(count: Int, programId: String): List<Question> {
        seeder.ensureSeeded()
        return balanced(count) { isTrue -> dao.getRandomQuestionsByAnswer(count, programId, isTrue) }
    }

    override suspend fun getExamQuestions(count: Int, programId: String): List<Question> {
        seeder.ensureSeeded()
        val available = dao.getModuleCounts(programId).associate { it.module to it.count }
        return ExamBlueprint.allocate(available, count)
            .flatMap { (module, take) ->
                balanced(take) { isTrue -> dao.getRandomQuestionsByModuleAndAnswer(take, programId, module, isTrue) }
            }
            .shuffled()
    }

    override suspend fun getQuestionsByModule(count: Int, programId: String, moduleCode: String): List<Question> {
        seeder.ensureSeeded()
        return balanced(count) { isTrue -> dao.getRandomQuestionsByModuleAndAnswer(count, programId, moduleCode, isTrue) }
    }

    /** Mezcla verdaderas y falsas en partes iguales según [ExamBlueprint.splitByAnswer]. */
    private suspend fun balanced(count: Int, candidates: suspend (isTrue: Boolean) -> List<QuestionEntity>): List<Question> {
        val trues = candidates(true)
        val falses = candidates(false)
        val (takeTrue, takeFalse) = ExamBlueprint.splitByAnswer(count, trues.size, falses.size)
        return (trues.take(takeTrue) + falses.take(takeFalse)).shuffled().toDomain()
    }

    override suspend fun getReviewQuestions(count: Int, programId: String): List<Question> {
        seeder.ensureSeeded()
        return dao.getReviewQuestions(count, programId).toDomain()
    }

    override suspend fun getQuestionsByIds(ids: List<Int>): List<Question> {
        seeder.ensureSeeded()
        val byId = ids.chunked(ContentSeeder.SQLITE_SAFE_BATCH).flatMap { dao.getQuestionsByIds(it) }.associateBy { it.id }
        return ids.mapNotNull { byId[it]?.toDomain() }
    }

    override suspend fun getQuestionCount(programId: String): Int {
        seeder.ensureSeeded()
        return dao.getQuestionCount(programId)
    }

    override suspend fun recordAnswer(questionId: Int, isCorrect: Boolean) {
        dao.recordAnswer(
            id = questionId,
            correct = if (isCorrect) 1 else 0,
            failed = if (isCorrect) 0 else 1,
            answeredAt = timeSource.wallClockMillis(),
        )
    }

    override suspend fun insertAttempt(
        score: Int,
        total: Int,
        label: String,
        programId: String,
    ) {
        dao.insertAttempt(
            QuizAttempt(
                date = timeSource.wallClockMillis(),
                score = score,
                totalQuestions = total,
                label = label,
                program = programId,
            ),
        )
    }

    override fun observeQuestionCount(programId: String): Flow<Int> = dao.observeQuestionCount(programId).onStart { seeder.ensureSeeded() }

    override fun observeReviewCount(programId: String): Flow<Int> = dao.observeReviewCount(programId).onStart { seeder.ensureSeeded() }

    override fun observeRecentAttempts(programId: String): Flow<List<Attempt>> = dao.observeRecentAttempts(programId).map { list ->
        list.map { it.toDomain() }
    }

    override fun observeAverageScore(programId: String): Flow<Float?> = dao.observeAverageScore(programId)

    override fun observeMostFailedQuestions(programId: String): Flow<List<Question>> = dao.observeMostFailedQuestions(programId).map {
        it.toDomain()
    }

    override fun observeModuleStats(programId: String): Flow<List<ModuleStat>> = dao.observeModuleStats(programId).onStart {
        seeder.ensureSeeded()
    }

    override suspend fun getGlossary(): List<GlossaryTerm> {
        seeder.ensureSeeded()
        return dao.getAllGlossary().map { it.toDomain() }
    }

    override suspend fun resetProgress() {
        dao.clearAttempts()
        dao.resetQuestionStats()
    }
}
