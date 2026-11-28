/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import com.dur1al.appestudio.fakes.FakeProgramRepository
import com.dur1al.appestudio.fakes.FakeQuizRepository
import com.dur1al.appestudio.fakes.MainDispatcherRule
import com.dur1al.appestudio.fakes.question
import com.dur1al.appestudio.fakes.testDataStoreManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class FlashcardViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    @get:Rule val tempFolder = TemporaryFolder()

    private val repository = FakeQuizRepository((1..60).map { question(it) })

    @Test
    fun `carga el mazo una sola vez`() = runTest(mainRule.dispatcher) {
        val vm = FlashcardViewModel(repository, FakeProgramRepository(), testDataStoreManager(tempFolder))
        vm.loadQuestions(50)
        runCurrent()
        val first = vm.uiState.value.questions
        assertEquals(50, first.size)
        assertFalse(vm.uiState.value.isLoading)

        vm.loadQuestions(50)
        runCurrent()
        assertEquals(first, vm.uiState.value.questions)
    }
}
