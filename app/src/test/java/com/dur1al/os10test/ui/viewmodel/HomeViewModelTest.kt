package com.dur1al.os10test.ui.viewmodel

import com.dur1al.os10test.domain.model.AppMode
import com.dur1al.os10test.fakes.FakeQuizRepository
import com.dur1al.os10test.fakes.MainDispatcherRule
import com.dur1al.os10test.fakes.question
import com.dur1al.os10test.fakes.testDataStoreManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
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
        (1..5).map { question(it) } + (6..8).map { question(it, module = "CCTV") }
    )

    @Test
    fun `el ultimo intento es el del modo activo`() = runTest(mainRule.dispatcher) {
        val vm = HomeViewModel(repository, testDataStoreManager(tempFolder))
        backgroundScope.launch { vm.uiState.collect {} }
        runCurrent()
        assertNull(vm.uiState.value.lastAttempt)

        repository.insertAttempt(12, 15, "Práctica OS-10", AppMode.OS10)
        repository.insertAttempt(1, 1, "Práctica CCTV", AppMode.CCTV)
        runCurrent()
        assertEquals(12, vm.uiState.value.lastAttempt?.score)

        vm.selectMode(AppMode.CCTV)
        runCurrent()
        assertEquals(AppMode.CCTV, vm.uiState.value.appMode)
        assertEquals(1, vm.uiState.value.lastAttempt?.score)
    }
}
