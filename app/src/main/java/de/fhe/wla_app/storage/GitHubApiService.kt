package de.fhe.wla_app.storage

import de.fhe.wla_app.storage.models.search.RepositoriesResponse
import de.fhe.wla_app.utils.constants.NetworkConstants
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface GitHubApiService {
    @GET("search/repositories")
    suspend fun fetchRepositoriesByQuery(
        @Query("q") query: String,
        @Query("sort") sort: String?, // Default: best match
        @Query("page") page: Int? = 1,
        @Query("per_page") perPage: Int? = NetworkConstants.GITHUB_REPOSITORIES_PER_PAGE,
        @Query("order") order: String? = "desc"
    ): Response<RepositoriesResponse>
}