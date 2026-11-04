package com.dur1al.os10test.fakes

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.dur1al.os10test.data.local.GlossaryEntity
import com.dur1al.os10test.data.local.ModuleStat
import com.dur1al.os10test.data.local.QuestionEntity
import com.dur1al.os10test.data.local.QuizAttempt
import com.dur1al.os10test.domain.model.AppMode
import com.dur1al.os10test.domain.repository.QuizRepository
import com.dur1al.os10test.util.DataStoreManager
import com.dur1al.os10test.util.TimeSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.rules.TemporaryFolder
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.io.File

fun question(id: Int, isTrue: Boolean = true, module: String = "LEGISLACION") = QuestionEntity(
    id = id,
    text = "Pregunta $id",
    isTrue = isTrue,
    explanation = "Explicación $id",
    module = module
)

/** Reemplaza Dispatchers.Main (usado por viewModelScope) por un dispatcher de prueba. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(val dispatcher: TestDispatcher = StandardTestDispatcher()) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}

/** Reloj que avanza junto con el tiempo virtual de las corrutinas de prueba. */
@OptIn(ExperimentalCoroutinesApi::class)
class FakeTimeSource(private val scheduler: TestCoroutineScheduler) : TimeSource {
    var wallClockOffset = 1_700_000_000_000L
    override fun elapsedRealtimeMillis(): Long = scheduler.currentTime
    override fun wallClockMillis(): Long = wallClockOffset + scheduler.currentTime
}

/** DataStore real en una carpeta temporal, ejecutado en el scheduler de la prueba. */
fun TestScope.testDataStoreManager(folder: TemporaryFolder): DataStoreManager {
    val scope: CoroutineScope = backgroundScope
    val dataStore = PreferenceDataStoreFactory.create(scope = scope) {
        File(folder.newFolder(), "test.preferences_pb")
    }
    return DataStoreManager(dataStore)
}

class FakeQuizRepository(questions: List<QuestionEntity>) : QuizRepository {

    data class Answer(val questionId: Int, val isCorrect: Boolean)
    data class Attempt(val score: Int, val total: Int, val label: String, val mode: AppMode)

    private val questions = MutableStateFlow(questions)
    val answers = mutableListOf<Answer>()
    val attempts = mutableListOf<Attempt>()
    var failNextLoad = false
    val examRequests = mutableListOf<Pair<Int, AppMode>>()

    private fun pool(mode: AppMode) = questions.value.filter { (it.module == "CCTV") == (mode == AppMode.CCTV) }

    private fun checkFailure() {
        if (failNextLoad) {
            failNextLoad = false
            error("fallo simulado")
        }
    }

    override suspend fun getRandomQuestions(count: Int, mode: AppMode): List<QuestionEntity> {
        checkFailure()
        return pool(mode).take(count)
    }

    override suspend fun getExamQuestions(count: Int, mode: AppMode): List<QuestionEntity> {
        checkFailure()
        examRequests += count to mode
        return pool(mode).take(count)
    }

    override suspend fun getQuestionsByModule(count: Int, moduleCode: String): List<QuestionEntity> =
        questions.value.filter { it.module == moduleCode }.take(count)

    override suspend fun getReviewQuestions(count: Int, mode: AppMode): List<QuestionEntity> =
        pool(mode).filter { it.timesFailed > it.timesCorrect }.take(count)

    override suspend fun getQuestionsByIds(ids: List<Int>): List<QuestionEntity> {
        val byId = questions.value.associateBy { it.id }
        return ids.mapNotNull { byId[it] }
    }

    override suspend fun getQuestionCount(mode: AppMode): Int = pool(mode).size

    override suspend fun recordAnswer(questionId: Int, isCorrect: Boolean) {
        answers += Answer(questionId, isCorrect)
        questions.value = questions.value.map {
            if (it.id != questionId) it
            else if (isCorrect) it.copy(timesCorrect = it.timesCorrect + 1)
            else it.copy(timesFailed = it.timesFailed + 1)
        }
    }

    /** Intentos guardados, del más reciente al más antiguo (como la consulta de Room). */
    val savedAttempts = MutableStateFlow<List<QuizAttempt>>(emptyList())
    val moduleStats = MutableStateFlow<List<ModuleStat>>(emptyList())

    override suspend fun insertAttempt(score: Int, total: Int, label: String, mode: AppMode) {
        attempts += Attempt(score, total, label, mode)
        val attempt = QuizAttempt(
            id = savedAttempts.value.size + 1, date = savedAttempts.value.size.toLong(),
            score = score, totalQuestions = total, mode = label, appMode = mode.name
        )
        savedAttempts.value = listOf(attempt) + savedAttempts.value
    }

    override fun observeReviewCount(mode: AppMode): Flow<Int> =
        questions.map { list -> list.count { (it.module == "CCTV") == (mode == AppMode.CCTV) && it.timesFailed > it.timesCorrect } }

    override fun observeRecentAttempts(mode: AppMode): Flow<List<QuizAttempt>> =
        savedAttempts.map { list -> list.filter { it.appMode == mode.name } }
    override fun observeAverageScore(mode: AppMode): Flow<Float?> = MutableStateFlow(null)
    override fun observeMostFailedQuestions(mode: AppMode): Flow<List<QuestionEntity>> = MutableStateFlow(emptyList())
    override fun observeModuleStats(): Flow<List<ModuleStat>> = moduleStats
    override suspend fun getGlossary(): List<GlossaryEntity> = emptyList()

    override suspend fun resetProgress() {
        attempts.clear()
        savedAttempts.value = emptyList()
        questions.value = questions.value.map { it.copy(timesCorrect = 0, timesFailed = 0, lastAnsweredAt = 0) }
    }
}
