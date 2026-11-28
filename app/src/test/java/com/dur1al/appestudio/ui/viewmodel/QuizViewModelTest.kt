/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.dur1al.appestudio.domain.model.QuizSource
import com.dur1al.appestudio.fakes.FakeProgramRepository
import com.dur1al.appestudio.fakes.FakeQuizRepository
import com.dur1al.appestudio.fakes.FakeTimeSource
import com.dur1al.appestudio.fakes.MainDispatcherRule
import com.dur1al.appestudio.fakes.program
import com.dur1al.appestudio.fakes.question
import com.dur1al.appestudio.fakes.testDataStoreManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class QuizViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    @get:Rule val tempFolder = TemporaryFolder()

    private val repository = FakeQuizRepository(
        (1..10).map { question(it, isTrue = it % 2 == 0) } +
            (11..14).map { question(it, module = "M2") } +
            // Mismo código de área en otro programa: nunca debe colarse en las prácticas de p1
            (21..23).map { question(it, program = "p2", module = "M2") },
    )
    private val programs = FakeProgramRepository(listOf(program("p1"), program("p2")))

    private fun TestScope.newViewModel(count: Int = 5, source: QuizSource = QuizSource.RANDOM, module: String? = null): QuizViewModel {
        val handle = SavedStateHandle(
            buildMap {
                put(QuizViewModel.ARG_COUNT, count)
                put(QuizViewModel.ARG_SOURCE, source.name)
                module?.let { put(QuizViewModel.ARG_MODULE, it) }
            },
        )
        return QuizViewModel(handle, repository, programs, testDataStoreManager(tempFolder), FakeTimeSource(testScheduler))
            .also { runCurrent() }
    }

    private fun QuizViewModel.active() = uiState.value as QuizUiState.Active

    private fun QuizViewModel.answerCurrent(correct: Boolean) {
        val q = active().currentQuestion
        submitAnswer(if (correct) q.isTrue else !q.isTrue)
    }

    @Test
    fun `carga la cantidad de preguntas pedida`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel(count = 5)
        assertEquals(5, vm.active().totalQuestions)
        assertEquals(0, vm.active().questionIndex)
    }

    @Test
    fun `corrige al instante y registra cada respuesta`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        vm.answerCurrent(correct = true)
        runCurrent()
        assertTrue(vm.active().isAnswerSelected)
        assertEquals(1, vm.active().score)
        assertTrue(vm.active().lastResult!!.isCorrect)
        assertEquals(1, repository.answers.size)
    }

    @Test
    fun `ignora una segunda respuesta a la misma pregunta`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        vm.answerCurrent(correct = false)
        vm.answerCurrent(correct = true)
        runCurrent()
        assertEquals(0, vm.active().score)
        assertEquals(1, vm.active().results.size)
        assertEquals(1, repository.answers.size)
    }

    @Test
    fun `al terminar muestra el resultado y guarda el intento`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel(count = 5)
        repeat(5) { i ->
            vm.answerCurrent(correct = i < 3)
            vm.nextQuestion()
        }
        runCurrent()
        val over = vm.uiState.value as QuizUiState.GameOver
        assertEquals(3, over.score)
        assertEquals(5, over.totalQuestions)
        assertTrue(over.passed)
        assertEquals(60, over.percentage)
        assertEquals(1, repository.attempts.size)
    }

    private fun QuizViewModel.answerAll(total: Int) = repeat(total) {
        answerCurrent(correct = true)
        nextQuestion()
    }

    @Test
    fun `practica libre y por area guardan el intento con su etiqueta`() = runTest(mainRule.dispatcher) {
        newViewModel(count = 2).answerAll(2)
        newViewModel(source = QuizSource.MODULE, module = "M2", count = 2).answerAll(2)
        runCurrent()
        assertEquals(listOf("Práctica libre", "Área · Área M2"), repository.attempts.map { it.label })
        assertEquals(listOf("p1", "p1"), repository.attempts.map { it.programId })
    }

    @Test
    fun `el resultado lleva el titulo del programa activo`() = runTest(mainRule.dispatcher) {
        programs.activeId.value = "p2"
        val vm = newViewModel(count = 3)
        vm.answerAll(3)
        runCurrent()
        assertEquals("Programa p2", (vm.uiState.value as QuizUiState.GameOver).programTitle)
        assertEquals("p2", repository.attempts.single().programId)
    }

    @Test
    fun `repaso de errores vacio muestra estado vacio`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel(source = QuizSource.REVIEW)
        assertEquals(QuizUiState.Empty(QuizSource.REVIEW), vm.uiState.value)
    }

    @Test
    fun `repaso de errores trae las preguntas falladas`() = runTest(mainRule.dispatcher) {
        repository.recordAnswer(3, isCorrect = false)
        repository.recordAnswer(5, isCorrect = false)
        repository.answers.clear()
        val vm = newViewModel(source = QuizSource.REVIEW, count = 10)
        assertEquals(2, vm.active().totalQuestions)
        assertEquals(QuizSource.REVIEW, vm.active().source)
    }

    @Test
    fun `practica por area usa solo ese modulo`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel(source = QuizSource.MODULE, module = "M2", count = 10)
        assertEquals(4, vm.active().totalQuestions)
        // p1 tiene 4 preguntas en M2; p2 tiene otras 3 con el mismo código
        assertEquals("p1", vm.active().currentQuestion.program)
    }

    @Test
    fun `reintentar reinicia la practica`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        vm.answerCurrent(correct = true)
        vm.startQuiz()
        runCurrent()
        assertEquals(0, vm.active().score)
        assertFalse(vm.active().isAnswerSelected)
    }
}
