package de.fhe.wla_app.storage.models.search

import com.squareup.moshi.Json

data class RepositoriesOwner(
    @Json(name = "avatar_url") val avatarUrl: String?, // Thumbnail URL
    @Json(name = "html_url") val profileUrl: String,  // Link zum Benutzerprofil
    @Json(name = "login") val name: String
)
