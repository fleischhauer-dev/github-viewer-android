package de.fhe.wla_app.storage

import de.fhe.wla_app.storage.models.search.RepositoriesResponse
import de.fhe.wla_app.utils.enums.SortOption
import de.fhe.wla_app.utils.enums.SortOrder
import retrofit2.Response
import javax.inject.Inject

open class GitHubRepositoryImpl @Inject constructor(
    private val apiService: GitHubApiService
) : GitHubRepository {
    override suspend fun fetchRepositoriesByQuery(
        query: String,
        sortOption: SortOption?,
        page: Int,
    ): Response<RepositoriesResponse> {
        return apiService.fetchRepositoriesByQuery(
            query,
            sortOption?.name?.lowercase(),
            page
        )
    }
}