package com.dur1al.os10test.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.dur1al.os10test.domain.model.AppMode
import com.dur1al.os10test.domain.model.ExamRules
import com.dur1al.os10test.fakes.FakeQuizRepository
import com.dur1al.os10test.fakes.FakeTimeSource
import com.dur1al.os10test.fakes.MainDispatcherRule
import com.dur1al.os10test.fakes.question
import com.dur1al.os10test.fakes.testDataStoreManager
import com.dur1al.os10test.util.DataStoreManager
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

    private fun TestScope.newViewModel(
        handle: SavedStateHandle = SavedStateHandle(),
        dataStore: DataStoreManager = testDataStoreManager(tempFolder)
    ) = ExamViewModel(handle, repository, dataStore, FakeTimeSource(testScheduler)).also { runCurrent() }

    private val examDuration = ExamRules.examDurationMillis(AppMode.OS10)

    @Test
    fun `inicia con las preguntas y la duracion del examen oficial`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertEquals(ExamRules.examQuestionCount(AppMode.OS10), state.questions.size)
        assertEquals(examDuration, state.timeLeftMillis)
        assertEquals(listOf(ExamRules.examQuestionCount(AppMode.OS10) to AppMode.OS10), repository.examRequests)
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
        assertEquals(AppMode.OS10, repository.attempts.single().mode)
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
}
