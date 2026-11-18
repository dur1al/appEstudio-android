/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import com.dur1al.appestudio.domain.model.Lesson
import com.dur1al.appestudio.domain.model.LessonBook
import com.dur1al.appestudio.domain.model.ProgramLink
import com.dur1al.appestudio.fakes.FakeLessonRepository
import com.dur1al.appestudio.fakes.FakeProgramRepository
import com.dur1al.appestudio.fakes.FakeQuizRepository
import com.dur1al.appestudio.fakes.MainDispatcherRule
import com.dur1al.appestudio.fakes.program
import com.dur1al.appestudio.fakes.question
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

@OptIn(ExperimentalCoroutinesApi::class)
class StudyViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val withExtras = program("p1").copy(links = listOf(ProgramLink("Docs", "https://example.org")))
    private val programs = FakeProgramRepository(listOf(withExtras, program("p2", modules = listOf("X"))))
    private val lessons = FakeLessonRepository(
        mapOf("p1" to LessonBook(listOf(Lesson(1, "p1", "T", "C", "", "", emptyList())), emptyList())),
    )
    private val quiz = FakeQuizRepository((1..3).map { question(it, module = "M1") } + question(4, module = "M2"))

    private fun TestScope.newViewModel() = StudyViewModel(quiz, programs, lessons).also { vm ->
        backgroundScope.launch { vm.uiState.collect {} }
        runCurrent()
    }

    @Test
    fun `muestra las areas del programa con cuantas preguntas tiene cada una`() = runTest(mainRule.dispatcher) {
        val state = newViewModel().uiState.value
        assertEquals(listOf("Área M1" to 3, "Área M2" to 1), state.modules.map { it.module.title to it.questionCount })
    }

    @Test
    fun `ofrece lecciones y enlaces solo si el programa los trae`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        assertTrue(vm.uiState.value.hasLessons)
        assertTrue(vm.uiState.value.hasLinks)

        programs.activeId.value = "p2"
        runCurrent()
        assertFalse(vm.uiState.value.hasLessons)
        assertFalse(vm.uiState.value.hasLinks)
    }
}
