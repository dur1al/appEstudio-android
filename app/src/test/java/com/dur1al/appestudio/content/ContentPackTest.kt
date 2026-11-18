/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.content

import com.dur1al.appestudio.data.content.ContentPackLoader
import com.dur1al.appestudio.data.content.ContentSource
import com.dur1al.appestudio.domain.content.ContentValidator
import com.dur1al.appestudio.domain.model.ContentPack
import com.dur1al.appestudio.domain.model.IssueSeverity
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/**
 * Valida el paquete de contenido con el que se compila (Gradle pasa su carpeta en
 * `content.assets.dir`): el demo de `content/sample`, el tuyo de `content/local` o el que
 * indiques con `-Pcontent.dir`. Corre las mismas reglas que la app al instalarlo, así un error
 * aparece aquí y no en el teléfono de quien estudia.
 *
 * Sin carpeta de contenido (`-Pcontent.dir=nonexistent`) las pruebas se omiten.
 */
class ContentPackTest {

    private val assetsDir = File(System.getProperty("content.assets.dir") ?: "../content/sample/assets")

    private val loader = ContentPackLoader(ContentSource { name -> File(assetsDir, name).takeIf { it.isFile }?.readText() })

    private val pack: ContentPack by lazy {
        assumeTrue("Sin contenido en ${assetsDir.path}", assetsDir.isDirectory)
        checkNotNull(loader.load()) { "programs.json o questions.json falta o no se puede leer en ${assetsDir.path}" }
    }

    @Test
    fun `el paquete se puede leer`() {
        println(
            "Paquete ${assetsDir.path}: ${pack.programs.size} programas, ${pack.questions.size} preguntas, ${pack.glossary.size} términos",
        )
    }

    @Test
    fun `el paquete no tiene errores de validacion`() {
        val issues = ContentValidator.validate(pack)
        issues.filter { it.severity == IssueSeverity.WARNING }.forEach { println("ADVERTENCIA: ${it.message}") }
        val errors = issues.filter { it.severity == IssueSeverity.ERROR }.map { it.message }
        assertTrue("Errores:\n${errors.joinToString("\n")}", errors.isEmpty())
    }

    @Test
    fun `todo programa trae al menos una pregunta`() {
        // No impide instalar (es advertencia), pero un paquete publicado no debería traer programas vacíos
        val empty = pack.programs.map { it.id } - pack.questions.map { it.program }.toSet()
        assertTrue("Programas sin preguntas: $empty", empty.isEmpty())
    }
}
