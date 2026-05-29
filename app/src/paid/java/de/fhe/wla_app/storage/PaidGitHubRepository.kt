package de.fhe.wla_app.storage

import de.fhe.wla_app.storage.models.RemoteGitHubUser
import de.fhe.wla_app.storage.models.detail.RepositoryOwnerResponse
import de.fhe.wla_app.storage.models.detail.RepositoryResponse
import retrofit2.Response

interface PaidGitHubRepository : GitHubRepository {
    suspend fun fetchRepositoryByOwnerAndName(owner: String, repo:String): Response<RepositoryResponse>
    suspend fun fetchRepositoryOwnerByName(owner: String): Response<RepositoryOwnerResponse>
    suspend fun fetchCurrentUserInfo(): Response<RemoteGitHubUser>
}