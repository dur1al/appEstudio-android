/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.data.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** La app debe arrancar aunque la compilación no traiga contenido o traiga un archivo dañado. */
class ContentSourceTest {

    private fun sourceWith(vararg files: Pair<String, String>): ContentSource {
        val map = files.toMap()
        return ContentSource { name -> map[name] }
    }

    @Test
    fun `sin assets devuelve null en vez de fallar`() {
        val source = sourceWith()
        assertNull(source.programs())
        assertNull(source.questions())
        assertNull(source.glossary())
        assertNull(source.lessons())
    }

    @Test
    fun `un asset mal formado se trata como ausente`() {
        val source = sourceWith(
            ContentSource.QUESTIONS_ASSET to "{ esto no es json",
            ContentSource.PROGRAMS_ASSET to """{"programs": []}""", // falta contentVersion
        )
        assertNull(source.questions())
        assertNull(source.programs())
    }

    @Test
    fun `decodifica preguntas minimas con valores por defecto`() {
        val source = sourceWith(
            ContentSource.QUESTIONS_ASSET to """
                {"futureField": true, "questions": [
                  {"id": 1, "program": "p", "module": "M", "isTrue": false, "text": "t", "explanation": "e"}
                ]}
            """.trimIndent(),
        )
        val question = source.questions()!!.questions.single()
        assertEquals("", question.reference)
        assertEquals(false, question.needsReview)
    }
}
