/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.dur1al.appestudio.domain.model.QuizSource
import com.dur1al.appestudio.domain.model.StudyModule
import com.dur1al.appestudio.fakes.FakeProgramRepository
import com.dur1al.appestudio.fakes.FakeQuizRepository
import com.dur1al.appestudio.fakes.FakeTimeSource
import com.dur1al.appestudio.fakes.MainDispatcherRule
import com.dur1al.appestudio.fakes.question
import com.dur1al.appestudio.fakes.testDataStoreManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Cubre los ajustes surgidos del QA en dispositivo. */
@OptIn(ExperimentalCoroutinesApi::class)
class QaFixesTest {

    @get:Rule val mainRule = MainDispatcherRule()

    @get:Rule val tempFolder = TemporaryFolder()

    private val repository = FakeQuizRepository(
        (1..6).map { question(it).copy(timesFailed = 2) } + (7..10).map { question(it) },
    )

    private val programs = FakeProgramRepository()

    private fun TestScope.quiz(source: QuizSource, count: Int = 3): QuizViewModel {
        val handle = SavedStateHandle(mapOf(QuizViewModel.ARG_COUNT to count, QuizViewModel.ARG_SOURCE to source.name))
        return QuizViewModel(handle, repository, programs, testDataStoreManager(tempFolder), FakeTimeSource(testScheduler))
            .also { runCurrent() }
    }

    private fun TestScope.playToEnd(vm: QuizViewModel) {
        while (vm.uiState.value is QuizUiState.Active) {
            val q = (vm.uiState.value as QuizUiState.Active).currentQuestion
            vm.submitAnswer(q.isTrue)
            vm.nextQuestion()
            runCurrent()
        }
    }

    @Test
    fun `el repaso de errores no se guarda como intento con nota`() = runTest(mainRule.dispatcher) {
        val vm = quiz(QuizSource.REVIEW)
        playToEnd(vm)
        assertTrue(vm.uiState.value is QuizUiState.GameOver)
        assertTrue(repository.attempts.isEmpty())
        // Pero sí registra las respuestas: así las preguntas salen del repaso al dominarlas
        assertEquals(3, repository.answers.size)
    }

    @Test
    fun `la practica normal si se guarda como intento`() = runTest(mainRule.dispatcher) {
        val vm = quiz(QuizSource.RANDOM)
        playToEnd(vm)
        assertEquals(1, repository.attempts.size)
        assertEquals("Práctica libre", repository.attempts.single().label)
    }

    @Test
    fun `autoevaluacion de flashcards alimenta el repaso`() = runTest(mainRule.dispatcher) {
        val vm = FlashcardViewModel(repository, programs, testDataStoreManager(tempFolder))
        vm.recordSelfAssessment(questionId = 8, knewIt = false)
        vm.recordSelfAssessment(questionId = 9, knewIt = true)
        runCurrent()
        assertEquals(
            listOf(FakeQuizRepository.Answer(8, false), FakeQuizRepository.Answer(9, true)),
            repository.answers,
        )
    }

    private fun progress(module: StudyModule, answered: Int, accuracy: Float?) =
        ModuleProgress(module, totalQuestions = 30, seenQuestions = answered, answeredCount = answered, accuracy = accuracy)

    @Test
    fun `area mas debil requiere evidencia en al menos dos areas`() {
        val single = HistoryUiState(moduleProgress = listOf(progress(StudyModule("UNICA", "Única"), answered = 1, accuracy = 0f)))
        assertNull(single.weakestModule)

        val fewAnswers = HistoryUiState(
            moduleProgress = listOf(
                progress(StudyModule("LEGISLACION", "LEGISLACION"), answered = 10, accuracy = 0.4f),
                progress(StudyModule("ETICA", "ETICA"), answered = 4, accuracy = 0.1f),
            ),
        )
        assertNull(fewAnswers.weakestModule)

        val enough = HistoryUiState(
            moduleProgress = listOf(
                progress(StudyModule("LEGISLACION", "LEGISLACION"), answered = 10, accuracy = 0.4f),
                progress(StudyModule("ETICA", "ETICA"), answered = 6, accuracy = 0.9f),
                progress(StudyModule("PRIMEROS_AUXILIOS", "PRIMEROS_AUXILIOS"), answered = 2, accuracy = 0f),
            ),
        )
        assertEquals(StudyModule("LEGISLACION", "LEGISLACION"), enough.weakestModule?.module)
    }

    @Test
    fun `sin area debil si todas aprueban`() {
        val state = HistoryUiState(
            moduleProgress = listOf(
                progress(StudyModule("LEGISLACION", "LEGISLACION"), answered = 10, accuracy = 0.7f),
                progress(StudyModule("ETICA", "ETICA"), answered = 10, accuracy = 0.8f),
            ),
        )
        assertNull(state.weakestModule)
    }
}
