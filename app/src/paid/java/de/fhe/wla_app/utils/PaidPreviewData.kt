package de.fhe.wla_app.utils

import de.fhe.wla_app.storage.models.detail.RepositoryOwnerResponse
import de.fhe.wla_app.storage.models.detail.RepositoryResponse

object PaidPreviewData {
    val topics = listOf(
        "Kotlin",
        "Android",
        "Jetpack Compose",
        "Coroutines",
        "Retrofit",
        "Dagger Hilt",
        "Room Database",
        "MVVM Architecture",
        "Dependency Injection",
        "UI Testing",
        "Kotlin Flows",
        "Material Design",
        "Firebase"
    )
    val repositoryResponse = RepositoryResponse(
        name = "Example Repository",
        watchersCount = 150,
        stargazersCount = 99,
        forksCount = 25,
        openIssuesCount = 3,
        language = "Kotlin",
        createdAt = "2023-01-01T12:00:00Z",
        updatedAt = "2023-10-01T12:00:00Z",
        repoUrl = "https://github.com/example/repository",
        description = "This is an example repository for demonstrating preview data.",
        size = 1024,
        defaultBranch = "main",
        topics = topics,
        isTemplate = true,
        archived = true,
        visibility = "public"
    )
    fun getRepositoryOwnerResponse(isHireable: Boolean = true): RepositoryOwnerResponse {
        return RepositoryOwnerResponse(
            login = "ExampleOwner",
            avatarUrl = null,
            htmlUrl = "https://github.com/ExampleOwner",
            bio = "Passionate Kotlin Developer",
            company = "Example Inc.",
            followers = 100,
            following = 50,
            publicRepos = 10,
            createdAt = "2022-05-01T12:00:00Z",
            updatedAt = "2023-10-01T12:00:00Z",
            isHireable = isHireable
        )
    }
}