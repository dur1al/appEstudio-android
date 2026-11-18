/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import com.dur1al.appestudio.domain.model.GlossaryTerm
import com.dur1al.appestudio.fakes.FakeProgramRepository
import com.dur1al.appestudio.fakes.FakeQuizRepository
import com.dur1al.appestudio.fakes.MainDispatcherRule
import com.dur1al.appestudio.fakes.program
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GlossaryViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repository = FakeQuizRepository(emptyList()).apply {
        glossary = listOf(
            GlossaryTerm("Latencia", "Tiempo de ida", "Redes", program = "p1"),
            GlossaryTerm("Cifrado", "Ocultar datos", "Seguridad", program = "p2"),
            GlossaryTerm("Repaso espaciado", "Repasar a intervalos", "Estudio", program = null),
        )
    }

    @Test
    fun `muestra los terminos del programa activo y los comunes`() = runTest(mainRule.dispatcher) {
        val vm = GlossaryViewModel(repository, FakeProgramRepository(listOf(program("p1"), program("p2"))))
        runCurrent()
        assertEquals(listOf("Latencia", "Repaso espaciado"), vm.uiState.value.terms.map { it.term })
        assertEquals(listOf("Estudio", "Redes"), vm.uiState.value.categoryCounts.map { it.name })
    }

    @Test
    fun `la busqueda ignora tildes y mayusculas`() = runTest(mainRule.dispatcher) {
        val vm = GlossaryViewModel(repository, FakeProgramRepository(listOf(program("p1"))))
        runCurrent()
        vm.onSearchQueryChanged("LATÉNCIA")
        advanceUntilIdle()
        assertEquals(listOf("Latencia"), vm.uiState.value.filteredTerms.map { it.term })
    }
}
