/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain

import com.dur1al.appestudio.domain.content.ContentSync
import com.dur1al.appestudio.domain.model.ContentPack
import com.dur1al.appestudio.domain.model.Question
import com.dur1al.appestudio.domain.model.StudyModule
import com.dur1al.appestudio.domain.model.StudyProgram
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentSyncTest {

    private val program = StudyProgram("p", "P", modules = listOf(StudyModule("M", "M")))

    private fun pack(version: Int = 1, text: String = "Enunciado", programs: List<StudyProgram> = listOf(program)) = ContentPack(
        contentVersion = version,
        programs = programs,
        questions = listOf(Question(1, text, true, "Motivo", program = "p", module = "M")),
        glossary = emptyList(),
    )

    private fun installed(pack: ContentPack, count: Int = 1) =
        ContentSync.Installed(version = pack.contentVersion, fingerprint = ContentSync.fingerprint(pack), questionCount = count)

    @Test
    fun `la huella es estable para el mismo contenido`() {
        assertEquals(ContentSync.fingerprint(pack()), ContentSync.fingerprint(pack()))
    }

    @Test
    fun `el mismo paquete ya instalado no se resincroniza`() {
        assertFalse(ContentSync.needsSync(installed(pack()), pack()))
    }

    @Test
    fun `contenido distinto con la misma version se resincroniza`() {
        // Caso típico: se copió content/sample a content/local, se editó y no se subió contentVersion
        assertNotEquals(ContentSync.fingerprint(pack()), ContentSync.fingerprint(pack(text = "Otro")))
        assertTrue(ContentSync.needsSync(installed(pack()), pack(text = "Otro")))
        val renamed = listOf(program.copy(id = "q"))
        assertTrue(ContentSync.needsSync(installed(pack()), pack(programs = renamed)))
    }

    @Test
    fun `una version mayor se resincroniza`() {
        assertTrue(ContentSync.needsSync(installed(pack()), pack(version = 2)))
    }

    @Test
    fun `una base vaciada se vuelve a llenar`() {
        assertTrue(ContentSync.needsSync(installed(pack(), count = 0), pack()))
    }

    @Test
    fun `nada instalado todavia se sincroniza`() {
        assertTrue(ContentSync.needsSync(ContentSync.Installed(version = 0, fingerprint = null, questionCount = 0), pack()))
    }

    @Test
    fun `un paquete sin preguntas ya instalado no se reinstala en cada arranque`() {
        val empty = pack().copy(questions = emptyList())
        assertFalse(ContentSync.needsSync(installed(empty, count = 0), empty))
    }
}
