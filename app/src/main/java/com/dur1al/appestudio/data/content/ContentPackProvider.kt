/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.data.content

import android.util.Log
import com.dur1al.appestudio.domain.content.ContentValidator
import com.dur1al.appestudio.domain.content.hasErrors
import com.dur1al.appestudio.domain.model.ContentPack
import com.dur1al.appestudio.domain.model.IssueSeverity
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Único punto por el que el resto de la app obtiene el paquete. Lo lee y valida una sola vez por
 * proceso; si tiene errores, nadie lo ve: ni el seeder lo instala ni los repositorios muestran sus
 * programas o lecciones. Así un paquete roto nunca deja la app a medias (programas nuevos sobre
 * preguntas viejas) ni la cierra por ids repetidos en una lista.
 */
@Singleton
class ContentPackProvider @Inject constructor(private val loader: ContentPackLoader) {

    private val validPack: ContentPack? by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { loadAndValidate() }

    /** El paquete de esta compilación si existe y no tiene errores; si no, `null`. */
    fun validPack(): ContentPack? = validPack

    private fun loadAndValidate(): ContentPack? {
        val pack = loader.load() ?: return null
        val issues = ContentValidator.validate(pack)
        issues.filter { it.severity == IssueSeverity.WARNING }.forEach { log(Log.WARN, it.message) }
        if (issues.hasErrors()) {
            issues.filter { it.severity == IssueSeverity.ERROR }.forEach { log(Log.ERROR, it.message) }
            log(Log.ERROR, "Paquete v${pack.contentVersion} descartado: la app se muestra sin contenido hasta corregirlo.")
            return null
        }
        return pack
    }

    // android.util.Log no existe en los tests JVM: se ignora si falla
    private fun log(priority: Int, message: String) {
        runCatching { Log.println(priority, TAG, message) }
    }

    private companion object {
        const val TAG = "ContentPack"
    }
}
