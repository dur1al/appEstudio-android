/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.dur1al.appestudio.fakes.FakeProgramRepository
import com.dur1al.appestudio.fakes.FakeQuizRepository
import com.dur1al.appestudio.fakes.FakeTimeSource
import com.dur1al.appestudio.fakes.MainDispatcherRule
import com.dur1al.appestudio.fakes.program
import com.dur1al.appestudio.fakes.question
import com.dur1al.appestudio.fakes.testDataStoreManager
import com.dur1al.appestudio.util.DataStoreManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class ExamViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    @get:Rule val tempFolder = TemporaryFolder()

    // Todas verdaderas salvo las múltiplos de 4: así se puede acertar o fallar a voluntad
    private val bank = (1..80).map { question(it, isTrue = it % 4 != 0) }
    private val repository = FakeQuizRepository(bank)

    // Examen de 60 preguntas en 60 minutos, aprueba con 60 %
    private val programs = FakeProgramRepository(listOf(program("p1"), program("p2", questionCount = 10, minutes = 5, passPercent = 70)))

    private fun TestScope.newViewModel(
        handle: SavedStateHandle = SavedStateHandle(),
        dataStore: DataStoreManager = testDataStoreManager(tempFolder),
    ) = ExamViewModel(handle, repository, programs, dataStore, FakeTimeSource(testScheduler)).also {
        runCurrent()
    }

    private val examDuration = 60 * 60_000L

    @Test
    fun `inicia con las preguntas y la duracion del examen oficial`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertEquals(60, state.questions.size)
        assertEquals(examDuration, state.timeLeftMillis)
        assertEquals(listOf(60 to "p1"), repository.examRequests)
    }

    @Test
    fun `al entregar calcula la nota y guarda solo las respondidas`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        val questions = vm.uiState.value.questions
        // 40 correctas de 60 → 66 %, aprobado
        questions.take(40).forEach { vm.answerQuestion(it.id, it.isTrue) }
        vm.finishExam()
        runCurrent()

        val result = checkNotNull(vm.uiState.value.result)
        assertEquals(40, result.score)
        assertEquals(60, result.total)
        assertTrue(result.passed)
        assertEquals(20, result.unansweredCount)
        assertEquals(1, repository.attempts.size)
        assertEquals("p1", repository.attempts.single().programId)
        assertEquals(40, repository.answers.size)
    }

    @Test
    fun `el desglose por area cuenta las no respondidas como error`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        val questions = vm.uiState.value.questions
        questions.take(30).forEach { vm.answerQuestion(it.id, it.isTrue) }
        vm.finishExam()
        runCurrent()

        val byModule = vm.uiState.value.result!!.byModule
        assertEquals(questions.size, byModule.sumOf { it.total })
        assertEquals(30, byModule.sumOf { it.correct })
    }

    @Test
    fun `una respuesta incorrecta se cuenta como error`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        val q = vm.uiState.value.questions.first()
        vm.answerQuestion(q.id, !q.isTrue)
        vm.finishExam()
        runCurrent()
        assertEquals(0, vm.uiState.value.result!!.score)
        assertEquals(listOf(FakeQuizRepository.Answer(q.id, false)), repository.answers)
    }

    @Test
    fun `cambiar una respuesta reemplaza la anterior`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        val q = vm.uiState.value.questions.first()
        vm.answerQuestion(q.id, !q.isTrue)
        vm.answerQuestion(q.id, q.isTrue)
        assertEquals(1, vm.uiState.value.userAnswers.size)
        vm.finishExam()
        runCurrent()
        assertEquals(1, vm.uiState.value.result!!.score)
    }

    @Test
    fun `se entrega solo al agotarse el tiempo`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        advanceTimeBy(examDuration - 1_000)
        runCurrent()
        assertNull(vm.uiState.value.result)
        assertEquals(1_000L, vm.uiState.value.timeLeftMillis)

        advanceTimeBy(1_001)
        runCurrent()
        assertNotNull(vm.uiState.value.result)
        assertEquals(0L, vm.uiState.value.timeLeftMillis)
        assertEquals(1, repository.attempts.size)
    }

    @Test
    fun `entregar dos veces no duplica el intento`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        vm.finishExam()
        vm.finishExam()
        runCurrent()
        assertEquals(1, repository.attempts.size)
    }

    @Test
    fun `no se puede responder despues de entregar`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        vm.finishExam()
        val q = vm.uiState.value.questions.first()
        vm.answerQuestion(q.id, q.isTrue)
        assertTrue(vm.uiState.value.userAnswers.isEmpty())
    }

    @Test
    fun `marcar y desmarcar una pregunta como dudosa`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        val id = vm.uiState.value.questions[3].id
        vm.toggleFlagQuestion(id)
        assertEquals(setOf(id), vm.uiState.value.flaggedQuestionIds)
        vm.toggleFlagQuestion(id)
        assertTrue(vm.uiState.value.flaggedQuestionIds.isEmpty())
    }

    @Test
    fun `la navegacion no se sale de los limites`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        vm.prevQuestion()
        assertEquals(0, vm.uiState.value.currentIndex)
        vm.jumpToQuestion(500)
        assertEquals(59, vm.uiState.value.currentIndex)
    }

    @Test
    fun `se restaura tras la muerte del proceso con el tiempo transcurrido`() = runTest(mainRule.dispatcher) {
        val handle = SavedStateHandle()
        val dataStore = testDataStoreManager(tempFolder)
        val first = newViewModel(handle, dataStore)
        val questions = first.uiState.value.questions
        first.answerQuestion(questions[0].id, questions[0].isTrue)
        first.answerQuestion(questions[1].id, !questions[1].isTrue)
        first.toggleFlagQuestion(questions[2].id)
        first.jumpToQuestion(7)

        // La app pasa 10 minutos en segundo plano y Android mata el proceso
        advanceTimeBy(10 * 60_000L)
        val restored = newViewModel(handle, dataStore)
        val state = restored.uiState.value

        assertEquals(questions.map { it.id }, state.questions.map { it.id })
        assertEquals(mapOf(questions[0].id to questions[0].isTrue, questions[1].id to !questions[1].isTrue), state.userAnswers)
        assertEquals(setOf(questions[2].id), state.flaggedQuestionIds)
        assertEquals(7, state.currentIndex)
        assertEquals(examDuration - 10 * 60_000L, state.timeLeftMillis)
        // No se pidió un examen nuevo al restaurar
        assertEquals(1, repository.examRequests.size)
    }

    @Test
    fun `si falla la carga muestra error y permite reintentar`() = runTest(mainRule.dispatcher) {
        repository.failNextLoad = true
        val vm = newViewModel()
        assertTrue(vm.uiState.value.loadFailed)

        vm.startExam()
        runCurrent()
        assertFalse(vm.uiState.value.loadFailed)
        assertEquals(60, vm.uiState.value.questions.size)
    }

    @Test
    fun `usa la cantidad y la duracion del examen del programa activo`() = runTest(mainRule.dispatcher) {
        programs.activeId.value = "p2"
        val bankP2 = FakeQuizRepository((1..30).map { question(it, program = "p2") })
        val vm = ExamViewModel(SavedStateHandle(), bankP2, programs, testDataStoreManager(tempFolder), FakeTimeSource(testScheduler))
        runCurrent()

        assertEquals(listOf(10 to "p2"), bankP2.examRequests)
        assertEquals(10, vm.uiState.value.questions.size)
        assertEquals(300_000L, vm.uiState.value.timeLeftMillis)
    }

    @Test
    fun `aprueba segun el porcentaje del programa`() = runTest(mainRule.dispatcher) {
        programs.activeId.value = "p2"
        val bankP2 = FakeQuizRepository((1..10).map { question(it, program = "p2") })
        val vm = ExamViewModel(SavedStateHandle(), bankP2, programs, testDataStoreManager(tempFolder), FakeTimeSource(testScheduler))
        runCurrent()
        // 6 de 10 aprobaría con 60 %, pero este programa pide 70 %
        vm.uiState.value.questions.take(6).forEach { vm.answerQuestion(it.id, it.isTrue) }
        vm.finishExam()
        runCurrent()

        assertFalse(checkNotNull(vm.uiState.value.result).passed)
    }

    @Test
    fun `el intento guardado se etiqueta como examen del programa activo`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        vm.finishExam()
        runCurrent()

        assertEquals("Examen", repository.attempts.single().label)
        assertEquals("p1", repository.attempts.single().programId)
    }

    @Test
    fun `sin contenido instalado no hay examen ni error`() = runTest(mainRule.dispatcher) {
        val vm = ExamViewModel(
            SavedStateHandle(),
            FakeQuizRepository(emptyList()),
            FakeProgramRepository(emptyList()),
            testDataStoreManager(tempFolder),
            FakeTimeSource(testScheduler),
        )
        runCurrent()

        assertFalse(vm.uiState.value.isLoading)
        assertFalse(vm.uiState.value.loadFailed)
        assertTrue(vm.uiState.value.questions.isEmpty())
    }

    @Test
    fun `un nuevo intento tras entregar se restaura en curso y no como entregado`() = runTest(mainRule.dispatcher) {
        val handle = SavedStateHandle()
        val dataStore = testDataStoreManager(tempFolder)
        val first = newViewModel(handle, dataStore)
        first.finishExam()
        runCurrent()
        first.startExam()
        runCurrent()
        val second = first.uiState.value.questions
        first.answerQuestion(second[0].id, second[0].isTrue)

        // Android mata el proceso durante el segundo intento
        val restored = newViewModel(handle, dataStore)
        assertNull(restored.uiState.value.result)
        assertEquals(1, restored.uiState.value.userAnswers.size)
    }
}
