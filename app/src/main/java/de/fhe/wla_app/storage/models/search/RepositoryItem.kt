package de.fhe.wla_app.storage.models.search

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RepositoryItem(
    val id: Int,
    val name: String,
    val description: String?,
    val stargazers_count: Int,
    val forks_count: Int,
    val updated_at: String,
    val html_url: String,
    val owner: RepositoriesOwner,
)
