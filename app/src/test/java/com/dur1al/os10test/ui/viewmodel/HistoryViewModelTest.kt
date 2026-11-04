package com.dur1al.os10test.ui.viewmodel

import com.dur1al.os10test.data.local.ModuleStat
import com.dur1al.os10test.domain.model.AppMode
import com.dur1al.os10test.domain.model.ExamRules
import com.dur1al.os10test.domain.model.StudyModule
import com.dur1al.os10test.fakes.FakeQuizRepository
import com.dur1al.os10test.fakes.MainDispatcherRule
import com.dur1al.os10test.fakes.question
import com.dur1al.os10test.fakes.testDataStoreManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()
    @get:Rule val tempFolder = TemporaryFolder()

    private val repository = FakeQuizRepository((1..5).map { question(it) })

    private fun TestScope.newViewModel() = HistoryViewModel(repository, testDataStoreManager(tempFolder)).also { vm ->
        backgroundScope.launch { vm.uiState.collect {} }
        runCurrent()
    }

    private fun HistoryUiState.badge(type: BadgeType) = badges.single { it.type == type }.isUnlocked

    @Test
    fun `una practica corta no desbloquea insignias de nota`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        repository.insertAttempt(3, 3, "Práctica OS-10", AppMode.OS10)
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
        repository.insertAttempt(9, total, "Práctica OS-10", AppMode.OS10) // 60 %
        runCurrent()
        assertTrue(vm.uiState.value.badge(BadgeType.PASSED))
        assertFalse(vm.uiState.value.badge(BadgeType.PERFECTIONIST))

        repository.insertAttempt(14, total, "Práctica OS-10", AppMode.OS10) // 93 %
        runCurrent()
        assertTrue(vm.uiState.value.badge(BadgeType.PERFECTIONIST))
    }

    @Test
    fun `los intentos de otro modo no aparecen`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        repository.insertAttempt(30, 40, "Examen CCTV", AppMode.CCTV)
        runCurrent()
        assertTrue(vm.uiState.value.recentAttempts.isEmpty())
        assertFalse(vm.uiState.value.badge(BadgeType.FIRST_STEP))
    }

    @Test
    fun `el progreso por area solo incluye las areas del modo`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        repository.moduleStats.value = listOf(
            ModuleStat("LEGISLACION", total = 100, seen = 10, correct = 8, failed = 2),
            ModuleStat("CCTV", total = 79, seen = 5, correct = 1, failed = 4)
        )
        runCurrent()
        val progress = vm.uiState.value.moduleProgress.single()
        assertEquals(StudyModule.LEGISLACION, progress.module)
        assertEquals(10, progress.answeredCount)
        assertEquals(0.8f, progress.accuracy!!, 0.001f)
    }

    // --- Regla de "tu área más débil" ---

    private fun progress(module: StudyModule, answered: Int, accuracy: Float?) =
        ModuleProgress(module, totalQuestions = 50, seenQuestions = answered, answeredCount = answered, accuracy = accuracy)

    @Test
    fun `el area mas debil es la de menor acierto bajo el 60 por ciento`() {
        val state = HistoryUiState(
            moduleProgress = listOf(
                progress(StudyModule.LEGISLACION, answered = 20, accuracy = 0.5f),
                progress(StudyModule.ETICA, answered = 10, accuracy = 0.3f),
                progress(StudyModule.PRIMEROS_AUXILIOS, answered = 2, accuracy = 0f)
            )
        )
        assertEquals(StudyModule.ETICA, state.weakestModule?.module)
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
