package de.fhe.wla_app.storage.models.search

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RepositoriesResponse(
    val items: List<RepositoryItem>
)