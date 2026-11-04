package com.dur1al.os10test.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dur1al.os10test.data.local.GlossaryEntity
import com.dur1al.os10test.domain.model.AppMode
import com.dur1al.os10test.domain.repository.QuizRepository
import com.dur1al.os10test.util.DataStoreManager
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
    val count: Int
)

data class GlossaryUiState(
    val terms: List<GlossaryEntity> = emptyList(),
    val filteredTerms: List<GlossaryEntity> = emptyList(),
    val categoryCounts: List<CategoryCount> = emptyList(),
    /** null = todas las categorías. */
    val selectedCategory: String? = null,
    val searchQuery: String = "",
    val activeAppMode: AppMode = AppMode.OS10,
    val isLoading: Boolean = true
)

@HiltViewModel
@OptIn(FlowPreview::class)
class GlossaryViewModel @Inject constructor(
    private val repository: QuizRepository,
    private val dataStoreManager: DataStoreManager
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
            val mode = dataStoreManager.appModeFlow.first()
            val allTerms = try {
                repository.getGlossary()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("GlossaryViewModel", "No se pudo cargar el glosario", e)
                emptyList()
            }
            // En modo CCTV solo se muestran los términos de videovigilancia
            val modeTerms = if (mode == AppMode.CCTV) {
                allTerms.filter { it.category == CCTV_CATEGORY }
            } else {
                allTerms
            }
            val counts = modeTerms.groupingBy { it.category }.eachCount()
                .map { (name, count) -> CategoryCount(name, count) }
                .sortedBy { it.name }

            _uiState.update {
                it.copy(
                    terms = modeTerms,
                    categoryCounts = counts,
                    activeAppMode = mode,
                    isLoading = false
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
                (query.isEmpty() ||
                    term.term.normalizedForSearch().contains(query) ||
                    term.definition.normalizedForSearch().contains(query))
        }
        _uiState.update { it.copy(filteredTerms = filtered) }
    }

    companion object {
        const val CCTV_CATEGORY = "VIDEOVIGILANCIA"

        /** Búsqueda sin distinguir mayúsculas ni tildes: "camara" encuentra "Cámara". */
        internal fun String.normalizedForSearch(): String =
            Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD)
                .replace(Regex("\\p{M}+"), "")
    }
}
