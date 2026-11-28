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
import com.dur1al.appestudio.domain.model.Question
import com.dur1al.appestudio.domain.model.QuizSource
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
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Práctica con corrección inmediata. Los argumentos llegan por la ruta de navegación
 * ([com.dur1al.appestudio.ui.navigation.Screen.Quiz]) vía [SavedStateHandle], así la
 * práctica arranca una sola vez y sobrevive a rotaciones sin LaunchedEffect.
 */
@HiltViewModel
class QuizViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: QuizRepository,
    private val programRepository: ProgramRepository,
    private val dataStoreManager: DataStoreManager,
    private val timeSource: TimeSource,
) : ViewModel() {

    private val questionCount: Int = savedStateHandle.get<Int>(ARG_COUNT) ?: DEFAULT_COUNT
    private val source: QuizSource = savedStateHandle.get<String>(ARG_SOURCE)
        ?.let { runCatching { QuizSource.valueOf(it) }.getOrNull() }
        ?: QuizSource.RANDOM
    private val moduleCode: String? = savedStateHandle.get<String>(ARG_MODULE)

    private val _uiState = MutableStateFlow<QuizUiState>(QuizUiState.Loading)
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    val preferences: StateFlow<UserPreferences> = dataStoreManager.userPreferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())

    private var questionList: List<Question> = emptyList()
    private var program: StudyProgram? = null
    private var timerJob: Job? = null
    private var deadline = 0L

    init {
        startQuiz()
    }

    fun startQuiz() {
        timerJob?.cancel()
        _uiState.value = QuizUiState.Loading
        viewModelScope.launch {
            try {
                val active = programRepository.observeActiveProgram().first()
                program = active
                val questions = active?.let { loadQuestions(it.id) }.orEmpty()
                questionList = questions
                if (questions.isEmpty()) {
                    _uiState.value = QuizUiState.Empty(source)
                    return@launch
                }
                val totalTimeMillis = questions.size * ExamRules.PRACTICE_MILLIS_PER_QUESTION
                deadline = timeSource.elapsedRealtimeMillis() + totalTimeMillis
                _uiState.value = QuizUiState.Active(
                    currentQuestion = questions.first(),
                    questionIndex = 0,
                    totalQuestions = questions.size,
                    score = 0,
                    isAnswerSelected = false,
                    timeLeftMillis = totalTimeMillis,
                    results = emptyList(),
                    programTitle = active?.title.orEmpty(),
                    source = source,
                )
                startTimer()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "No se pudieron cargar las preguntas", e)
                _uiState.value = QuizUiState.Error
            }
        }
    }

    private suspend fun loadQuestions(programId: String): List<Question> = when (source) {
        QuizSource.RANDOM -> repository.getRandomQuestions(questionCount, programId)
        // El repaso se baraja para que no salgan siempre en el mismo orden de prioridad
        QuizSource.REVIEW -> repository.getReviewQuestions(questionCount, programId).shuffled()
        QuizSource.MODULE -> moduleCode?.let { repository.getQuestionsByModule(questionCount, programId, it) }.orEmpty()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(TICK_MILLIS)
                val remaining = (deadline - timeSource.elapsedRealtimeMillis()).coerceAtLeast(0)
                val state = _uiState.value as? QuizUiState.Active ?: return@launch
                _uiState.value = state.copy(timeLeftMillis = remaining)
                if (remaining == 0L) break
            }
            finishQuiz()
        }
    }

    fun submitAnswer(userAnswer: Boolean) {
        val state = _uiState.value as? QuizUiState.Active ?: return
        if (state.isAnswerSelected) return
        val result = AnswerResult(state.currentQuestion, userAnswer)

        viewModelScope.launch { safely { repository.recordAnswer(state.currentQuestion.id, result.isCorrect) } }

        _uiState.value = state.copy(
            isAnswerSelected = true,
            score = if (result.isCorrect) state.score + 1 else state.score,
            results = state.results + result,
        )
    }

    fun nextQuestion() {
        val state = _uiState.value as? QuizUiState.Active ?: return
        val nextIndex = state.questionIndex + 1
        if (nextIndex < questionList.size) {
            _uiState.value = state.copy(
                questionIndex = nextIndex,
                currentQuestion = questionList[nextIndex],
                isAnswerSelected = false,
            )
        } else {
            finishQuiz()
        }
    }

    private fun finishQuiz() {
        timerJob?.cancel()
        val state = _uiState.value as? QuizUiState.Active ?: return
        // Si se acaba el tiempo, las preguntas restantes cuentan como no respondidas
        val total = state.totalQuestions
        // El repaso de errores es entrenamiento dirigido: no se registra como nota del historial
        val active = program
        if (source != QuizSource.REVIEW && active != null) {
            val label = attemptLabel(active)
            viewModelScope.launch {
                safely { repository.insertAttempt(state.score, total, label, active.id) }
            }
        }
        val passRatio = active?.exam?.passRatio ?: ExamRules.DEFAULT_PASS_RATIO
        _uiState.value = QuizUiState.GameOver(
            score = state.score,
            totalQuestions = total,
            results = state.results,
            passed = ExamRules.isPassing(state.score, total, passRatio),
            percentage = ExamRules.percentage(state.score, total),
            source = source,
            programTitle = state.programTitle,
            passRatio = passRatio,
        )
    }

    fun markReviewPromptHandled() {
        viewModelScope.launch { dataStoreManager.setHasReviewed(true) }
    }

    // El historial ya se filtra por programa: la etiqueta dice qué se practicó dentro de él
    private fun attemptLabel(program: StudyProgram): String = when (source) {
        QuizSource.MODULE -> "Área · ${moduleCode?.let { program.module(it)?.title ?: it }.orEmpty()}"
        else -> "Práctica libre"
    }

    private suspend fun safely(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Error guardando progreso", e)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    companion object {
        private const val TAG = "QuizViewModel"

        // Nombres de las propiedades de Screen.Quiz (navegación type-safe)
        const val ARG_COUNT = "count"
        const val ARG_SOURCE = "source"
        const val ARG_MODULE = "module"
        private const val DEFAULT_COUNT = 15
        private const val TICK_MILLIS = 1_000L
    }
}
