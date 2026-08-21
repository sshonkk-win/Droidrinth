package com.modrinth.companion.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.modrinth.companion.data.model.Collection
import com.modrinth.companion.data.model.Project
import com.modrinth.companion.data.model.Version
import com.modrinth.companion.data.repository.ModrinthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProjectDetailUiState(
    val project: Project? = null,
    val versions: List<Version> = emptyList(),
    val isLoggedIn: Boolean = false,
    val myCollections: List<Collection> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val message: String? = null
)

class ProjectDetailViewModel(
    private val repository: ModrinthRepository,
    private val projectId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProjectDetailUiState())
    val uiState: StateFlow<ProjectDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching {
                val project = repository.getProject(projectId)
                val versions = repository.getVersions(projectId)
                val user = repository.currentUser()
                val collections = if (user != null) repository.getMyCollections() else emptyList()
                Triple(project, versions, collections to (user != null))
            }.onSuccess { (project, versions, collectionsAndAuth) ->
                _uiState.value = _uiState.value.copy(
                    project = project,
                    versions = versions,
                    myCollections = collectionsAndAuth.first,
                    isLoggedIn = collectionsAndAuth.second,
                    isLoading = false
                )
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message ?: "Failed to load project")
            }
        }
    }

    fun addToCollection(collection: Collection) {
        viewModelScope.launch {
            runCatching { repository.addProjectToCollection(collection, projectId) }
                .onSuccess {
                    _uiState.value = _uiState.value.copy(message = "Added to ${collection.name}")
                    load()
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(message = "Couldn't add to collection: ${it.message}")
                }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}
