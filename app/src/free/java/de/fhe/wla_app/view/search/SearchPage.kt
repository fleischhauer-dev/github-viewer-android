package de.fhe.wla_app.view.search

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import de.fhe.wla_app.R
import de.fhe.wla_app.storage.models.search.RepositoryItem
import de.fhe.wla_app.utils.HelperFunctions
import de.fhe.wla_app.utils.HelperFunctions.HeightSpacer
import de.fhe.wla_app.utils.drawLayeredGradientBackground
import de.fhe.wla_app.utils.enums.PageState
import de.fhe.wla_app.utils.isScrolledToEnd
import de.fhe.wla_app.view.previewstateprovider.RepositoriesPreviewStateProvider
import de.fhe.wla_app.view.utils.AppBarBackground
import de.fhe.wla_app.view.utils.FlexibleTopBar
import de.fhe.wla_app.view.viewmodel.SearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchPage(
    modifier: Modifier = Modifier,
    searchViewModel: SearchViewModel = hiltViewModel(),
) {
    val searchQueryState by searchViewModel.searchQuery.collectAsState()
    val repositoriesPageState by searchViewModel.repositories.collectAsState()
    val isLoadingPreviousPageState by searchViewModel.isLoadingPrevious.collectAsState()
    val isLoadingNextPageState by searchViewModel.isLoadingNext.collectAsState()
    val searchAppBarArgsState by searchViewModel.searchAppBarArgs.collectAsState()

    val topAppBarScrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            FlexibleTopBar(
                scrollBehavior = topAppBarScrollBehavior
            ) {
                AppBarBackground(
                    appBar = {
                        SearchHeader(searchAppBarArgs = searchAppBarArgsState)
                    }
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        SearchContent(
            repositoriesPageState = repositoriesPageState,
            searchQueryState = searchQueryState,
            isLoadingPreviousPageState = isLoadingPreviousPageState,
            isLoadingNextPageState = isLoadingNextPageState,
            isPaginating = searchViewModel::isPaginating,
            isLastPage = { searchViewModel.isLastPage },
            fetchPreviousRepositories = searchViewModel::fetchPreviousRepositories,
            fetchMoreRepositories = searchViewModel::fetchMoreRepositories,
            scrollBehavior = topAppBarScrollBehavior,
            expandHeader = {
                topAppBarScrollBehavior.state.heightOffset = 0f
            },
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawLayeredGradientBackground()
                }
                .padding(innerPadding)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchContent(
    repositoriesPageState: PageState<List<RepositoryItem>>,
    searchQueryState: String,
    isLoadingPreviousPageState: Boolean,
    isLoadingNextPageState: Boolean,
    isPaginating: () -> Boolean,
    isLastPage: () -> Boolean,
    fetchPreviousRepositories: () -> Unit,
    fetchMoreRepositories: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    expandHeader: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current

    when (repositoriesPageState) {
        is PageState.Success -> {
            RepositoryList(
                repositoriesPageState = repositoriesPageState,
                lastQuery = searchQueryState,
                isLoadingPreviousPageState = isLoadingPreviousPageState,
                isLoadingNextPageState = isLoadingNextPageState,
                isPaginating = isPaginating,
                fetchPreviousRepositories = fetchPreviousRepositories,
                isLastPage = isLastPage,
                fetchMoreRepositories = fetchMoreRepositories,
                scrollBehavior = scrollBehavior,
                modifier = modifier
            )
        }

        else -> {
            SearchPageStateDisplay(
                repositoriesPageState = repositoriesPageState,
                onErrorToast = { message ->
                    if (!isPreview) {
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                },
                expandHeader = expandHeader,
                modifier = modifier
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepositoryList(
    repositoriesPageState: PageState<List<RepositoryItem>>,
    lastQuery: String,
    isLoadingPreviousPageState: Boolean,
    isLoadingNextPageState: Boolean,
    isPaginating: () -> Boolean,
    fetchPreviousRepositories: () -> Unit,
    isLastPage: () -> Boolean,
    fetchMoreRepositories: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    modifier: Modifier = Modifier,
) {
    val padding = 24.dp

    val repositories = repositoriesPageState.data!!
    if (repositories.isEmpty()) {
        RepositoryListEmpty(
            lastQuery = lastQuery,
            modifier = modifier
                .padding(padding)
        )
    } else {
        RepositoryListContent(
            repositories = repositories,
            scrollBehavior = scrollBehavior,
            isLoadingPreviousPageState = isLoadingPreviousPageState,
            isLoadingNextPageState = isLoadingNextPageState,
            isPaginating = isPaginating,
            fetchPreviousRepositories = fetchPreviousRepositories,
            isLastPage = isLastPage,
            fetchMoreRepositories = fetchMoreRepositories,
            modifier = modifier
                .padding(horizontal = padding)
                .padding(top = padding)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepositoryListContent(
    repositories: List<RepositoryItem>,
    scrollBehavior: TopAppBarScrollBehavior,
    isLoadingPreviousPageState: Boolean,
    isLoadingNextPageState: Boolean,
    isPaginating: () -> Boolean,
    fetchPreviousRepositories: () -> Unit,
    isLastPage: () -> Boolean,
    fetchMoreRepositories: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberLazyListState()
    val isFirstItemVisible by remember {
        derivedStateOf { scrollState.firstVisibleItemIndex == 0 }
    }
    val endOfListReached by remember {
        derivedStateOf { scrollState.isScrolledToEnd() }
    }

    LaunchedEffect(isFirstItemVisible) {
        if (isFirstItemVisible && !isPaginating()) {
            fetchPreviousRepositories()
        }
    }
    LaunchedEffect(endOfListReached) {
        if (endOfListReached && !isPaginating()) {
            if (!isLastPage()) {
                fetchMoreRepositories()
            } else {
                Toast.makeText(context, "Last Page reached", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isLoadingPreviousPageState) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(32.dp)
                    .fillMaxWidth()
            )
            HeightSpacer(height = 16.dp)
        }

        LazyColumn(
            modifier = Modifier
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .testTag(context.getString(R.string.test_tag_search_list)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            state = scrollState
        ) {
            items(
                items = repositories,
                key = { it.id }
            ) { repository ->
                RepositoryListItem(
                    repository = repository,
                    onThumbnailClick = {
                        val url = repository.owner.profileUrl
                        HelperFunctions.openUrlInBrowser(context, url)
                    },
                    modifier = Modifier
                        .fillParentMaxWidth()
                )
            }
            if (isLoadingNextPageState) {
                item {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(32.dp)
                            .fillMaxWidth()
                    )
                    HeightSpacer(height = 16.dp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun SearchScreenPreview(
    @PreviewParameter(RepositoriesPreviewStateProvider::class) state: PageState<List<RepositoryItem>>
) {
    SearchContent(
        repositoriesPageState = state,
        searchQueryState = "",
        isLoadingPreviousPageState = false,
        isLoadingNextPageState = false,
        isPaginating = { false },
        isLastPage = { false },
        fetchPreviousRepositories = { },
        fetchMoreRepositories = { },
        scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(),
        expandHeader = {},
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawLayeredGradientBackground()
            },
    )
}

