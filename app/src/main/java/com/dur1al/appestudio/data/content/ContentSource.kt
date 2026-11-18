/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.data.content

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.FileNotFoundException
import javax.inject.Inject
import javax.inject.Singleton

/** Acceso de solo lectura a los archivos de contenido empaquetados en la app. */
fun interface ContentAssets {
    /** Texto del asset, o `null` si no está empaquetado en esta compilación. */
    fun readOrNull(name: String): String?
}

@Singleton
class AndroidContentAssets @Inject constructor(@ApplicationContext private val context: Context) : ContentAssets {
    override fun readOrNull(name: String): String? = try {
        context.assets.open(name).bufferedReader(Charsets.UTF_8).use { it.readText() }
    } catch (_: FileNotFoundException) {
        null
    }
}

/**
 * Lee y decodifica los assets de contenido. Un archivo ausente o mal formado se trata como
 * "sin contenido": la app sigue funcionando y muestra estados vacíos en vez de cerrarse.
 */
class ContentSource @Inject constructor(private val assets: ContentAssets) {
    fun programs(): ProgramsFileDto? = decode(PROGRAMS_ASSET)

    fun questions(): QuestionsFileDto? = decode(QUESTIONS_ASSET)

    fun lessons(): LessonsFileDto? = decode(LESSONS_ASSET)

    fun glossary(): List<GlossaryDto>? = decode(GLOSSARY_ASSET)

    private inline fun <reified T> decode(name: String): T? {
        val raw = assets.readOrNull(name) ?: run {
            logInfo("Asset $name no incluido en esta compilación")
            return null
        }
        return try {
            json.decodeFromString<T>(raw)
        } catch (e: SerializationException) {
            logError("Asset $name con formato inválido", e)
            null
        } catch (e: IllegalArgumentException) {
            logError("Asset $name con formato inválido", e)
            null
        }
    }

    // android.util.Log no existe en los tests JVM: se ignora si falla
    private fun logInfo(message: String) {
        runCatching { Log.i(TAG, message) }
    }

    private fun logError(message: String, error: Throwable) {
        runCatching { Log.e(TAG, message, error) }
    }

    companion object {
        private const val TAG = "ContentSource"
        const val PROGRAMS_ASSET = "programs.json"
        const val QUESTIONS_ASSET = "questions.json"
        const val GLOSSARY_ASSET = "glossary.json"
        const val LESSONS_ASSET = "lessons.json"

        val json = Json { ignoreUnknownKeys = true }
    }
}
