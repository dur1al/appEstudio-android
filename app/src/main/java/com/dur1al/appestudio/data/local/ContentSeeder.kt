/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.data.local

import android.util.Log
import androidx.room.withTransaction
import com.dur1al.appestudio.data.content.ContentPackProvider
import com.dur1al.appestudio.data.mapper.toEntity
import com.dur1al.appestudio.di.IoDispatcher
import com.dur1al.appestudio.domain.content.ContentSync
import com.dur1al.appestudio.domain.model.ContentPack
import com.dur1al.appestudio.util.DataStoreManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Instala el paquete de contenido en Room.
 *
 * Reinstala cuando sube `contentVersion` o cambia el contenido ([ContentSync]). Sincroniza por
 * id: inserta las preguntas nuevas, actualiza las existentes **sin tocar sus estadísticas** y
 * borra las retiradas, así publicar preguntas nuevas no borra el progreso de nadie.
 *
 * Sin paquete, o con un paquete que [ContentPackProvider] descartó por errores, no toca la base.
 */
@Singleton
class ContentSeeder @Inject constructor(
    private val database: QuizDatabase,
    private val provider: ContentPackProvider,
    private val dataStoreManager: DataStoreManager,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    private val mutex = Mutex()

    @Volatile
    private var isReady = false

    suspend fun ensureSeeded() {
        if (isReady) return
        mutex.withLock {
            if (isReady) return
            withContext(ioDispatcher) { syncIfNeeded() }
            isReady = true
        }
    }

    private suspend fun syncIfNeeded() {
        val pack = provider.validPack() ?: return
        val installed = ContentSync.Installed(
            version = dataStoreManager.getContentVersion(),
            fingerprint = dataStoreManager.getContentFingerprint(),
            questionCount = database.quizDao().getQuestionCount(),
        )
        if (!ContentSync.needsSync(installed, pack)) return

        install(pack)
        dataStoreManager.setInstalledContent(pack.contentVersion, ContentSync.fingerprint(pack))
        Log.i(TAG, "Contenido v${installed.version} -> v${pack.contentVersion}: ${pack.questions.size} preguntas")
    }

    private suspend fun install(pack: ContentPack) {
        val dao = database.quizDao()
        val questions = pack.questions.map { it.toEntity() }
        val packIds = questions.map { it.id }.toSet()
        database.withTransaction {
            dao.insertQuestionsIgnoringExisting(questions)
            questions.forEach { q ->
                dao.updateQuestionContent(q.id, q.program, q.module, q.text, q.isTrue, q.explanation, q.reference)
            }
            // En lotes: SQLite anterior a 3.32 (Android 11 o menos) admite 999 parámetros por consulta
            val retired = dao.getAllQuestionIds().filterNot { it in packIds }
            retired.chunked(SQLITE_SAFE_BATCH).forEach { dao.deleteQuestionsByIds(it) }
            dao.clearGlossary()
            dao.insertGlossary(pack.glossary.map { it.toEntity() })
        }
    }

    companion object {
        private const val TAG = "ContentSeeder"

        /** Parámetros por consulta, bajo el límite de 999 de SQLite antiguo. */
        const val SQLITE_SAFE_BATCH = 500
    }
}
