package de.fhe.wla_app

import de.fhe.wla_app.storage.GitHubApiService
import de.fhe.wla_app.storage.GitHubRepositoryImpl
import de.fhe.wla_app.storage.models.search.RepositoriesResponse
import de.fhe.wla_app.utils.PreviewData
import de.fhe.wla_app.utils.enums.SortOption
import de.fhe.wla_app.utils.enums.SortOrder
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class GitHubRepositoryImplTest {
    private lateinit var gitHubRepository: GitHubRepositoryImpl
    private val mockApiService: GitHubApiService = mockk()

    @Before
    fun setup() {
        gitHubRepository = GitHubRepositoryImpl(mockApiService)
    }

    @Test
    fun `fetchRepositoriesByQuery should call apiService with correct parameters`() = runBlocking {
        // Arrange
        val query = "kotlin"
        val sortOption = SortOption.STARS
        val page = 1
        val mockResponse = Response.success(RepositoriesResponse(listOf(PreviewData.repositoryItem)))

        // Mocking der apiService Methode
        coEvery { mockApiService.fetchRepositoriesByQuery(query, sortOption.name.lowercase(), page) } returns mockResponse

        // Act
        val result = gitHubRepository.fetchRepositoriesByQuery(query, sortOption, page)

        // Assert
        assertEquals(mockResponse, result)
        coVerify {
            mockApiService.fetchRepositoriesByQuery(
                query,
                sortOption.name.lowercase(),
                page
            )
        }
    }

    @Test
    fun `fetchRepositoriesByQuery should return error response when apiService fails`() = runBlocking {
        // Arrange
        val query = "java"
        val sortOption = SortOption.FORKS
        val page = 2
        val mockResponseBody: ResponseBody = mockk(relaxed = true)
        val mockResponse: Response<RepositoriesResponse> = Response.error(404, mockResponseBody)

        // Mocking der apiService Methode
        coEvery { mockApiService.fetchRepositoriesByQuery(query, sortOption.name.lowercase(), page) } returns mockResponse

        // Act
        val result = gitHubRepository.fetchRepositoriesByQuery(query, sortOption, page)

        // Assert
        assertEquals(mockResponse, result)
        coVerify {
            mockApiService.fetchRepositoriesByQuery(
                query,
                sortOption.name.lowercase(),
                page
            )
        }
    }
}