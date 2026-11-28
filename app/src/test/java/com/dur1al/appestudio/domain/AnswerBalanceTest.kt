/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain

import com.dur1al.appestudio.domain.model.ExamBlueprint
import org.junit.Assert.assertEquals
import org.junit.Test

/** Reparto Verdadero/Falso: evita que responder siempre "Verdadero" apruebe el simulacro. */
class AnswerBalanceTest {

    @Test
    fun `mitad y mitad cuando hay suficientes`() {
        assertEquals(5 to 5, ExamBlueprint.splitByAnswer(10, availableTrue = 8, availableFalse = 8))
    }

    @Test
    fun `la pregunta impar va a Falso`() {
        assertEquals(5 to 6, ExamBlueprint.splitByAnswer(11, availableTrue = 8, availableFalse = 8))
    }

    @Test
    fun `completa con verdaderas si faltan falsas`() {
        assertEquals(7 to 3, ExamBlueprint.splitByAnswer(10, availableTrue = 8, availableFalse = 3))
    }

    @Test
    fun `completa con falsas si faltan verdaderas`() {
        assertEquals(2 to 8, ExamBlueprint.splitByAnswer(10, availableTrue = 2, availableFalse = 8))
    }

    @Test
    fun `nunca pide mas de lo disponible`() {
        assertEquals(2 to 3, ExamBlueprint.splitByAnswer(10, availableTrue = 2, availableFalse = 3))
    }

    @Test
    fun `cantidad cero o negativa no pide nada`() {
        assertEquals(0 to 0, ExamBlueprint.splitByAnswer(0, availableTrue = 5, availableFalse = 5))
        assertEquals(0 to 0, ExamBlueprint.splitByAnswer(-3, availableTrue = 5, availableFalse = 5))
    }
}
