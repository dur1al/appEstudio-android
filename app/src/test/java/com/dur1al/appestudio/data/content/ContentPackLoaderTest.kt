/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.data.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentPackLoaderTest {

    private val programs = """
        {"schemaVersion": 1, "contentVersion": 4, "programs": [
          {"id": "redes", "title": "Redes", "description": "d",
           "exam": {"questionCount": 30, "durationMinutes": 20, "passPercent": 70},
           "modules": [{"code": "TCP", "title": "Modelo TCP/IP"}],
           "links": [{"title": "RFC 791", "url": "https://www.rfc-editor.org/rfc/rfc791"}]}
        ]}
    """.trimIndent()

    private val questions = """
        {"questions": [
          {"id": 7, "program": "redes", "module": "TCP", "isTrue": true, "text": "t", "explanation": "e", "reference": "RFC 791"}
        ]}
    """.trimIndent()

    private val glossary = """[{"term": "MTU", "definition": "d", "category": "Capa 2", "program": "redes"}]"""

    private fun loader(vararg files: Pair<String, String>): ContentPackLoader {
        val map = files.toMap()
        return ContentPackLoader(ContentSource { name -> map[name] })
    }

    @Test
    fun `sin programs json no hay paquete aunque existan preguntas`() {
        assertNull(loader(ContentSource.QUESTIONS_ASSET to questions).load())
    }

    @Test
    fun `sin questions json no hay paquete`() {
        assertNull(loader(ContentSource.PROGRAMS_ASSET to programs).load())
    }

    @Test
    fun `sin glosario el paquete carga con glosario vacio`() {
        val pack = loader(ContentSource.PROGRAMS_ASSET to programs, ContentSource.QUESTIONS_ASSET to questions).load()!!
        assertTrue(pack.glossary.isEmpty())
    }

    @Test
    fun `un paquete completo llega al dominio con todos sus datos`() {
        val pack = loader(
            ContentSource.PROGRAMS_ASSET to programs,
            ContentSource.QUESTIONS_ASSET to questions,
            ContentSource.GLOSSARY_ASSET to glossary,
        ).load()!!

        assertEquals(4, pack.contentVersion)
        val program = pack.programs.single()
        assertEquals(30, program.exam.questionCount)
        assertEquals(70, program.exam.passPercent)
        assertEquals("Modelo TCP/IP", program.modules.single().title)
        assertEquals("RFC 791", program.links.single().title)
        val question = pack.questions.single()
        assertEquals("redes", question.program)
        assertEquals("RFC 791", question.reference)
        assertEquals("redes", pack.glossary.single().program)
    }

    @Test
    fun `los campos desconocidos se ignoran y los opcionales toman su valor por defecto`() {
        val minimal = """{"contentVersion": 1, "futureField": 1, "programs": [{"id": "p", "title": "P"}]}"""
        val pack = loader(
            ContentSource.PROGRAMS_ASSET to minimal,
            ContentSource.QUESTIONS_ASSET to """{"questions": []}""",
        ).load()!!
        assertEquals(40, pack.programs.single().exam.questionCount)
        assertTrue(pack.programs.single().modules.isEmpty())
    }

    private val minimalPack = arrayOf(
        ContentSource.PROGRAMS_ASSET to programs,
        ContentSource.QUESTIONS_ASSET to questions,
    )

    @Test
    fun `sin lessons json las lecciones quedan vacias`() {
        assertTrue(loader(*minimalPack).load()!!.lessons.isEmpty)
    }

    @Test
    fun `las lecciones mantienen sus categorias en orden`() {
        val lessons = """
            {"lessons": [
              {"id": 1, "program": "redes", "title": "a", "category": "Capa 3", "summary": "s", "content": "c"},
              {"id": 2, "program": "redes", "title": "b", "category": "Capa 2", "summary": "s", "content": "c", "keyTips": ["x"]}
            ], "quiz": [{"id": 1, "program": "redes", "text": "t", "isTrue": false, "explanation": "e"}]}
        """.trimIndent()
        val book = loader(*minimalPack, ContentSource.LESSONS_ASSET to lessons).load()!!.lessons
        assertEquals(listOf("Capa 3", "Capa 2"), book.categories)
        assertEquals(listOf("x"), book.lessons[1].keyTips)
        assertEquals("t", book.quiz.single().text)
    }
}
