package com.modrinth.companion.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SearchResponse(
    val hits: List<SearchHit> = emptyList(),
    @SerialName("total_hits") val totalHits: Int = 0,
    val offset: Int = 0,
    val limit: Int = 0
)

@Serializable
data class SearchHit(
    @SerialName("project_id") val projectId: String = "",
    val slug: String = "",
    val title: String = "",
    val description: String = "",
    val categories: List<String> = emptyList(),
    @SerialName("project_type") val projectType: String = "",
    val downloads: Int = 0,
    @SerialName("icon_url") val iconUrl: String? = null,
    val author: String? = null,
    @SerialName("display_categories") val displayCategories: List<String> = emptyList(),
    val versions: List<String> = emptyList(),
    val follows: Int = 0,
    @SerialName("date_created") val dateCreated: String = "",
    @SerialName("date_modified") val dateModified: String = "",
    @SerialName("latest_version") val latestVersion: String? = null,
    val license: String? = null,
    @SerialName("client_side") val clientSide: String = "",
    @SerialName("server_side") val serverSide: String = ""
)

@Serializable
data class Project(
    val id: String = "",
    val slug: String = "",
    val title: String = "",
    val description: String = "",
    val body: String = "",
    val categories: List<String> = emptyList(),
    @SerialName("project_type") val projectType: String = "",
    val downloads: Int = 0,
    @SerialName("icon_url") val iconUrl: String? = null,
    val followers: Int = 0,
    @SerialName("client_side") val clientSide: String = "",
    @SerialName("server_side") val serverSide: String = "",
    val versions: List<String> = emptyList(),
    val gallery: List<GalleryImage> = emptyList(),
    @SerialName("game_versions") val gameVersions: List<String> = emptyList(),
    val loaders: List<String> = emptyList(),
    val license: ProjectLicense? = null,
    @SerialName("issues_url") val issuesUrl: String? = null,
    @SerialName("source_url") val sourceUrl: String? = null,
    @SerialName("wiki_url") val wikiUrl: String? = null,
    @SerialName("discord_url") val discordUrl: String? = null
)

@Serializable
data class GalleryImage(
    val url: String = "",
    val featured: Boolean = false,
    val title: String? = null,
    val description: String? = null
)

@Serializable
data class ProjectLicense(
    val id: String = "",
    val name: String = "",
    val url: String? = null
)

@Serializable
data class Version(
    val id: String = "",
    @SerialName("project_id") val projectId: String = "",
    val name: String = "",
    @SerialName("version_number") val versionNumber: String = "",
    val changelog: String? = null,
    val dependencies: List<VersionDependency> = emptyList(),
    @SerialName("game_versions") val gameVersions: List<String> = emptyList(),
    @SerialName("version_type") val versionType: String = "",
    val loaders: List<String> = emptyList(),
    val featured: Boolean = false,
    @SerialName("date_published") val datePublished: String = "",
    val downloads: Int = 0,
    val files: List<VersionFile> = emptyList()
)

@Serializable
data class VersionDependency(
    @SerialName("project_id") val projectId: String? = null,
    @SerialName("version_id") val versionId: String? = null,
    @SerialName("dependency_type") val dependencyType: String = ""
)

@Serializable
data class VersionFile(
    val url: String = "",
    val filename: String = "",
    val primary: Boolean = false,
    val size: Long = 0
)

@Serializable
data class ModrinthUser(
    val id: String = "",
    val username: String = "",
    val name: String? = null,
    val email: String? = null,
    val bio: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("created") val created: String = ""
)

@Serializable
data class Collection(
    val id: String = "",
    @SerialName("user") val userId: String = "",
    val name: String = "",
    val description: String? = null,
    @SerialName("icon_url") val iconUrl: String? = null,
    val status: String = "",
    val projects: List<String> = emptyList(),
    val created: String = "",
    val updated: String = ""
)

@Serializable
data class CreateCollectionRequest(
    val name: String,
    val description: String? = null,
    val projects: List<String>? = null
)

@Serializable
data class EditCollectionRequest(
    val name: String? = null,
    val description: String? = null,
    val projects: List<String>? = null,
    val status: String? = null
)
