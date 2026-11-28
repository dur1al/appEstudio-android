/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.architecture

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Verifica automáticamente los invariantes de arquitectura del repositorio:
 * - `domain/` es Kotlin puro (sin dependencias de Android ni `R`).
 * - `ui/` no accede directamente a entidades o DAO de Room (`data/local/`).
 * - `domain/` y los ViewModels usan `TimeSource` en lugar de `System.currentTimeMillis` o `SystemClock`.
 */
class ArchitectureRulesTest {

    private val sourceRoot: File by lazy {
        val candidates = listOf(
            File("src/main/java/com/dur1al/appestudio"),
            File("app/src/main/java/com/dur1al/appestudio"),
        )
        val root = candidates.firstOrNull { it.isDirectory }
        assertTrue("No se encontró el directorio fuente en $candidates", root != null)
        root!!
    }

    private fun kotlinFilesIn(relativeDir: String): List<File> {
        val dir = File(sourceRoot, relativeDir)
        assertTrue("No existe el directorio esperado: ${dir.path}", dir.isDirectory)
        val files = dir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        assertTrue("No hay archivos Kotlin en ${dir.path}", files.isNotEmpty())
        return files
    }

    private fun findViolations(files: List<File>, forbiddenTokens: List<String>): List<String> = buildList {
        files.forEach { file ->
            file.readLines().forEachIndexed { index, line ->
                val trimmed = line.trim()
                if (forbiddenTokens.any { trimmed.contains(it) }) {
                    add("${file.name}:${index + 1}: $trimmed")
                }
            }
        }
    }

    @Test
    fun `domain no importa dependencias de Android ni R`() {
        val domainFiles = kotlinFilesIn("domain")
        val violations = buildList {
            domainFiles.forEach { file ->
                file.readLines().forEachIndexed { index, line ->
                    val trimmed = line.trim()
                    val isForbidden = trimmed.startsWith("import android.") ||
                        trimmed.startsWith("import androidx.") ||
                        trimmed == "import com.dur1al.appestudio.R" ||
                        trimmed.startsWith("import com.dur1al.appestudio.R.")
                    if (isForbidden) {
                        add("${file.name}:${index + 1}: $trimmed")
                    }
                }
            }
        }
        assertTrue("Se encontraron imports prohibidos en domain/:\n${violations.joinToString("\n")}", violations.isEmpty())
    }

    @Test
    fun `ui no importa entidades ni DAO de Room`() {
        val uiFiles = kotlinFilesIn("ui")
        val violations = findViolations(uiFiles, listOf("import com.dur1al.appestudio.data.local."))
        assertTrue("Se encontraron imports prohibidos de data.local en ui/:\n${violations.joinToString("\n")}", violations.isEmpty())
    }

    @Test
    fun `domain y viewmodels no usan reloj del sistema directamente`() {
        val files = kotlinFilesIn("domain") + kotlinFilesIn("ui/viewmodel")
        val violations = findViolations(files, listOf("System.currentTimeMillis(", "SystemClock."))
        assertTrue("Usa TimeSource en lugar del reloj del sistema:\n${violations.joinToString("\n")}", violations.isEmpty())
    }
}
