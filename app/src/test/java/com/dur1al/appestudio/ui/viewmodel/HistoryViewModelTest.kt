/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import com.dur1al.appestudio.domain.model.ExamRules
import com.dur1al.appestudio.domain.model.ModuleStat
import com.dur1al.appestudio.domain.model.StudyModule
import com.dur1al.appestudio.fakes.FakeProgramRepository
import com.dur1al.appestudio.fakes.FakeQuizRepository
import com.dur1al.appestudio.fakes.MainDispatcherRule
import com.dur1al.appestudio.fakes.program
import com.dur1al.appestudio.fakes.question
import com.dur1al.appestudio.fakes.testDataStoreManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    @get:Rule val tempFolder = TemporaryFolder()

    private val repository = FakeQuizRepository((1..5).map { question(it) })
    private val programs = FakeProgramRepository(listOf(program("p1", modules = listOf("M2", "M1")), program("p2")))

    private fun TestScope.newViewModel() = HistoryViewModel(repository, programs, testDataStoreManager(tempFolder)).also { vm ->
        backgroundScope.launch { vm.uiState.collect {} }
        runCurrent()
    }

    private fun HistoryUiState.badge(type: BadgeType) = badges.single { it.type == type }.isUnlocked

    @Test
    fun `una practica corta no desbloquea insignias de nota`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        repository.insertAttempt(3, 3, "Práctica libre", "p1")
        runCurrent()
        val state = vm.uiState.value
        assertTrue(state.badge(BadgeType.FIRST_STEP))
        assertFalse(state.badge(BadgeType.PASSED))
        assertFalse(state.badge(BadgeType.PERFECTIONIST))
    }

    @Test
    fun `aprobar un intento completo desbloquea Aprobado y con 90 por ciento Perfeccionista`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        val total = ExamRules.MIN_QUESTIONS_FOR_GRADE
        repository.insertAttempt(9, total, "Práctica libre", "p1") // 60 %
        runCurrent()
        assertTrue(vm.uiState.value.badge(BadgeType.PASSED))
        assertFalse(vm.uiState.value.badge(BadgeType.PERFECTIONIST))

        repository.insertAttempt(14, total, "Práctica libre", "p1") // 93 %
        runCurrent()
        assertTrue(vm.uiState.value.badge(BadgeType.PERFECTIONIST))
    }

    @Test
    fun `los intentos de otro programa no aparecen`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        repository.insertAttempt(30, 40, "Examen", "p2")
        runCurrent()
        assertTrue(vm.uiState.value.recentAttempts.isEmpty())
        assertFalse(vm.uiState.value.badge(BadgeType.FIRST_STEP))
    }

    @Test
    fun `el progreso por area sigue las areas del programa en su orden`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        repository.moduleStats.value = listOf(
            ModuleStat("M1", total = 100, seen = 10, correct = 8, failed = 2),
            ModuleStat("M2", total = 20, seen = 0, correct = 0, failed = 0),
            ModuleStat("OTRA", total = 79, seen = 5, correct = 1, failed = 4),
        )
        runCurrent()
        val progress = vm.uiState.value.moduleProgress
        // Orden del JSON (M2 antes que M1) y títulos del contenido; "OTRA" no es de p1
        assertEquals(listOf("Área M2", "Área M1"), progress.map { it.module.title })
        assertEquals(10, progress[1].answeredCount)
        assertEquals(0.8f, progress[1].accuracy!!, 0.001f)
        assertNull(progress[0].accuracy)
    }

    @Test
    fun `aprobado usa el porcentaje del programa`() = runTest(mainRule.dispatcher) {
        programs.programs.value = listOf(program("p1", passPercent = 80))
        val vm = newViewModel()
        repository.insertAttempt(11, 15, "Práctica libre", "p1") // 73 %
        runCurrent()
        assertFalse(vm.uiState.value.badge(BadgeType.PASSED))
    }

    // --- Regla de "tu área más débil" ---

    private fun progress(module: StudyModule, answered: Int, accuracy: Float?) =
        ModuleProgress(module, totalQuestions = 50, seenQuestions = answered, answeredCount = answered, accuracy = accuracy)

    @Test
    fun `el area mas debil es la de menor acierto bajo el 60 por ciento`() {
        val state = HistoryUiState(
            moduleProgress = listOf(
                progress(StudyModule("LEGISLACION", "LEGISLACION"), answered = 20, accuracy = 0.5f),
                progress(StudyModule("ETICA", "ETICA"), answered = 10, accuracy = 0.3f),
                progress(StudyModule("PRIMEROS_AUXILIOS", "PRIMEROS_AUXILIOS"), answered = 2, accuracy = 0f),
            ),
        )
        assertEquals(StudyModule("ETICA", "ETICA"), state.weakestModule?.module)
    }

    @Test
    fun `el contador de repaso en historial refleja las preguntas falladas pendientes`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        assertEquals(0, vm.uiState.value.pendingReviewCount)

        repository.recordAnswer(1, isCorrect = false)
        repository.recordAnswer(2, isCorrect = false)
        runCurrent()
        assertEquals(2, vm.uiState.value.pendingReviewCount)

        repository.recordAnswer(1, isCorrect = true)
        runCurrent()
        assertEquals(1, vm.uiState.value.pendingReviewCount)
    }
}
