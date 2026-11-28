/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain.content

import com.dur1al.appestudio.domain.model.ContentPack

/**
 * Decide si el paquete del APK debe reinstalarse en la base.
 *
 * `contentVersion` sola no basta: quien copia el demo a `content/local`, lo edita y compila sin
 * subir la versión quedaría con los programas nuevos sobre las preguntas viejas. Por eso también
 * se compara una huella del contenido.
 */
object ContentSync {

    /** Lo que quedó registrado la última vez que se instaló un paquete. */
    data class Installed(
        val version: Int,
        /** null si nunca se instaló nada (o se instaló con una versión anterior de la app). */
        val fingerprint: Int?,
        val questionCount: Int,
    )

    /**
     * Huella del contenido. Los modelos son data classes de String, Int, Boolean y listas, cuyo
     * hashCode es estable entre ejecuciones; no se usa para seguridad, solo para detectar cambios.
     */
    fun fingerprint(pack: ContentPack): Int = pack.hashCode()

    fun needsSync(installed: Installed, pack: ContentPack): Boolean = when {
        pack.contentVersion > installed.version -> true
        installed.fingerprint != fingerprint(pack) -> true
        // La base se vació (por ejemplo, al borrar datos de la app) aunque las preferencias sobrevivieran
        installed.questionCount == 0 && pack.questions.isNotEmpty() -> true
        else -> false
    }
}
