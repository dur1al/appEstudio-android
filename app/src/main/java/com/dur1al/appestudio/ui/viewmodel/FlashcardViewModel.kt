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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FlashcardUiState(
    val questions: List<Question> = emptyList(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class FlashcardViewModel @Inject constructor(
    private val repository: QuizRepository,
    private val programRepository: ProgramRepository,
    private val dataStoreManager: DataStoreManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FlashcardUiState())
    val uiState = _uiState.asStateFlow()

    private var loadedCount: Int? = null

    /** Carga el mazo una sola vez (al rotar la pantalla se conserva el mismo mazo). */
    fun loadQuestions(count: Int = 50) {
        if (loadedCount == count) return
        loadedCount = count
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val questions = try {
                programRepository.observeActiveProgram().first()?.let { repository.getRandomQuestions(count, it.id) }.orEmpty()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("FlashcardViewModel", "No se pudieron cargar las tarjetas", e)
                emptyList()
            }
            _uiState.update { it.copy(questions = questions, isLoading = false) }
        }
    }

    /** Autoevaluación de la tarjeta: cuenta como acierto o fallo para el repaso de errores. */
    fun recordSelfAssessment(questionId: Int, knewIt: Boolean) {
        viewModelScope.launch {
            try {
                repository.recordAnswer(questionId, knewIt)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("FlashcardViewModel", "No se pudo guardar la autoevaluación", e)
            }
        }
    }
}
