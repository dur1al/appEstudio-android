/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dur1al.appestudio.domain.model.Question
import com.dur1al.appestudio.domain.repository.ProgramRepository
import com.dur1al.appestudio.domain.repository.QuizRepository
import com.dur1al.appestudio.util.DataStoreManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SurvivalUiState(
    val isLoading: Boolean = true,
    val isGameOver: Boolean = false,
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val lives: Int = MAX_LIVES,
    val remainingTime: Int = SECONDS_PER_QUESTION,
    val lastResult: AnswerResult? = null,
    val results: List<AnswerResult> = emptyList(),
) {
    val currentQuestion: Question?
        get() = questions.getOrNull(currentIndex)

    companion object {
        const val MAX_LIVES = 3
        const val SECONDS_PER_QUESTION = 30
    }
}

@HiltViewModel
class SurvivalViewModel @Inject constructor(
    private val repository: QuizRepository,
    private val programRepository: ProgramRepository,
    private val dataStoreManager: DataStoreManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SurvivalUiState())
    val uiState: StateFlow<SurvivalUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var streakJob: Job? = null

    /** Programa con el que se juega: la mejor racha se lee y se guarda en él. */
    private var programId: String? = null

    init {
        startSurvival()
    }

    fun startSurvival() {
        timerJob?.cancel()
        viewModelScope.launch {
            _uiState.update {
                SurvivalUiState(bestStreak = it.bestStreak)
            }
            val questions = try {
                val program = programRepository.observeActiveProgram().first()
                if (program != null && program.id != programId) observeBestStreak(program.id)
                program?.let { repository.getRandomQuestions(QUESTION_POOL, it.id) }.orEmpty()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "No se pudieron cargar las preguntas", e)
                emptyList()
            }
            if (questions.isEmpty()) {
                _uiState.update { it.copy(isLoading = false, isGameOver = true) }
            } else {
                _uiState.update { it.copy(questions = questions, isLoading = false) }
                startTimer()
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(remainingTime = SurvivalUiState.SECONDS_PER_QUESTION) }
        timerJob = viewModelScope.launch {
            while (_uiState.value.remainingTime > 0) {
                delay(1000)
                _uiState.update { it.copy(remainingTime = it.remainingTime - 1) }
            }
            val state = _uiState.value
            if (!state.isGameOver && state.lastResult == null) registerResult(answer = null)
        }
    }

    fun submitAnswer(answer: Boolean) {
        val state = _uiState.value
        if (state.isGameOver || state.lastResult != null) return
        timerJob?.cancel()
        registerResult(answer)
    }

    /** [answer] null = se agotó el tiempo (cuenta como error). */
    private fun registerResult(answer: Boolean?) {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        val result = AnswerResult(question, answer)

        if (answer != null) {
            viewModelScope.launch {
                runCatching { repository.recordAnswer(question.id, result.isCorrect) }
                    .onFailure { Log.e(TAG, "No se pudo guardar la respuesta", it) }
            }
        }

        if (result.isCorrect) {
            val newStreak = state.streak + 1
            if (newStreak > state.bestStreak) {
                programId?.let { id -> viewModelScope.launch { dataStoreManager.saveBestSurvivalStreak(id, newStreak) } }
            }
            _uiState.update {
                it.copy(
                    streak = newStreak,
                    bestStreak = maxOf(newStreak, it.bestStreak),
                    lastResult = result,
                    results = it.results + result,
                )
            }
        } else {
            val newLives = (state.lives - 1).coerceAtLeast(0)
            _uiState.update {
                it.copy(
                    lives = newLives,
                    isGameOver = newLives == 0,
                    streak = if (newLives == 0) it.streak else 0,
                    lastResult = result,
                    results = it.results + result,
                )
            }
        }
    }

    private fun observeBestStreak(id: String) {
        programId = id
        streakJob?.cancel()
        streakJob = viewModelScope.launch {
            dataStoreManager.bestStreakFlow(id).collect { best ->
                _uiState.update { it.copy(bestStreak = maxOf(it.bestStreak, best)) }
            }
        }
    }

    fun nextQuestion() {
        val state = _uiState.value
        if (state.isGameOver) return
        val nextIndex = state.currentIndex + 1
        if (nextIndex < state.questions.size) {
            _uiState.update { it.copy(currentIndex = nextIndex, lastResult = null) }
            startTimer()
        } else {
            _uiState.update { it.copy(isGameOver = true) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    private companion object {
        const val TAG = "SurvivalViewModel"
        const val QUESTION_POOL = 100
    }
}
