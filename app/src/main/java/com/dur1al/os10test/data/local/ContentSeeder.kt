package com.dur1al.os10test.data.local

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import com.dur1al.os10test.util.DataStoreManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class QuestionBankDto(
    val contentVersion: Int,
    val questions: List<QuestionDto>
)

@Serializable
data class QuestionDto(
    val id: Int,
    val module: String,
    val isTrue: Boolean,
    val text: String,
    val explanation: String,
    val legalReference: String = "",
    /** Solo para el autor del contenido: marca datos que conviene verificar. La app lo ignora. */
    val needsReview: Boolean = false
) {
    fun toEntity() = QuestionEntity(
        id = id,
        text = text,
        isTrue = isTrue,
        explanation = explanation,
        legalReference = legalReference,
        module = module
    )
}

@Serializable
data class GlossaryDto(
    val term: String,
    val definition: String,
    val category: String
) {
    fun toEntity() = GlossaryEntity(term = term, definition = definition, category = category)
}

/**
 * Carga el contenido de assets (preguntas y glosario) en Room.
 *
 * Cuando sube `contentVersion` en questions.json, sincroniza por id: inserta las nuevas,
 * actualiza el texto de las existentes **sin tocar sus estadísticas** y borra las retiradas.
 * Así publicar preguntas nuevas ya no borra el historial del usuario.
 */
@Singleton
class ContentSeeder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: QuizDatabase,
    private val dataStoreManager: DataStoreManager
) {
    private val mutex = Mutex()

    @Volatile
    private var isReady = false

    suspend fun ensureSeeded() {
        if (isReady) return
        mutex.withLock {
            if (isReady) return
            withContext(Dispatchers.IO) { syncIfNeeded() }
            isReady = true
        }
    }

    private suspend fun syncIfNeeded() {
        val dao = database.quizDao()
        val bank = json.decodeFromString<QuestionBankDto>(readAsset(QUESTIONS_ASSET))
        val installedVersion = dataStoreManager.getContentVersion()
        val needsSync = installedVersion < bank.contentVersion ||
            dao.getQuestionCount() == 0 ||
            dao.getGlossaryCount() == 0
        if (!needsSync) return

        val glossary = json.decodeFromString<List<GlossaryDto>>(readAsset(GLOSSARY_ASSET))
        val questions = bank.questions.map { it.toEntity() }
        database.withTransaction {
            dao.insertQuestionsIgnoringExisting(questions)
            questions.forEach { q ->
                dao.updateQuestionContent(q.id, q.text, q.isTrue, q.explanation, q.legalReference, q.module)
            }
            dao.deleteQuestionsNotIn(questions.map { it.id })
            dao.clearGlossary()
            dao.insertGlossary(glossary.map { it.toEntity() })
        }
        dataStoreManager.setContentVersion(bank.contentVersion)
        Log.i(TAG, "Contenido sincronizado: v$installedVersion → v${bank.contentVersion} (${questions.size} preguntas)")
    }

    private fun readAsset(name: String): String =
        context.assets.open(name).bufferedReader(Charsets.UTF_8).use { it.readText() }

    companion object {
        private const val TAG = "ContentSeeder"
        const val QUESTIONS_ASSET = "questions.json"
        const val GLOSSARY_ASSET = "glossary.json"
        val json = Json { ignoreUnknownKeys = true }
    }
}
