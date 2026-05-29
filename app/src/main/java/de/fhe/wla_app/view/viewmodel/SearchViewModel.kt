package de.fhe.wla_app.view.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.fhe.wla_app.di.IoDispatcher
import de.fhe.wla_app.storage.GitHubRepository
import de.fhe.wla_app.storage.models.search.RepositoryItem
import de.fhe.wla_app.utils.constants.NetworkConstants
import de.fhe.wla_app.utils.enums.PageState
import de.fhe.wla_app.utils.enums.PagingDirection
import de.fhe.wla_app.utils.enums.SortOption
import de.fhe.wla_app.view.model.SearchAppBarArgs
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val gitHubRepositoryImpl: GitHubRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {
    private var page = 1

    private var _isLoadingPrevious = MutableStateFlow(false)
    private var _isLoadingNext = MutableStateFlow(false)
    private var previousPagingDirection = PagingDirection.NEXT
    private var _isLastPage = false

    private var _searchQuery = MutableStateFlow("")
    private var _selectedSortOption = MutableStateFlow<SortOption?>(null)

    private var _repositories = MutableStateFlow<PageState<List<RepositoryItem>>>(
        PageState.Empty()
    )
    private var searchQueryDebounce: Job? = null

    // Public variables
    val isLoadingPrevious = _isLoadingPrevious.asStateFlow()
    val isLoadingNext = _isLoadingNext.asStateFlow()
    val isLastPage get() = _isLastPage

    val searchQuery = _searchQuery.asStateFlow()
    val repositories = _repositories.asStateFlow()
    val searchAppBarArgs: StateFlow<SearchAppBarArgs> = combine(
        _searchQuery,
        _selectedSortOption
    ) { query, sortOption ->
        SearchAppBarArgs(
            searchQuery = query,
            onSearchQueryChange = ::setSearchQuery,
            onSearchClear = ::clearSearchQuery,
            selectedSortOption = sortOption,
            onSortOptionChange = ::sortRepositoriesByOption
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = SearchAppBarArgs(
            searchQuery = _searchQuery.value,
            onSearchQueryChange = ::setSearchQuery,
            onSearchClear = ::clearSearchQuery,
            selectedSortOption = _selectedSortOption.value,
            onSortOptionChange = ::sortRepositoriesByOption
        )
    )

    fun setSearchQuery(searchQuery: String) {
        _searchQuery.value = searchQuery
        _repositories.value = PageState.Loading()
        resetPage()

        if (searchQuery.isBlank()) {
            _repositories.value = PageState.Empty()
            return
        }

        searchQueryDebounce?.cancel()
        searchQueryDebounce = viewModelScope.launch(ioDispatcher) {
            delay(1000L)
            fetchRepositories()
        }
    }

    private fun clearSearchQuery() {
        _searchQuery.value = ""
        resetPage()
        _repositories.value = PageState.Empty()
    }

    fun sortRepositoriesByOption(sortOption: SortOption?) {
        _selectedSortOption.value = sortOption

        resetPage()
        fetchRepositories()
    }

    private fun fetchRepositories() {
        if (searchQuery.value.isBlank()) return

        if (!isPaginating()) {
            setPageStateLoading()
        }
        viewModelScope.launch(ioDispatcher) {
            val client = gitHubRepositoryImpl.fetchRepositoriesByQuery(
                searchQuery.value,
                _selectedSortOption.value,
                page
            )

            if (client.isSuccessful) {
                val clientRepositories = client.body()?.items ?: emptyList()
                checkForLastPage(clientRepositories)
                var resultRepositories: List<RepositoryItem> = emptyList()

                if (page == 1) {
                    resultRepositories = clientRepositories
                }
                if (isLoadingPrevious.value) {
                    resultRepositories = loadPreviousPage(clientRepositories)
                }
                if (isLoadingNext.value) {
                    resultRepositories = loadNextPage(clientRepositories)
                }

                _repositories.value = PageState.Success(
                    resultRepositories
                )
            } else {
                val errorMessage = client.errorBody()?.string() ?: "Unknown Error"
                _repositories.value = PageState.Error(
                    message = errorMessage
                )

                resetPage()
            }
            resetLoadingPageState()
        }
    }

    private fun checkForLastPage(fetchedRepositories: List<RepositoryItem>) {
        _isLastPage = (fetchedRepositories.size < NetworkConstants.GITHUB_REPOSITORIES_PER_PAGE)
    }

    private fun loadNextPage(newRepos: List<RepositoryItem>): List<RepositoryItem> {
        val pageSize = NetworkConstants.GITHUB_REPOSITORIES_PER_PAGE
        var updatedList = repositories.value.data!!.plus(newRepos).toMutableList()

        if (updatedList.size > (pageSize * 2)) {
            updatedList = updatedList.takeLast(pageSize * 2).toMutableList()
        }
        return updatedList
    }

    private fun loadPreviousPage(newRepos: List<RepositoryItem>): List<RepositoryItem> {
        val pageSize = NetworkConstants.GITHUB_REPOSITORIES_PER_PAGE
        var updatedList = newRepos.plus(repositories.value.data!!).toMutableList()

        if (updatedList.size > (pageSize * 2)) {
            updatedList = updatedList.take(pageSize * 2).toMutableList()
        }
        return updatedList
    }

    fun fetchMoreRepositories() {
        if (isPaginating() || searchQuery.value.isBlank()) return

        _isLoadingNext.value = true

        val pagingIncrement = when (previousPagingDirection) {
            PagingDirection.NEXT -> 1
            else -> 2
        }
        previousPagingDirection = PagingDirection.NEXT

        page += pagingIncrement
        fetchRepositories()
    }

    fun fetchPreviousRepositories() {
        val minPage = when (previousPagingDirection) {
            PagingDirection.PREVIOUS -> 2
            PagingDirection.NEXT -> 3
        }

        if (page < minPage || isPaginating() || searchQuery.value.isBlank()) return

        _isLoadingPrevious.value = true

        val pagingDecrement = when (previousPagingDirection) {
            PagingDirection.PREVIOUS -> 1
            else -> 2
        }
        previousPagingDirection = PagingDirection.PREVIOUS

        _isLastPage = false

        page -= pagingDecrement
        fetchRepositories()
    }

    private fun setPageStateLoading() {
        _repositories.value = PageState.Loading()
    }

    private fun resetPage() {
        page = 1
        previousPagingDirection = PagingDirection.NEXT
        _isLastPage = false
    }

    fun isPaginating(): Boolean {
        return isLoadingPrevious.value || isLoadingNext.value
    }

    private fun resetLoadingPageState() {
        _isLoadingPrevious.value = false
        _isLoadingNext.value = false
    }
}