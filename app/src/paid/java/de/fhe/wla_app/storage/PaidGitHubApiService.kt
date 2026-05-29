package de.fhe.wla_app.storage

import de.fhe.wla_app.storage.models.RemoteGitHubUser
import de.fhe.wla_app.storage.models.detail.RepositoryOwnerResponse
import de.fhe.wla_app.storage.models.detail.RepositoryResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface PaidGitHubApiService : GitHubApiService {
    @GET("repos/{owner}/{repo}")
    suspend fun fetchRepositoryByOwnerAndName(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<RepositoryResponse>

    @GET("users/{username}")
    suspend fun fetchRepositoryOwner(@Path("username") username: String): Response<RepositoryOwnerResponse>

    @GET("user")
    suspend fun fetchCurrentUserInfo(): Response<RemoteGitHubUser>
}