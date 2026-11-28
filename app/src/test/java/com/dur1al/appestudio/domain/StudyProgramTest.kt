/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain

import com.dur1al.appestudio.domain.model.ContentStatus
import com.dur1al.appestudio.domain.model.ExamConfig
import com.dur1al.appestudio.domain.model.Lesson
import com.dur1al.appestudio.domain.model.LessonBook
import com.dur1al.appestudio.domain.model.StudyModule
import com.dur1al.appestudio.domain.model.StudyProgram
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyProgramTest {

    @Test
    fun `la configuracion de examen convierte porcentaje y minutos`() {
        val exam = ExamConfig(questionCount = 30, durationMinutes = 45, passPercent = 70)
        assertEquals(0.7f, exam.passRatio, 0.0001f)
        assertEquals(2_700_000L, exam.durationMillis)
    }

    @Test
    fun `un programa encuentra sus areas por codigo`() {
        val program = StudyProgram(id = "p", title = "P", modules = listOf(StudyModule("M1", "Uno")))
        assertEquals("Uno", program.module("M1")?.title)
        assertNull(program.module("M2"))
    }

    @Test
    fun `estado del banco segun las preguntas que pide el examen`() {
        assertEquals(ContentStatus.Missing, ContentStatus.of(available = 0, required = 60))
        assertEquals(ContentStatus.Partial(10, 60), ContentStatus.of(available = 10, required = 60))
        assertEquals(ContentStatus.Ready(60), ContentStatus.of(available = 60, required = 60))
    }

    @Test
    fun `las categorias de lecciones se listan sin repetir y en orden de aparicion`() {
        fun lesson(id: Int, category: String) = Lesson(id, "p", "T$id", category, "", "", emptyList())
        val book = LessonBook(listOf(lesson(1, "Redes"), lesson(2, "Git"), lesson(3, "Redes")), emptyList())
        assertEquals(listOf("Redes", "Git"), book.categories)
        assertTrue(LessonBook.EMPTY.isEmpty)
    }
}
