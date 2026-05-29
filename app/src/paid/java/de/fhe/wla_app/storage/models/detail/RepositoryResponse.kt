package de.fhe.wla_app.storage.models.detail

import com.squareup.moshi.Json

data class RepositoryResponse(
    val name: String,
    @Json(name = "watchers_count") val watchersCount: Int,
    @Json(name = "stargazers_count") val stargazersCount: Int,
    @Json(name = "forks_count") val forksCount: Int,
    @Json(name = "open_issues_count") val openIssuesCount: Int,
    @Json(name = "language") val language: String?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String,
    @Json(name = "html_url") val repoUrl: String,
    @Json(name = "description") val description: String?,
    @Json(name = "size") val size: Int,
    @Json(name = "default_branch") val defaultBranch: String,
    @Json(name = "topics") val topics: List<String>?,
    @Json(name = "is_template") val isTemplate: Boolean,
    @Json(name = "archived") val archived: Boolean,
    @Json(name = "visibility") val visibility: String
)
