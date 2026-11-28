/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain.repository

import com.dur1al.appestudio.domain.model.LessonBook

/** Lecciones de un programa; [LessonBook.EMPTY] si el paquete no trae. */
interface LessonRepository {
    suspend fun getLessons(programId: String): LessonBook
}
