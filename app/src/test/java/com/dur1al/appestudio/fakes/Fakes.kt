/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.fakes

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.dur1al.appestudio.domain.model.Attempt
import com.dur1al.appestudio.domain.model.ExamConfig
import com.dur1al.appestudio.domain.model.GlossaryTerm
import com.dur1al.appestudio.domain.model.LessonBook
import com.dur1al.appestudio.domain.model.ModuleStat
import com.dur1al.appestudio.domain.model.Question
import com.dur1al.appestudio.domain.model.StudyModule
import com.dur1al.appestudio.domain.model.StudyProgram
import com.dur1al.appestudio.domain.repository.LessonRepository
import com.dur1al.appestudio.domain.repository.ProgramRepository
import com.dur1al.appestudio.domain.repository.QuizRepository
import com.dur1al.appestudio.util.DataStoreManager
import com.dur1al.appestudio.util.TimeSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TemporaryFolder
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.io.File

fun question(
    id: Int,
    isTrue: Boolean = true,
    program: String = "p1",
    module: String = "M1",
) = Question(
    id = id,
    text = "Pregunta $id",
    isTrue = isTrue,
    explanation = "Explicación $id",
    program = program,
    module = module,
)

fun program(
    id: String = "p1",
    questionCount: Int = 60,
    minutes: Int = 60,
    passPercent: Int = 60,
    modules: List<String> = listOf("M1", "M2"),
) = StudyProgram(
    id = id,
    title = "Programa $id",
    exam = ExamConfig(questionCount, minutes, passPercent),
    modules = modules.map { StudyModule(it, "Área $it") },
)

/** Programas en memoria; el activo se elige igual que en [ProgramRepositoryImpl]: guardado o el primero. */
class FakeProgramRepository(
    programs: List<StudyProgram> = listOf(program()),
    activeId: String? = null,
) : ProgramRepository {
    val programs = MutableStateFlow(programs)
    val activeId = MutableStateFlow(activeId)

    override fun observePrograms(): Flow<List<StudyProgram>> = programs

    override fun observeActiveProgram(): Flow<StudyProgram?> = combine(programs, activeId) { list, id ->
        list.firstOrNull { it.id == id } ?: list.firstOrNull()
    }

    override suspend fun setActiveProgram(id: String) {
        activeId.value = id
    }
}

class FakeLessonRepository(var books: Map<String, LessonBook> = emptyMap()) : LessonRepository {
    override suspend fun getLessons(programId: String): LessonBook = books[programId] ?: LessonBook.EMPTY
}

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

class FakeQuizRepository(questions: List<Question>) : QuizRepository {

    data class Answer(
        val questionId: Int,
        val isCorrect: Boolean,
    )

    /** Llamada registrada a [insertAttempt]. */
    data class RecordedAttempt(
        val score: Int,
        val total: Int,
        val label: String,
        val programId: String,
    )

    private val questions = MutableStateFlow(questions)
    val answers = mutableListOf<Answer>()
    val attempts = mutableListOf<RecordedAttempt>()
    var failNextLoad = false
    val examRequests = mutableListOf<Pair<Int, String>>()

    private fun List<Question>.of(programId: String) = filter { it.program == programId }

    private fun pool(programId: String) = questions.value.of(programId)

    private fun checkFailure() {
        if (failNextLoad) {
            failNextLoad = false
            error("fallo simulado")
        }
    }

    override suspend fun getRandomQuestions(count: Int, programId: String): List<Question> {
        checkFailure()
        return pool(programId).take(count)
    }

    override suspend fun getExamQuestions(count: Int, programId: String): List<Question> {
        checkFailure()
        examRequests += count to programId
        return pool(programId).take(count)
    }

    override suspend fun getQuestionsByModule(count: Int, programId: String, moduleCode: String): List<Question> =
        pool(programId).filter { it.module == moduleCode }.take(count)

    override suspend fun getReviewQuestions(count: Int, programId: String): List<Question> = pool(programId).filter {
        it.needsReview
    }.take(count)

    override suspend fun getQuestionsByIds(ids: List<Int>): List<Question> {
        val byId = questions.value.associateBy { it.id }
        return ids.mapNotNull { byId[it] }
    }

    override suspend fun getQuestionCount(programId: String): Int = pool(programId).size

    override suspend fun recordAnswer(questionId: Int, isCorrect: Boolean) {
        answers += Answer(questionId, isCorrect)
        questions.value = questions.value.map {
            when {
                it.id != questionId -> it
                isCorrect -> it.copy(timesCorrect = it.timesCorrect + 1)
                else -> it.copy(timesFailed = it.timesFailed + 1)
            }
        }
    }

    /** Intentos guardados, del más reciente al más antiguo (como la consulta de Room). */
    val savedAttempts = MutableStateFlow<List<Attempt>>(emptyList())

    /** Si se fija, reemplaza las estadísticas calculadas a partir de las preguntas. */
    val moduleStats = MutableStateFlow<List<ModuleStat>?>(null)

    override suspend fun insertAttempt(
        score: Int,
        total: Int,
        label: String,
        programId: String,
    ) {
        attempts += RecordedAttempt(score, total, label, programId)
        val attempt = Attempt(
            id = savedAttempts.value.size + 1,
            date = savedAttempts.value.size.toLong(),
            score = score,
            totalQuestions = total,
            label = label,
            programId = programId,
        )
        savedAttempts.value = listOf(attempt) + savedAttempts.value
    }

    override fun observeQuestionCount(programId: String): Flow<Int> = questions.map { it.of(programId).size }

    override fun observeReviewCount(programId: String): Flow<Int> = questions.map { list -> list.of(programId).count { it.needsReview } }

    override fun observeRecentAttempts(programId: String): Flow<List<Attempt>> = savedAttempts.map { list ->
        list.filter { it.programId == programId }
    }

    override fun observeAverageScore(programId: String): Flow<Float?> = MutableStateFlow(null)

    override fun observeMostFailedQuestions(programId: String): Flow<List<Question>> = MutableStateFlow(emptyList())

    override fun observeModuleStats(programId: String): Flow<List<ModuleStat>> = combine(questions, moduleStats) { list, override ->
        override ?: list.of(programId).groupBy { it.module }.map { (module, qs) ->
            ModuleStat(
                module = module,
                total = qs.size,
                seen = qs.count { it.timesCorrect + it.timesFailed > 0 },
                correct = qs.sumOf { it.timesCorrect },
                failed = qs.sumOf { it.timesFailed },
            )
        }
    }

    var glossary: List<GlossaryTerm> = emptyList()

    override suspend fun getGlossary(): List<GlossaryTerm> = glossary

    override suspend fun resetProgress() {
        attempts.clear()
        savedAttempts.value = emptyList()
        questions.value = questions.value.map { it.copy(timesCorrect = 0, timesFailed = 0) }
    }
}
