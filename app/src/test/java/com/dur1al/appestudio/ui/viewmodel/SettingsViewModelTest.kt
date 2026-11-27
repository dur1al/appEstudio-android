/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import com.dur1al.appestudio.domain.model.ThemeMode
import com.dur1al.appestudio.fakes.FakeProgramRepository
import com.dur1al.appestudio.fakes.FakeQuizRepository
import com.dur1al.appestudio.fakes.MainDispatcherRule
import com.dur1al.appestudio.fakes.program
import com.dur1al.appestudio.fakes.question
import com.dur1al.appestudio.fakes.testDataStoreManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    @get:Rule val tempFolder = TemporaryFolder()

    private val repository = FakeQuizRepository(
        (1..4).map { question(it, program = "p1") } + (5..6).map { question(it, program = "p2") },
    )
    private val programs = FakeProgramRepository(listOf(program("p1"), program("p2")))

    private fun TestScope.newViewModel(): SettingsViewModel {
        val dataStore = testDataStoreManager(tempFolder)
        return SettingsViewModel(repository, programs, dataStore).also { vm ->
            backgroundScope.launch { vm.uiState.collect {} }
            runCurrent()
        }
    }

    @Test
    fun `carga los conteos por programa en el estado`() = runTest(mainRule.dispatcher) {
        val vm = newViewModel()
        assertEquals(
            listOf(ProgramCount("Programa p1", 4), ProgramCount("Programa p2", 2)),
            vm.uiState.value.counts,
        )
        assertEquals(ThemeMode.SYSTEM, vm.uiState.value.preferences.themeMode)
    }

    @Test
    fun `cambia preferencias y borra el progreso emitiendo RESET_OK`() = runTest(mainRule.dispatcher) {
        val dataStore = testDataStoreManager(tempFolder)
        dataStore.saveBestSurvivalStreak("p1", 5)
        repository.insertAttempt(3, 4, "Práctica", "p1")
        val vm = SettingsViewModel(repository, programs, dataStore)
        backgroundScope.launch { vm.uiState.collect {} }
        runCurrent()

        vm.setThemeMode(ThemeMode.LIGHT)
        vm.setHapticsEnabled(false)
        runCurrent()
        assertEquals(ThemeMode.LIGHT, vm.uiState.value.preferences.themeMode)
        assertEquals(false, vm.uiState.value.preferences.hapticsEnabled)

        vm.resetProgress()
        runCurrent()
        assertEquals(SettingsEvent.RESET_OK, vm.events.first())
        assertEquals(0, dataStore.bestStreakFlow("p1").first())
        assertTrue(repository.attempts.isEmpty())
    }
}
