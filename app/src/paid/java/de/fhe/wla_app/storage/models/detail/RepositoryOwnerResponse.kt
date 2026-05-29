package de.fhe.wla_app.storage.models.detail

import com.squareup.moshi.Json

data class RepositoryOwnerResponse(
    val login: String,
    @Json(name = "avatar_url") val avatarUrl: String?,
    @Json(name = "html_url") val htmlUrl: String,
    val bio: String?,
    val company: String?,
    val followers: Int,
    val following: Int,
    @Json(name = "public_repos") val publicRepos: Int,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String,
    @Json(name = "hireable") val isHireable: Boolean?
)
