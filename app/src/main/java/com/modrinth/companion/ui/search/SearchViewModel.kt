package com.modrinth.companion.ui.search

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.modrinth.companion.data.model.SearchHit
import com.modrinth.companion.data.repository.ModrinthRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val projectType: String = "mod",
    val results: List<SearchHit> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val totalHits: Int = 0
)

val PROJECT_TYPES = listOf(
    "mod" to "Mods",
    "modpack" to "Modpacks",
    "resourcepack" to "Resource Packs",
    "shader" to "Shaders",
    "datapack" to "Data Packs",
    "plugin" to "Plugins"
)

class SearchViewModel(private val repository: ModrinthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var debounceJob: Job? = null

    init {
        runSearch()
    }

    fun onQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
        debounceJob?.cancel()
        debounceJob = viewModelScope.launch {
            delay(350)
            runSearch()
        }
    }

    fun onProjectTypeChange(type: String) {
        _uiState.value = _uiState.value.copy(projectType = type)
        runSearch()
    }

    fun runSearch() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, error = null)
            runCatching {
                repository.search(
                    query = state.query.ifBlank { null },
                    projectType = state.projectType
                )
            }.onSuccess { response ->
                _uiState.value = _uiState.value.copy(
                    results = response.hits,
                    totalHits = response.totalHits,
                    isLoading = false
                )
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Something went wrong"
                )
            }
        }
    }
}
