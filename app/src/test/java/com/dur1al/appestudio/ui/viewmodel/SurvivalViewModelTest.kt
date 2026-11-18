/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import com.dur1al.appestudio.fakes.FakeProgramRepository
import com.dur1al.appestudio.fakes.FakeQuizRepository
import com.dur1al.appestudio.fakes.MainDispatcherRule
import com.dur1al.appestudio.fakes.program
import com.dur1al.appestudio.fakes.question
import com.dur1al.appestudio.fakes.testDataStoreManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class SurvivalViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    @get:Rule val tempFolder = TemporaryFolder()

    private val repository = FakeQuizRepository((1..5).map { question(it, program = "p2") } + (6..10).map { question(it, program = "p1") })
    private val programs = FakeProgramRepository(listOf(program("p1"), program("p2")), activeId = "p2")

    @Test
    fun `la racha se guarda en el programa activo y no en los demas`() = runTest(mainRule.dispatcher) {
        val dataStore = testDataStoreManager(tempFolder)
        dataStore.saveBestSurvivalStreak("p1", 9)
        val vm = SurvivalViewModel(repository, programs, dataStore)
        runCurrent()
        assertFalse(vm.uiState.value.isGameOver)
        // La racha de otro programa no se muestra aquí
        assertEquals(0, vm.uiState.value.bestStreak)

        repeat(2) {
            val q = checkNotNull(vm.uiState.value.currentQuestion)
            vm.submitAnswer(q.isTrue)
            vm.nextQuestion()
            runCurrent()
        }

        assertEquals(2, dataStore.bestStreakFlow("p2").first())
        assertEquals(9, dataStore.bestStreakFlow("p1").first())
        assertEquals(2, vm.uiState.value.bestStreak)
    }
}
