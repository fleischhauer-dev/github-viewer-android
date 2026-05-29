package de.fhe.wla_app

import de.fhe.wla_app.storage.GitHubRepositoryImpl
import de.fhe.wla_app.storage.models.search.RepositoriesResponse
import de.fhe.wla_app.utils.MainCoroutineRule
import de.fhe.wla_app.utils.enums.PageState
import de.fhe.wla_app.utils.enums.SortOption
import de.fhe.wla_app.view.viewmodel.SearchViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private lateinit var viewModel: SearchViewModel
    private val mockRepository: GitHubRepositoryImpl = mockk(relaxed = true)

    @ExperimentalCoroutinesApi
    @get:Rule
    var mainCoroutineRule = MainCoroutineRule()

    @Before
    fun setUp() {
        val testDispatcher = StandardTestDispatcher()
        viewModel = SearchViewModel(mockRepository, testDispatcher)
    }

    @Test
    fun `setSearchQuery should debounce and fetch repositories successfully`() = runTest {
        // Arrange
        val query = "Kotlin"
        coEvery { mockRepository.fetchRepositoriesByQuery(query, any(), any()) } returns Response
            .success(RepositoriesResponse(listOf()))

        // Act
        viewModel.setSearchQuery(query)
        advanceUntilIdle()

        // Assert
        assert(viewModel.searchQuery.value == query)
        assert(viewModel.repositories.value is PageState.Success)
        coVerify { mockRepository.fetchRepositoriesByQuery(query, any(), 1) }
    }

    @Test
    fun `setSearchQuery should set repositories to empty if query is blank`() = runTest {
        // Arrange
        val query = "Kotlin"
        coEvery { mockRepository.fetchRepositoriesByQuery(query, any(), any()) } returns Response
            .success(RepositoriesResponse(listOf()))
        viewModel.setSearchQuery(query)
        advanceUntilIdle()
        // Verify Arrange
        assert(viewModel.searchQuery.value == query)
        assert(viewModel.repositories.value is PageState.Success)
        coVerify { mockRepository.fetchRepositoriesByQuery(query, any(), 1) }

        // Act
        viewModel.setSearchQuery("")
        advanceUntilIdle()

        // Assert
        assertTrue(viewModel.searchQuery.value.isBlank())
        assert(viewModel.repositories.value is PageState.Empty)
        coVerify(exactly = 1) { mockRepository.fetchRepositoriesByQuery(query, any(), 1) }
    }

    @Test
    fun `sortRepositoriesByOption should update sort option but not fetch when query is empty`() = runTest {
        // Arrange
        val sortOption = SortOption.STARS
        coEvery { mockRepository.fetchRepositoriesByQuery(any(), sortOption, any()) } returns Response
            .success(RepositoriesResponse(listOf()))
        // Create an empty collector for the StateFlow
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.searchAppBarArgs.collect {}
        }

        // Act
        viewModel.sortRepositoriesByOption(sortOption)
        advanceUntilIdle()

        val selectedOption = viewModel.searchAppBarArgs.value.selectedSortOption

        // Assert
        assertEquals(sortOption, selectedOption)
        assertTrue(viewModel.searchQuery.value.isBlank())
        assert(viewModel.repositories.value is PageState.Empty)
        coVerify(exactly = 0) { mockRepository.fetchRepositoriesByQuery(any(), sortOption, 1) }
    }
}