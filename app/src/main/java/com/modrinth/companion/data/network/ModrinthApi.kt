package com.modrinth.companion.data.network

import com.modrinth.companion.data.model.Collection
import com.modrinth.companion.data.model.CreateCollectionRequest
import com.modrinth.companion.data.model.EditCollectionRequest
import com.modrinth.companion.data.model.ModrinthUser
import com.modrinth.companion.data.model.Project
import com.modrinth.companion.data.model.SearchResponse
import com.modrinth.companion.data.model.Version
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Thin wrapper around https://docs.modrinth.com/api
 * Public endpoints (search, project, version) work with no auth.
 * User-scoped endpoints require a Bearer personal access token (PAT),
 * created by the user at https://modrinth.com/settings/pats
 */
interface ModrinthApi {

    @GET("v2/search")
    suspend fun search(
        @Query("query") query: String? = null,
        @Query("facets") facets: String? = null,
        @Query("index") index: String = "relevance",
        @Query("offset") offset: Int = 0,
        @Query("limit") limit: Int = 20
    ): SearchResponse

    @GET("v2/project/{idOrSlug}")
    suspend fun getProject(@Path("idOrSlug") idOrSlug: String): Project

    @GET("v2/project/{idOrSlug}/version")
    suspend fun getProjectVersions(@Path("idOrSlug") idOrSlug: String): List<Version>

    @GET("v2/user")
    suspend fun getCurrentUser(@Header("Authorization") token: String): ModrinthUser

    @GET("v2/user/{userId}/collections")
    suspend fun getUserCollections(
        @Path("userId") userId: String,
        @Header("Authorization") token: String? = null
    ): List<Collection>

    @GET("v3/collection/{id}")
    suspend fun getCollection(@Path("id") id: String): Collection

    @retrofit2.http.POST("v3/collection")
    suspend fun createCollection(
        @Header("Authorization") token: String,
        @Body body: CreateCollectionRequest
    ): Collection

    @PATCH("v3/collection/{id}")
    suspend fun editCollection(
        @Path("id") id: String,
        @Header("Authorization") token: String,
        @Body body: EditCollectionRequest
    ): Response<Unit>

    @DELETE("v3/collection/{id}")
    suspend fun deleteCollection(
        @Path("id") id: String,
        @Header("Authorization") token: String
    ): Response<Unit>

    @GET("v2/tag/category")
    suspend fun getCategories(): List<CategoryTag>

    @GET("v2/tag/loader")
    suspend fun getLoaders(): List<LoaderTag>
}

@kotlinx.serialization.Serializable
data class CategoryTag(
    val icon: String = "",
    val name: String = "",
    val project_type: String = "",
    val header: String = ""
)

@kotlinx.serialization.Serializable
data class LoaderTag(
    val icon: String = "",
    val name: String = "",
    val supported_project_types: List<String> = emptyList()
)
