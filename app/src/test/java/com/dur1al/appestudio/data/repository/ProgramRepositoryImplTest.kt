/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.data.repository

import com.dur1al.appestudio.data.content.ContentPackLoader
import com.dur1al.appestudio.data.content.ContentPackProvider
import com.dur1al.appestudio.data.content.ContentSource
import com.dur1al.appestudio.fakes.MainDispatcherRule
import com.dur1al.appestudio.fakes.testDataStoreManager
import com.dur1al.appestudio.util.DataStoreManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class ProgramRepositoryImplTest {

    @get:Rule val mainRule = MainDispatcherRule()

    @get:Rule val tempFolder = TemporaryFolder()

    private val programsJson = """
        {"contentVersion": 1, "programs": [
          {"id": "redes", "title": "Redes", "modules": [{"code": "M", "title": "M"}]},
          {"id": "sql", "title": "SQL", "modules": [{"code": "M", "title": "M"}]}
        ]}
    """.trimIndent()

    private fun TestScope.repository(
        dataStore: DataStoreManager = testDataStoreManager(tempFolder),
        withContent: Boolean = true,
        programs: String = programsJson,
    ): ProgramRepositoryImpl {
        val files = if (withContent) {
            mapOf(ContentSource.PROGRAMS_ASSET to programs, ContentSource.QUESTIONS_ASSET to """{"questions": []}""")
        } else {
            emptyMap()
        }
        val provider = ContentPackProvider(ContentPackLoader(ContentSource { files[it] }))
        return ProgramRepositoryImpl(provider, dataStore, mainRule.dispatcher)
    }

    @Test
    fun `sin eleccion guardada el activo es el primero del paquete`() = runTest(mainRule.dispatcher) {
        assertEquals("redes", repository().observeActiveProgram().first()?.id)
    }

    @Test
    fun `con eleccion guardada el activo es ese programa`() = runTest(mainRule.dispatcher) {
        val dataStore = testDataStoreManager(tempFolder)
        dataStore.saveActiveProgramId("sql")
        assertEquals("sql", repository(dataStore).observeActiveProgram().first()?.id)
    }

    @Test
    fun `si el programa guardado ya no existe vuelve al primero`() = runTest(mainRule.dispatcher) {
        val dataStore = testDataStoreManager(tempFolder)
        dataStore.saveActiveProgramId("retirado")
        assertEquals("redes", repository(dataStore).observeActiveProgram().first()?.id)
    }

    @Test
    fun `elegir un programa lo guarda y lo emite`() = runTest(mainRule.dispatcher) {
        val dataStore = testDataStoreManager(tempFolder)
        repository(dataStore).setActiveProgram("sql")
        assertEquals("sql", dataStore.activeProgramIdFlow.first())
        assertEquals("sql", repository(dataStore).observeActiveProgram().first()?.id)
    }

    @Test
    fun `sin paquete no hay programas ni activo`() = runTest(mainRule.dispatcher) {
        val repository = repository(withContent = false)
        assertEquals(emptyList<Any>(), repository.observePrograms().first())
        assertNull(repository.observeActiveProgram().first())
    }

    @Test
    fun `un paquete con errores no expone programas`() = runTest(mainRule.dispatcher) {
        // Dos programas con el mismo id: mostrarlos cerraría la lista del selector por clave duplicada
        val duplicated = """{"contentVersion": 1, "programs": [{"id": "redes", "title": "A"}, {"id": "redes", "title": "B"}]}"""
        val repository = repository(programs = duplicated)
        assertEquals(emptyList<Any>(), repository.observePrograms().first())
        assertNull(repository.observeActiveProgram().first())
    }
}
