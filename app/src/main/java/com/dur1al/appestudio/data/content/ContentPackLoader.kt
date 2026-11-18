/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.data.content

import com.dur1al.appestudio.data.mapper.toDomain
import com.dur1al.appestudio.domain.model.ContentPack
import com.dur1al.appestudio.domain.model.LessonBook
import javax.inject.Inject

/**
 * Arma el paquete de contenido a partir de los assets. `programs.json` y `questions.json` son
 * obligatorios: sin uno de los dos no hay nada que estudiar y la app muestra su estado vacío.
 * El glosario y las lecciones son opcionales. No valida: eso lo hace [ContentPackProvider].
 */
class ContentPackLoader @Inject constructor(private val source: ContentSource) {

    fun load(): ContentPack? {
        val programs = source.programs() ?: return null
        val questions = source.questions() ?: return null
        return ContentPack(
            contentVersion = programs.contentVersion,
            programs = programs.programs.map { it.toDomain() },
            questions = questions.questions.map { it.toDomain() },
            glossary = source.glossary().orEmpty().map { it.toDomain() },
            lessons = source.lessons()?.toDomain() ?: LessonBook.EMPTY,
        )
    }
}
