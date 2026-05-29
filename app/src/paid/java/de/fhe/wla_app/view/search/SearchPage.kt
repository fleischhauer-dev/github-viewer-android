package de.fhe.wla_app.view.search

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.navigation.NavDestination
import de.fhe.wla_app.R
import de.fhe.wla_app.storage.models.search.RepositoryItem
import de.fhe.wla_app.utils.HelperFunctions
import de.fhe.wla_app.utils.HelperFunctions.HeightSpacer
import de.fhe.wla_app.utils.drawLayeredGradientBackground
import de.fhe.wla_app.utils.enums.PageState
import de.fhe.wla_app.utils.isScrolledToEnd
import de.fhe.wla_app.view.BottomNavigationBar
import de.fhe.wla_app.view.LocalAnimatedVisibilityScope
import de.fhe.wla_app.view.LocalSharedTransitionScope
import de.fhe.wla_app.view.model.SharedRepoImageData
import de.fhe.wla_app.view.previewstateprovider.RepositoriesPreviewStateProvider
import de.fhe.wla_app.view.utils.AppBarBackground
import de.fhe.wla_app.view.utils.FlexibleTopBar
import de.fhe.wla_app.view.viewmodel.SearchViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchPage(
    navigateToDetailRepoScreen: (String, String, SharedRepoImageData) -> Unit,
    lastDetailImageData: SharedRepoImageData,
    onBottomNavItemClick: (String) -> Unit,
    currentDestination: NavDestination?,
    modifier: Modifier = Modifier,
    searchViewModel: SearchViewModel = hiltViewModel(),
) {
    val searchQueryState by searchViewModel.searchQuery.collectAsState()
    val repositoriesPageState by searchViewModel.repositories.collectAsState()
    val isLoadingPreviousPageState by searchViewModel.isLoadingPrevious.collectAsState()
    val isLoadingNextPageState by searchViewModel.isLoadingNext.collectAsState()
    val searchAppBarArgsState by searchViewModel.searchAppBarArgs.collectAsState()
    val enterScrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            FlexibleTopBar(
                scrollBehavior = enterScrollBehavior
            ) {
                AppBarBackground(appBar = {
                    SearchHeader(
                        searchAppBarArgs = searchAppBarArgsState
                    )
                })
            }
        },
        bottomBar = {
            BottomNavigationBar(
                currentDestination = currentDestination,
                onItemClick = onBottomNavItemClick
            )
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
            navigateToDetailRepoScreen = navigateToDetailRepoScreen,
            lastDetailImageData = lastDetailImageData,
            scrollBehavior = enterScrollBehavior,
            expandHeader = {
                enterScrollBehavior.state.heightOffset = 0f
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
    navigateToDetailRepoScreen: (String, String, SharedRepoImageData) -> Unit,
    lastDetailImageData: SharedRepoImageData,
    scrollBehavior: TopAppBarScrollBehavior,
    expandHeader: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isNotPreview = !LocalInspectionMode.current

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
                navigateToDetailRepoScreen = navigateToDetailRepoScreen,
                lastDetailImageData = lastDetailImageData,
                scrollBehavior = scrollBehavior,
                modifier = modifier
            )
        }

        else -> {
            SearchPageStateDisplay(
                repositoriesPageState = repositoriesPageState,
                onErrorToast = { message ->
                    if (isNotPreview) {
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
    navigateToDetailRepoScreen: (String, String, SharedRepoImageData) -> Unit,
    lastDetailImageData: SharedRepoImageData,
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
            navigateToDetailRepoScreen = navigateToDetailRepoScreen,
            lastDetailImageData = lastDetailImageData,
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
    navigateToDetailRepoScreen: (String, String, SharedRepoImageData) -> Unit,
    lastDetailImageData: SharedRepoImageData,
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

    // top previous, bottom next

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
                .testTag(context.getString(R.string.test_tag_search_list))
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            state = scrollState
        ) {
            itemsIndexed(
                items = repositories,
                key = { _, item -> item.id }
            ) { index, item ->
                val currentRepImageData = SharedRepoImageData(
                    item.owner.avatarUrl,
                    index
                )
                RepositoryListItem(
                    repository = item,
                    onItemClick = {
                        navigateToDetailRepoScreen(
                            item.owner.name,
                            item.name,
                            currentRepImageData
                        )
                    },
                    onThumbnailClick = {
                        val url = item.owner.profileUrl
                        HelperFunctions.openUrlInBrowser(context, url)
                    },
                    sharedRepoImageData = currentRepImageData,
                    lastDetailRepoImageData = lastDetailImageData,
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

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
@Preview(
    showBackground = true,
)
fun SearchPagePreview(
    @PreviewParameter(RepositoriesPreviewStateProvider::class) state: PageState<List<RepositoryItem>>
) {
    SharedTransitionLayout {
        AnimatedVisibility(visible = true) {
            CompositionLocalProvider(
                LocalSharedTransitionScope provides this@SharedTransitionLayout,
                LocalAnimatedVisibilityScope provides this
            ) {
                SearchContent(
                    repositoriesPageState = state,
                    searchQueryState = "cat",
                    isLoadingPreviousPageState = false,
                    isLoadingNextPageState = false,
                    isPaginating = { false },
                    isLastPage = { false },
                    fetchPreviousRepositories = { },
                    fetchMoreRepositories = { },
                    navigateToDetailRepoScreen = { _, _, _ -> },
                    lastDetailImageData = SharedRepoImageData(),
                    scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(),
                    expandHeader = {},
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            drawLayeredGradientBackground()
                        }
                )
            }
        }
    }
}