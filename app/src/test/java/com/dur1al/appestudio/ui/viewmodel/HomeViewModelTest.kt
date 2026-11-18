/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import com.dur1al.appestudio.domain.model.ContentStatus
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
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    @get:Rule val tempFolder = TemporaryFolder()

    private val repository = FakeQuizRepository(
        (1..5).map { question(it, program = "p1") } + (6..8).map { question(it, program = "p2") },
    )
    private val programs = FakeProgramRepository(listOf(program("p1", questionCount = 60), program("p2", questionCount = 10)))

    private fun TestScope.newViewModel(quiz: FakeQuizRepository = repository, programRepository: FakeProgramRepository = programs) =
        HomeViewModel(quiz, programRepository, testDataStoreManager(tempFolder)).also { vm ->
            backgroundScope.launch { vm.uiState.collect {} }
            runCurrent()
        }

    @Test
    fun `el ultimo intento es el del programa activo`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        assertNull(vm.uiState.value.lastAttempt)

        repository.insertAttempt(12, 15, "Práctica", "p1")
        repository.insertAttempt(1, 1, "Práctica", "p2")
        runCurrent()
        assertEquals(12, vm.uiState.value.lastAttempt?.score)

        vm.selectProgram("p2")
        runCurrent()
        assertEquals("p2", vm.uiState.value.program?.id)
        assertEquals(1, vm.uiState.value.lastAttempt?.score)
    }

    @Test
    fun `lista todos los programas para elegir`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        assertEquals(listOf("p1", "p2"), vm.uiState.value.programs.map { it.id })
    }

    @Test
    fun `el banco parcial se mide contra el examen del programa`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        assertEquals(ContentStatus.Partial(available = 5, required = 60), vm.uiState.value.contentStatus)

        vm.selectProgram("p2")
        runCurrent()
        assertEquals(ContentStatus.Partial(available = 3, required = 10), vm.uiState.value.contentStatus)
    }

    @Test
    fun `sin contenido instalado el banco queda como ausente`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel(FakeQuizRepository(emptyList()), FakeProgramRepository(emptyList()))
        assertNull(vm.uiState.value.program)
        assertEquals(ContentStatus.Missing, vm.uiState.value.contentStatus)
    }
}
