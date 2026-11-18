/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dur1al.appestudio.domain.model.GlossaryTerm
import com.dur1al.appestudio.domain.repository.ProgramRepository
import com.dur1al.appestudio.domain.repository.QuizRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Normalizer
import javax.inject.Inject

data class CategoryCount(
    val name: String,
    val count: Int,
)

data class GlossaryUiState(
    val terms: List<GlossaryTerm> = emptyList(),
    val filteredTerms: List<GlossaryTerm> = emptyList(),
    val categoryCounts: List<CategoryCount> = emptyList(),
    /** null = todas las categorías. */
    val selectedCategory: String? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = true,
)

@HiltViewModel
@OptIn(FlowPreview::class)
class GlossaryViewModel @Inject constructor(
    private val repository: QuizRepository,
    private val programRepository: ProgramRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(GlossaryUiState())
    val uiState = _uiState.asStateFlow()

    private val searchQueryFlow = MutableStateFlow("")

    init {
        loadTerms()
        setupSearchDebounce()
    }

    private fun loadTerms() {
        viewModelScope.launch {
            val programId = programRepository.observeActiveProgram().first()?.id
            val allTerms = try {
                repository.getGlossary()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("GlossaryViewModel", "No se pudo cargar el glosario", e)
                emptyList()
            }
            // Términos del programa activo más los comunes a todos (sin programa)
            val programTerms = allTerms.filter { it.program == null || it.program == programId }
            val counts = programTerms.groupingBy { it.category }.eachCount()
                .map { (name, count) -> CategoryCount(name, count) }
                .sortedBy { it.name }

            _uiState.update {
                it.copy(
                    terms = programTerms,
                    categoryCounts = counts,
                    isLoading = false,
                )
            }
            filterTerms()
        }
    }

    private fun setupSearchDebounce() {
        viewModelScope.launch {
            searchQueryFlow
                .debounce(300)
                .collect { filterTerms() }
        }
    }

    fun onSearchQueryChanged(query: String) {
        // El campo de texto refleja lo escrito al instante; el filtrado espera al debounce
        _uiState.update { it.copy(searchQuery = query) }
        searchQueryFlow.value = query
    }

    fun onCategorySelected(category: String?) {
        _uiState.update { it.copy(selectedCategory = category) }
        filterTerms()
    }

    private fun filterTerms() {
        val state = _uiState.value
        val query = searchQueryFlow.value.normalizedForSearch()
        val filtered = state.terms.filter { term ->
            (state.selectedCategory == null || term.category == state.selectedCategory) &&
                (
                    query.isEmpty() ||
                        term.term.normalizedForSearch().contains(query) ||
                        term.definition.normalizedForSearch().contains(query)
                    )
        }
        _uiState.update { it.copy(filteredTerms = filtered) }
    }

    companion object {
        /** Búsqueda sin distinguir mayúsculas ni tildes: "camara" encuentra "Cámara". */
        internal fun String.normalizedForSearch(): String = Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
    }
}
