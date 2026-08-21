package com.modrinth.companion.data.repository

import com.modrinth.companion.data.auth.TokenManager
import com.modrinth.companion.data.model.Collection
import com.modrinth.companion.data.model.CreateCollectionRequest
import com.modrinth.companion.data.model.EditCollectionRequest
import com.modrinth.companion.data.model.ModrinthUser
import com.modrinth.companion.data.model.Project
import com.modrinth.companion.data.model.SearchResponse
import com.modrinth.companion.data.model.Version
import com.modrinth.companion.data.network.ModrinthApi

class ModrinthRepository(
    private val api: ModrinthApi,
    private val tokenManager: TokenManager
) {
    val tokenFlow = tokenManager.tokenFlow

    suspend fun login(pat: String): ModrinthUser {
        // Validate the token by fetching the associated user, then persist it.
        val user = api.getCurrentUser(pat)
        tokenManager.saveToken(pat)
        return user
    }

    suspend fun logout() = tokenManager.clearToken()

    suspend fun currentUser(): ModrinthUser? {
        val token = tokenManager.currentToken() ?: return null
        return runCatching { api.getCurrentUser(token) }.getOrNull()
    }

    suspend fun search(
        query: String?,
        projectType: String?,
        categories: List<String> = emptyList(),
        offset: Int = 0,
        limit: Int = 20
    ): SearchResponse {
        val facetGroups = mutableListOf<List<String>>()
        if (!projectType.isNullOrBlank()) {
            facetGroups += listOf("project_type:$projectType")
        }
        categories.forEach { facetGroups += listOf("categories:$it") }
        val facets = if (facetGroups.isEmpty()) null else
            facetGroups.joinToString(",", prefix = "[", postfix = "]") { group ->
                group.joinToString(",", prefix = "[", postfix = "]") { "\"$it\"" }
            }
        return api.search(query = query, facets = facets, offset = offset, limit = limit)
    }

    suspend fun getProject(idOrSlug: String): Project = api.getProject(idOrSlug)

    suspend fun getVersions(idOrSlug: String): List<Version> = api.getProjectVersions(idOrSlug)

    suspend fun getMyCollections(): List<Collection> {
        val token = tokenManager.currentToken() ?: return emptyList()
        val user = api.getCurrentUser(token)
        return api.getUserCollections(user.id, "Bearer $token")
    }

    suspend fun getCollection(id: String): Collection = api.getCollection(id)

    suspend fun createCollection(name: String, description: String?): Collection {
        val token = requireToken()
        return api.createCollection("Bearer $token", CreateCollectionRequest(name, description))
    }

    suspend fun addProjectToCollection(collection: Collection, projectId: String) {
        val token = requireToken()
        val updated = (collection.projects + projectId).distinct()
        api.editCollection(collection.id, "Bearer $token", EditCollectionRequest(projects = updated))
    }

    suspend fun removeProjectFromCollection(collection: Collection, projectId: String) {
        val token = requireToken()
        val updated = collection.projects - projectId
        api.editCollection(collection.id, "Bearer $token", EditCollectionRequest(projects = updated))
    }

    suspend fun renameCollection(collection: Collection, name: String, description: String?) {
        val token = requireToken()
        api.editCollection(collection.id, "Bearer $token", EditCollectionRequest(name = name, description = description))
    }

    suspend fun deleteCollection(collection: Collection) {
        val token = requireToken()
        api.deleteCollection(collection.id, "Bearer $token")
    }

    private suspend fun requireToken(): String =
        tokenManager.currentToken() ?: error("Not logged in")
}
