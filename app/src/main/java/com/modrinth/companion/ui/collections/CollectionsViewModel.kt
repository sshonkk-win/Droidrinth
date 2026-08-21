package com.modrinth.companion.ui.collections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.modrinth.companion.data.model.Collection
import com.modrinth.companion.data.model.Project
import com.modrinth.companion.data.repository.ModrinthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CollectionsUiState(
    val isLoggedIn: Boolean = false,
    val collections: List<Collection> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class CollectionsViewModel(private val repository: ModrinthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CollectionsUiState())
    val uiState: StateFlow<CollectionsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val user = repository.currentUser()
            if (user == null) {
                _uiState.value = _uiState.value.copy(isLoggedIn = false, isLoading = false, collections = emptyList())
                return@launch
            }
            runCatching { repository.getMyCollections() }
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isLoggedIn = true, collections = it, isLoading = false)
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(isLoggedIn = true, isLoading = false, error = it.message)
                }
        }
    }

    fun createCollection(name: String, description: String?) {
        viewModelScope.launch {
            runCatching { repository.createCollection(name, description) }
                .onSuccess { load() }
                .onFailure { _uiState.value = _uiState.value.copy(error = it.message) }
        }
    }

    fun deleteCollection(collection: Collection) {
        viewModelScope.launch {
            runCatching { repository.deleteCollection(collection) }
                .onSuccess { load() }
                .onFailure { _uiState.value = _uiState.value.copy(error = it.message) }
        }
    }
}

data class CollectionDetailUiState(
    val collection: Collection? = null,
    val projects: List<Project> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class CollectionDetailViewModel(
    private val repository: ModrinthRepository,
    private val collectionId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(CollectionDetailUiState())
    val uiState: StateFlow<CollectionDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching {
                val collection = repository.getCollection(collectionId)
                val projects = collection.projects.mapNotNull { id ->
                    runCatching { repository.getProject(id) }.getOrNull()
                }
                collection to projects
            }.onSuccess { (collection, projects) ->
                _uiState.value = _uiState.value.copy(collection = collection, projects = projects, isLoading = false)
            }.onFailure {
                _uiState.value = _uiState.value.copy(isLoading = false, error = it.message)
            }
        }
    }

    fun removeProject(projectId: String) {
        val collection = _uiState.value.collection ?: return
        viewModelScope.launch {
            runCatching { repository.removeProjectFromCollection(collection, projectId) }
                .onSuccess { load() }
                .onFailure { _uiState.value = _uiState.value.copy(error = it.message) }
        }
    }
}
