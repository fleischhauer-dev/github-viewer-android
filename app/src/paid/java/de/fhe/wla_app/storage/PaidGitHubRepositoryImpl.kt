package de.fhe.wla_app.storage

import de.fhe.wla_app.storage.models.RemoteGitHubUser
import retrofit2.Response
import javax.inject.Inject

class PaidGitHubRepositoryImpl @Inject constructor(
    private val apiService: PaidGitHubApiService
) : GitHubRepositoryImpl(apiService), PaidGitHubRepository {
    override suspend fun fetchRepositoryByOwnerAndName(owner: String, repo:String) = apiService.fetchRepositoryByOwnerAndName(owner, repo)

    override suspend fun fetchRepositoryOwnerByName(owner: String) = apiService.fetchRepositoryOwner(owner)

    override suspend fun fetchCurrentUserInfo(): Response<RemoteGitHubUser> = apiService.fetchCurrentUserInfo()
}