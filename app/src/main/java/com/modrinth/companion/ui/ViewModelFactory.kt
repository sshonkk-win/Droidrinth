package com.modrinth.companion.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.modrinth.companion.data.repository.ModrinthRepository
import com.modrinth.companion.ui.auth.AuthViewModel
import com.modrinth.companion.ui.collections.CollectionDetailViewModel
import com.modrinth.companion.ui.collections.CollectionsViewModel
import com.modrinth.companion.ui.detail.ProjectDetailViewModel
import com.modrinth.companion.ui.search.SearchViewModel

/**
 * Small hand-rolled factory so we don't need to pull in Hilt for a project
 * this size. Each screen asks for exactly the ViewModel it needs.
 */
class ViewModelFactory(
    private val repository: ModrinthRepository,
    private val projectId: String? = null,
    private val collectionId: String? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return when {
            modelClass.isAssignableFrom(SearchViewModel::class.java) ->
                SearchViewModel(repository) as T
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(repository) as T
            modelClass.isAssignableFrom(CollectionsViewModel::class.java) ->
                CollectionsViewModel(repository) as T
            modelClass.isAssignableFrom(ProjectDetailViewModel::class.java) ->
                ProjectDetailViewModel(repository, requireNotNull(projectId)) as T
            modelClass.isAssignableFrom(CollectionDetailViewModel::class.java) ->
                CollectionDetailViewModel(repository, requireNotNull(collectionId)) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
