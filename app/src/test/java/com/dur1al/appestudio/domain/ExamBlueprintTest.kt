/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain

import com.dur1al.appestudio.domain.model.ExamBlueprint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExamBlueprintTest {

    @Test
    fun `reparte en proporcion al tamano de cada area`() {
        val result = ExamBlueprint.allocate(mapOf("A" to 100, "B" to 50, "C" to 50), total = 40)
        assertEquals(mapOf("A" to 20, "B" to 10, "C" to 10), result)
    }

    @Test
    fun `la suma siempre coincide con el total pedido`() {
        val available = mapOf("LEG" to 135, "PRO" to 44, "EME" to 41, "PRI" to 39, "ETI" to 39, "PRE" to 22, "COM" to 18)
        listOf(1, 7, 25, 60, 100, 337).forEach { total ->
            val result = ExamBlueprint.allocate(available, total)
            assertEquals("total=$total", total, result.values.sum())
            result.forEach { (area, n) -> assertTrue(n <= available.getValue(area)) }
        }
    }

    @Test
    fun `ninguna area queda fuera en un examen de 60`() {
        val available = mapOf("LEG" to 135, "PRO" to 44, "EME" to 41, "PRI" to 39, "ETI" to 39, "PRE" to 22, "COM" to 18)
        val result = ExamBlueprint.allocate(available, 60)
        assertEquals(available.keys, result.keys)
    }

    @Test
    fun `si se piden mas preguntas que las disponibles devuelve todas`() {
        val available = mapOf("A" to 3, "B" to 2)
        assertEquals(available, ExamBlueprint.allocate(available, 10))
    }

    @Test
    fun `ignora areas vacias y entradas invalidas`() {
        assertEquals(mapOf("A" to 5), ExamBlueprint.allocate(mapOf("A" to 10, "B" to 0), 5))
        assertTrue(ExamBlueprint.allocate(emptyMap(), 10).isEmpty())
        assertTrue(ExamBlueprint.allocate(mapOf("A" to 10), 0).isEmpty())
    }

    @Test
    fun `el reparto es determinista`() {
        val available = mapOf("A" to 7, "B" to 7, "C" to 7)
        assertEquals(ExamBlueprint.allocate(available, 10), ExamBlueprint.allocate(available, 10))
    }
}
