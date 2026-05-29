package de.fhe.wla_app.utils

import de.fhe.wla_app.storage.PaidGitHubRepository
import de.fhe.wla_app.storage.models.RemoteGitHubUser
import de.fhe.wla_app.storage.models.detail.RepositoryOwnerResponse
import de.fhe.wla_app.storage.models.detail.RepositoryResponse
import de.fhe.wla_app.storage.models.search.RepositoriesResponse
import de.fhe.wla_app.utils.PaidPreviewData
import de.fhe.wla_app.utils.PreviewData
import de.fhe.wla_app.utils.enums.SortOption
import de.fhe.wla_app.utils.enums.SortOrder
import retrofit2.Response
import javax.inject.Inject

class FakePaidGitHubRepository @Inject constructor() : PaidGitHubRepository {
    override suspend fun fetchRepositoryByOwnerAndName(
        owner: String,
        repo: String
    ): Response<RepositoryResponse> {
        return Response.success(PaidPreviewData.repositoryResponse)
    }

    override suspend fun fetchRepositoryOwnerByName(owner: String): Response<RepositoryOwnerResponse> {
        return Response.success(PaidPreviewData.getRepositoryOwnerResponse())
    }

    override suspend fun fetchCurrentUserInfo(): Response<RemoteGitHubUser> {
        return Response.success(null)
    }

    override suspend fun fetchRepositoriesByQuery(
        query: String,
        sortOption: SortOption?,
        page: Int
    ): Response<RepositoriesResponse> {
        val repositoryItems = listOf(PreviewData.repositoryItem)
        val repositoriesResponse = RepositoriesResponse(repositoryItems)
        return Response.success(repositoriesResponse)
    }
}