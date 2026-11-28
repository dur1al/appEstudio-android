/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import com.dur1al.appestudio.domain.model.Lesson
import com.dur1al.appestudio.domain.model.LessonBook
import com.dur1al.appestudio.domain.model.LessonQuizQuestion
import com.dur1al.appestudio.fakes.FakeLessonRepository
import com.dur1al.appestudio.fakes.FakeProgramRepository
import com.dur1al.appestudio.fakes.MainDispatcherRule
import com.dur1al.appestudio.fakes.program
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LessonsViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private fun lesson(id: Int, category: String, title: String) =
        Lesson(id, "p1", title, category, summary = "Resumen $id", content = "Contenido $id", keyTips = emptyList())

    private fun quiz(id: Int) = LessonQuizQuestion(id, "p1", "Pregunta $id", isTrue = id % 2 == 0, explanation = "Porque $id")

    private val book = LessonBook(
        lessons = listOf(lesson(1, "Redes", "Subredes"), lesson(2, "Seguridad", "Firewalls")),
        quiz = listOf(quiz(1), quiz(2)),
    )

    private val programs = FakeProgramRepository(listOf(program("p1"), program("p2")))

    @Test
    fun `sin lecciones queda vacio y sin pregunta`() = runTest(mainRule.dispatcher) {
        val vm = LessonsViewModel(FakeLessonRepository(), programs)
        runCurrent()
        assertTrue(vm.uiState.value.isEmpty)
        assertNull(vm.uiState.value.currentQuizQuestion)
        vm.onNextQuizQuestion() // no debe dividir por cero
        assertEquals(0, vm.uiState.value.quizIndex)
    }

    @Test
    fun `carga las lecciones del programa activo`() = runTest(mainRule.dispatcher) {
        programs.activeId.value = "p2"
        val vm = LessonsViewModel(FakeLessonRepository(mapOf("p1" to book)), programs)
        runCurrent()
        assertTrue(vm.uiState.value.isEmpty)
    }

    @Test
    fun `filtra por categoria y por texto`() = runTest(mainRule.dispatcher) {
        val vm = LessonsViewModel(FakeLessonRepository(mapOf("p1" to book)), programs)
        runCurrent()
        assertFalse(vm.uiState.value.isEmpty)
        assertEquals(listOf("Redes", "Seguridad"), vm.uiState.value.categories)
        assertEquals(2, vm.uiState.value.filteredLessons.size)

        vm.onCategorySelected("Seguridad")
        assertEquals(listOf(2), vm.uiState.value.filteredLessons.map { it.id })

        vm.onCategorySelected(null)
        vm.onSearchQueryChanged("subred")
        assertEquals(listOf(1), vm.uiState.value.filteredLessons.map { it.id })
    }

    @Test
    fun `el quiz avanza, limpia la respuesta y vuelve al inicio`() = runTest(mainRule.dispatcher) {
        val vm = LessonsViewModel(FakeLessonRepository(mapOf("p1" to book)), programs)
        runCurrent()
        vm.onQuizAnswered(true)
        assertEquals(true, vm.uiState.value.quizAnswer)

        vm.onNextQuizQuestion()
        assertEquals(2, vm.uiState.value.currentQuizQuestion?.id)
        assertNull(vm.uiState.value.quizAnswer)

        vm.onNextQuizQuestion()
        assertEquals(1, vm.uiState.value.currentQuizQuestion?.id)
    }
}
