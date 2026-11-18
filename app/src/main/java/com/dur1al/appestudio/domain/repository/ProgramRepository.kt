/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain.repository

import com.dur1al.appestudio.domain.model.StudyProgram
import kotlinx.coroutines.flow.Flow

/** Programas instalados y cuál está estudiando el usuario. */
interface ProgramRepository {
    fun observePrograms(): Flow<List<StudyProgram>>

    /**
     * Programa elegido por el usuario o, si nunca eligió o el elegido ya no existe, el primero
     * del paquete. `null` solo cuando no hay contenido instalado.
     */
    fun observeActiveProgram(): Flow<StudyProgram?>

    suspend fun setActiveProgram(id: String)
}
