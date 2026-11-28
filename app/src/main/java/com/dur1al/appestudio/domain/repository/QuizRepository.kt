/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain.repository

import com.dur1al.appestudio.domain.model.Attempt
import com.dur1al.appestudio.domain.model.GlossaryTerm
import com.dur1al.appestudio.domain.model.ModuleStat
import com.dur1al.appestudio.domain.model.Question
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de acceso a preguntas, intentos y glosario. Todo se consulta por programa: dos
 * programas pueden usar el mismo código de área sin mezclar preguntas ni estadísticas.
 * Los ViewModels dependen de esta interfaz y de modelos de dominio (no de Room), lo que permite
 * probarlos con un repositorio falso.
 */
interface QuizRepository {
    suspend fun getRandomQuestions(count: Int, programId: String): List<Question>

    /** Examen balanceado: reparte [count] preguntas entre las áreas del programa según su tamaño. */
    suspend fun getExamQuestions(count: Int, programId: String): List<Question>

    suspend fun getQuestionsByModule(count: Int, programId: String, moduleCode: String): List<Question>

    suspend fun getReviewQuestions(count: Int, programId: String): List<Question>

    /** Devuelve las preguntas en el mismo orden que [ids] (para restaurar un examen). */
    suspend fun getQuestionsByIds(ids: List<Int>): List<Question>

    suspend fun getQuestionCount(programId: String): Int

    suspend fun recordAnswer(questionId: Int, isCorrect: Boolean)

    suspend fun insertAttempt(
        score: Int,
        total: Int,
        label: String,
        programId: String,
    )

    /** Preguntas instaladas del programa; permite detectar un banco vacío o parcial. */
    fun observeQuestionCount(programId: String): Flow<Int>

    fun observeReviewCount(programId: String): Flow<Int>

    fun observeRecentAttempts(programId: String): Flow<List<Attempt>>

    fun observeAverageScore(programId: String): Flow<Float?>

    fun observeMostFailedQuestions(programId: String): Flow<List<Question>>

    fun observeModuleStats(programId: String): Flow<List<ModuleStat>>

    /** Glosario completo; cada pantalla filtra por programa ([GlossaryTerm.program]). */
    suspend fun getGlossary(): List<GlossaryTerm>

    suspend fun resetProgress()
}
