/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain

import com.dur1al.appestudio.domain.model.ExamRules
import com.dur1al.appestudio.domain.model.ModuleScore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExamRulesTest {

    @Test
    fun `aprueba con exactamente el 60 por ciento`() {
        assertTrue(ExamRules.isPassing(36, 60))
        assertFalse(ExamRules.isPassing(35, 60))
        assertTrue(ExamRules.isPassing(24, 40))
        assertFalse(ExamRules.isPassing(23, 40))
    }

    @Test
    fun `un examen sin preguntas no se aprueba`() {
        assertFalse(ExamRules.isPassing(0, 0))
    }

    @Test
    fun `el porcentaje se trunca y tolera total cero`() {
        assertEquals(66, ExamRules.percentage(2, 3))
        assertEquals(100, ExamRules.percentage(15, 15))
        assertEquals(0, ExamRules.percentage(0, 0))
    }

    @Test
    fun `aprueba con el porcentaje que fija el programa`() {
        assertTrue(ExamRules.isPassing(8, 10, passRatio = 0.8f))
        assertFalse(ExamRules.isPassing(7, 10, passRatio = 0.8f))
        assertTrue(ModuleScore("M1", correct = 7, total = 10).isPassing(passRatio = 0.7f))
        assertFalse(ModuleScore("M1", correct = 7, total = 10).isPassing(passRatio = 0.8f))
    }

    @Test
    fun `desglose por area cuenta aciertos y total de cada modulo`() {
        val breakdown = ExamRules.breakdownByModule(
            listOf("LEG" to true, "LEG" to false, "LEG" to true, "PRI" to false, "PRI" to true),
        ).associateBy { it.module }
        assertEquals(ModuleScore("LEG", correct = 2, total = 3), breakdown["LEG"])
        assertEquals(ModuleScore("PRI", correct = 1, total = 2), breakdown["PRI"])
    }

    @Test
    fun `desglose ordena de peor a mejor y desempata por codigo`() {
        val breakdown = ExamRules.breakdownByModule(
            listOf("B" to true, "C" to false, "A" to false, "B" to true, "D" to true, "D" to false),
        )
        // A y C: 0 %; D: 50 %; B: 100 %
        assertEquals(listOf("A", "C", "D", "B"), breakdown.map { it.module })
    }

    @Test
    fun `por defecto cada area se aprueba con 60 por ciento`() {
        assertTrue(ModuleScore("X", correct = 3, total = 5).isPassing())
        assertFalse(ModuleScore("X", correct = 2, total = 5).isPassing())
        assertEquals(0f, ModuleScore("X", correct = 0, total = 0).ratio)
        assertFalse(ModuleScore("X", correct = 0, total = 0).isPassing())
    }

    @Test
    fun `desglose vacio sin respuestas`() {
        assertTrue(ExamRules.breakdownByModule(emptyList()).isEmpty())
    }
}
