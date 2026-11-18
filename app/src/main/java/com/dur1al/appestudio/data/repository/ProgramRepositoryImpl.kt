/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.data.repository

import com.dur1al.appestudio.data.content.ContentPackProvider
import com.dur1al.appestudio.di.IoDispatcher
import com.dur1al.appestudio.domain.model.StudyProgram
import com.dur1al.appestudio.domain.repository.ProgramRepository
import com.dur1al.appestudio.util.DataStoreManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Los programas son contenido estático del APK, ya validado por [ContentPackProvider]. La
 * elección del usuario vive en DataStore; si apunta a un programa que el paquete ya no trae,
 * se usa el primero en vez de dejar la app sin programa.
 */
@Singleton
class ProgramRepositoryImpl @Inject constructor(
    private val provider: ContentPackProvider,
    private val dataStoreManager: DataStoreManager,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ProgramRepository {

    override fun observePrograms(): Flow<List<StudyProgram>> = flow {
        emit(withContext(ioDispatcher) { provider.validPack()?.programs.orEmpty() })
    }

    override fun observeActiveProgram(): Flow<StudyProgram?> = combine(observePrograms(), dataStoreManager.activeProgramIdFlow) {
            list,
            id,
        ->
        list.firstOrNull { it.id == id } ?: list.firstOrNull()
    }.distinctUntilChanged()

    override suspend fun setActiveProgram(id: String) {
        dataStoreManager.saveActiveProgramId(id)
    }
}
