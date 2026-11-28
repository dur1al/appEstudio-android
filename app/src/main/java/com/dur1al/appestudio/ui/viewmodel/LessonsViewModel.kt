/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dur1al.appestudio.domain.model.Lesson
import com.dur1al.appestudio.domain.model.LessonBook
import com.dur1al.appestudio.domain.model.LessonQuizQuestion
import com.dur1al.appestudio.domain.repository.LessonRepository
import com.dur1al.appestudio.domain.repository.ProgramRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LessonsUiState(
    val isLoading: Boolean = true,
    val programTitle: String = "",
    val book: LessonBook = LessonBook.EMPTY,
    /** null = todas las categorías. */
    val selectedCategory: String? = null,
    val searchQuery: String = "",
    val quizIndex: Int = 0,
    /** Respuesta del usuario a la pregunta actual; null si aún no responde. */
    val quizAnswer: Boolean? = null,
) {
    val isEmpty: Boolean get() = !isLoading && book.isEmpty

    val categories: List<String> get() = book.categories

    val filteredLessons: List<Lesson>
        get() = book.lessons.filter { lesson ->
            (selectedCategory == null || lesson.category == selectedCategory) && lesson.matches(searchQuery)
        }

    val currentQuizQuestion: LessonQuizQuestion? get() = book.quiz.getOrNull(quizIndex)
}

@HiltViewModel
class LessonsViewModel @Inject constructor(
    private val repository: LessonRepository,
    private val programRepository: ProgramRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LessonsUiState())
    val uiState: StateFlow<LessonsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val program = programRepository.observeActiveProgram().first()
            val book = program?.let { repository.getLessons(it.id) } ?: LessonBook.EMPTY
            _uiState.update { it.copy(isLoading = false, programTitle = program?.title.orEmpty(), book = book) }
        }
    }

    fun onCategorySelected(category: String?) = _uiState.update { it.copy(selectedCategory = category) }

    fun onSearchQueryChanged(query: String) = _uiState.update { it.copy(searchQuery = query) }

    fun onQuizAnswered(answer: Boolean) = _uiState.update { it.copy(quizAnswer = answer) }

    /** Avanza a la siguiente pregunta; vuelve a la primera al terminar. */
    fun onNextQuizQuestion() = _uiState.update { state ->
        val size = state.book.quiz.size
        if (size == 0) state else state.copy(quizIndex = (state.quizIndex + 1) % size, quizAnswer = null)
    }
}
