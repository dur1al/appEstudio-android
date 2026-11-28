/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.data.repository

import com.dur1al.appestudio.data.content.ContentPackProvider
import com.dur1al.appestudio.di.IoDispatcher
import com.dur1al.appestudio.domain.model.LessonBook
import com.dur1al.appestudio.domain.repository.LessonRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** Entrega a cada programa solo sus lecciones, del paquete ya validado. No pasa por Room. */
@Singleton
class LessonRepositoryImpl @Inject constructor(
    private val provider: ContentPackProvider,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : LessonRepository {

    override suspend fun getLessons(programId: String): LessonBook {
        val all = withContext(ioDispatcher) { provider.validPack()?.lessons } ?: return LessonBook.EMPTY
        return LessonBook(
            lessons = all.lessons.filter { it.program == programId },
            quiz = all.quiz.filter { it.program == programId },
        )
    }
}
