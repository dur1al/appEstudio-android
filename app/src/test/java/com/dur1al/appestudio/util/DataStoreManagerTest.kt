/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.util

import com.dur1al.appestudio.fakes.MainDispatcherRule
import com.dur1al.appestudio.fakes.testDataStoreManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class DataStoreManagerTest {

    @get:Rule val mainRule = MainDispatcherRule()

    @get:Rule val tempFolder = TemporaryFolder()

    @Test
    fun `la mejor racha se guarda por programa`() = runTest(mainRule.dispatcher) {
        val dataStore = testDataStoreManager(tempFolder)
        dataStore.saveBestSurvivalStreak("a", 7)
        dataStore.saveBestSurvivalStreak("a", 3) // menor: no reemplaza
        assertEquals(7, dataStore.bestStreakFlow("a").first())
        assertEquals(0, dataStore.bestStreakFlow("b").first())
    }

    @Test
    fun `borrar el progreso limpia las rachas de todos los programas`() = runTest(mainRule.dispatcher) {
        val dataStore = testDataStoreManager(tempFolder)
        dataStore.saveBestSurvivalStreak("a", 7)
        dataStore.saveBestSurvivalStreak("b", 4)
        dataStore.clearAllData()
        assertEquals(0, dataStore.bestStreakFlow("a").first())
        assertEquals(0, dataStore.bestStreakFlow("b").first())
    }

    @Test
    fun `la huella del contenido instalado se guarda`() = runTest(mainRule.dispatcher) {
        val dataStore = testDataStoreManager(tempFolder)
        assertEquals(null, dataStore.getContentFingerprint())
        dataStore.setInstalledContent(version = 3, fingerprint = 42)
        assertEquals(3, dataStore.getContentVersion())
        assertEquals(42, dataStore.getContentFingerprint())
    }
}
