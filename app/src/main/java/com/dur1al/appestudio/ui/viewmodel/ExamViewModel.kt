/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dur1al.appestudio.domain.model.ExamRules
import com.dur1al.appestudio.domain.model.ModuleScore
import com.dur1al.appestudio.domain.model.Question
import com.dur1al.appestudio.domain.model.StudyProgram
import com.dur1al.appestudio.domain.repository.ProgramRepository
import com.dur1al.appestudio.domain.repository.QuizRepository
import com.dur1al.appestudio.util.DataStoreManager
import com.dur1al.appestudio.util.TimeSource
import com.dur1al.appestudio.util.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExamResult(
    val score: Int,
    val total: Int,
    val passed: Boolean,
    val percentage: Int,
    val results: List<AnswerResult>,
    /** Proporción que el programa exige para aprobar; también se aplica a cada área. */
    val passRatio: Float = ExamRules.DEFAULT_PASS_RATIO,
) {
    val unansweredCount: Int get() = results.count { !it.isAnswered }

    /** Aciertos por área, de peor a mejor (las no respondidas cuentan como error). */
    val byModule: List<ModuleScore> by lazy {
        ExamRules.breakdownByModule(results.map { it.question.module to it.isCorrect })
    }
}

data class ExamUiState(
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val userAnswers: Map<Int, Boolean> = emptyMap(),
    val flaggedQuestionIds: Set<Int> = emptySet(),
    val timeLeftMillis: Long = 0L,
    val program: StudyProgram? = null,
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false,
    val result: ExamResult? = null,
) {
    val isFinished: Boolean get() = result != null
    val currentQuestion: Question? get() = questions.getOrNull(currentIndex)
}

/**
 * Examen cronometrado. El progreso (preguntas, respuestas, marcadas, posición y hora límite)
 * se guarda en [SavedStateHandle]: si Android cierra la app en segundo plano, el examen
 * se restaura donde quedó y el tiempo sigue corriendo como en un examen real.
 */
@HiltViewModel
class ExamViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: QuizRepository,
    private val programRepository: ProgramRepository,
    private val dataStoreManager: DataStoreManager,
    private val timeSource: TimeSource,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExamUiState())
    val uiState: StateFlow<ExamUiState> = _uiState.asStateFlow()

    val preferences: StateFlow<UserPreferences> = dataStoreManager.userPreferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())

    private var timerJob: Job? = null

    init {
        val savedIds = savedStateHandle.get<IntArray>(KEY_QUESTION_IDS)
        if (savedIds != null && savedIds.isNotEmpty()) restoreExam(savedIds) else startExam()
    }

    fun startExam() {
        timerJob?.cancel()
        // Un intento nuevo no hereda la marca de entregado del anterior (importa al restaurar)
        savedStateHandle[KEY_FINISHED] = false
        _uiState.value = ExamUiState(isLoading = true)
        viewModelScope.launch {
            try {
                val program = programRepository.observeActiveProgram().first()
                if (program == null) {
                    _uiState.value = ExamUiState(isLoading = false)
                    return@launch
                }
                val duration = program.exam.durationMillis
                val questions = repository.getExamQuestions(program.exam.questionCount, program.id)
                val deadline = timeSource.elapsedRealtimeMillis() + duration
                savedStateHandle[KEY_QUESTION_IDS] = questions.map { it.id }.toIntArray()
                savedStateHandle[KEY_DEADLINE] = deadline
                savedStateHandle[KEY_PROGRAM] = program.id
                _uiState.value = ExamUiState(
                    questions = questions,
                    timeLeftMillis = duration,
                    program = program,
                    isLoading = false,
                )
                persistProgress()
                if (questions.isNotEmpty()) startTimer(deadline, duration)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "No se pudo iniciar el examen", e)
                _uiState.value = ExamUiState(isLoading = false, loadFailed = true)
            }
        }
    }

    private fun restoreExam(ids: IntArray) {
        viewModelScope.launch {
            try {
                val program = restoreProgram() ?: return@launch startExam()
                val duration = program.exam.durationMillis
                val deadline = savedStateHandle.get<Long>(KEY_DEADLINE) ?: (timeSource.elapsedRealtimeMillis() + duration)
                val questions = repository.getQuestionsByIds(ids.toList())
                val answerIds = savedStateHandle.get<IntArray>(KEY_ANSWER_IDS) ?: IntArray(0)
                val answerValues = savedStateHandle.get<BooleanArray>(KEY_ANSWER_VALUES) ?: BooleanArray(0)
                val answers = answerIds.indices.associate { answerIds[it] to answerValues[it] }
                _uiState.value = ExamUiState(
                    questions = questions,
                    currentIndex = (savedStateHandle.get<Int>(KEY_INDEX) ?: 0).coerceIn(0, (questions.size - 1).coerceAtLeast(0)),
                    userAnswers = answers,
                    flaggedQuestionIds = savedStateHandle.get<IntArray>(KEY_FLAGS)?.toSet().orEmpty(),
                    timeLeftMillis = remainingMillis(deadline, duration),
                    program = program,
                    isLoading = false,
                )
                if (savedStateHandle.get<Boolean>(KEY_FINISHED) == true) {
                    // Ya entregado antes de la recreación: solo reconstruir el resultado
                    _uiState.update { it.copy(result = buildResult(it)) }
                } else {
                    startTimer(deadline, duration)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "No se pudo restaurar el examen", e)
                startExam()
            }
        }
    }

    /** El programa con el que se empezó, aunque el usuario haya cambiado de programa después. */
    private suspend fun restoreProgram(): StudyProgram? {
        val id = savedStateHandle.get<String>(KEY_PROGRAM)
        return programRepository.observePrograms().first().firstOrNull { it.id == id }
    }

    private fun remainingMillis(deadline: Long, duration: Long): Long =
        (deadline - timeSource.elapsedRealtimeMillis()).coerceIn(0, duration)

    private fun startTimer(deadline: Long, duration: Long) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val remaining = remainingMillis(deadline, duration)
                _uiState.update { it.copy(timeLeftMillis = remaining) }
                if (remaining == 0L) break
                // Despertar justo en el cambio de segundo para que el reloj no salte
                val untilNextSecond = remaining % TICK_MILLIS
                delay(if (untilNextSecond == 0L) TICK_MILLIS else untilNextSecond)
            }
            finishExam()
        }
    }

    fun answerQuestion(questionId: Int, answer: Boolean) {
        if (_uiState.value.isFinished) return
        _uiState.update { it.copy(userAnswers = it.userAnswers + (questionId to answer)) }
        persistProgress()
    }

    fun toggleFlagQuestion(questionId: Int) {
        _uiState.update {
            val flags = it.flaggedQuestionIds
            it.copy(flaggedQuestionIds = if (questionId in flags) flags - questionId else flags + questionId)
        }
        persistProgress()
    }

    fun jumpToQuestion(index: Int) {
        _uiState.update {
            it.copy(currentIndex = index.coerceIn(0, (it.questions.size - 1).coerceAtLeast(0)))
        }
        persistProgress()
    }

    fun nextQuestion() = jumpToQuestion(_uiState.value.currentIndex + 1)

    fun prevQuestion() = jumpToQuestion(_uiState.value.currentIndex - 1)

    fun finishExam() {
        timerJob?.cancel()
        val state = _uiState.value
        if (state.isFinished || state.questions.isEmpty()) return
        val result = buildResult(state)
        _uiState.update { it.copy(result = result) }
        savedStateHandle[KEY_FINISHED] = true

        val programId = state.program?.id ?: return
        viewModelScope.launch {
            try {
                repository.insertAttempt(result.score, result.total, ATTEMPT_LABEL, programId)
                // Solo las respondidas alimentan el repaso de errores
                result.results.filter { it.isAnswered }.forEach {
                    repository.recordAnswer(it.question.id, it.isCorrect)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "No se pudo guardar el resultado", e)
            }
        }
    }

    fun markReviewPromptHandled() {
        viewModelScope.launch { dataStoreManager.setHasReviewed(true) }
    }

    private fun buildResult(state: ExamUiState): ExamResult {
        val results = state.questions.map { AnswerResult(it, state.userAnswers[it.id]) }
        val score = results.count { it.isCorrect }
        val total = results.size
        val passRatio = state.program?.exam?.passRatio ?: ExamRules.DEFAULT_PASS_RATIO
        return ExamResult(
            score = score,
            total = total,
            passed = ExamRules.isPassing(score, total, passRatio),
            percentage = ExamRules.percentage(score, total),
            results = results,
            passRatio = passRatio,
        )
    }

    private fun persistProgress() {
        val state = _uiState.value
        val answers = state.userAnswers.entries.toList()
        savedStateHandle[KEY_ANSWER_IDS] = answers.map { it.key }.toIntArray()
        savedStateHandle[KEY_ANSWER_VALUES] = answers.map { it.value }.toBooleanArray()
        savedStateHandle[KEY_FLAGS] = state.flaggedQuestionIds.toIntArray()
        savedStateHandle[KEY_INDEX] = state.currentIndex
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    companion object {
        private const val TAG = "ExamViewModel"
        private const val TICK_MILLIS = 1_000L
        private const val KEY_QUESTION_IDS = "exam_question_ids"
        private const val KEY_ANSWER_IDS = "exam_answer_ids"
        private const val KEY_ANSWER_VALUES = "exam_answer_values"
        private const val KEY_FLAGS = "exam_flags"
        private const val KEY_INDEX = "exam_index"
        private const val KEY_DEADLINE = "exam_deadline"
        private const val KEY_PROGRAM = "exam_program"
        const val ATTEMPT_LABEL = "Examen"
        private const val KEY_FINISHED = "exam_finished"
    }
}
