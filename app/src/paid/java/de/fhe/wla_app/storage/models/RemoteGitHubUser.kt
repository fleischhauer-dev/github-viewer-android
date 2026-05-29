package de.fhe.wla_app.storage.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RemoteGitHubUser(
    val id: Long,
    val login: String
)
