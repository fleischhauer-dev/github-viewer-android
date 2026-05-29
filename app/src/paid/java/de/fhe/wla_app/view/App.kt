package de.fhe.wla_app.view

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import de.fhe.wla_app.ui.theme.Wla_appTheme
import de.fhe.wla_app.view.auth.AuthPage
import de.fhe.wla_app.view.detail.DetailPage
import de.fhe.wla_app.view.search.SearchPage
import de.fhe.wla_app.view.viewmodel.AppViewModel
import de.fhe.wla_app.view.viewmodel.DetailRepoViewModel
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.currentBackStackEntryAsState
import de.fhe.wla_app.utils.bottomNavigation
import de.fhe.wla_app.utils.navigation.NavRoute
import de.fhe.wla_app.view.viewmodel.AuthViewModel

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }
val LocalAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun App(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val detailRepoViewModel: DetailRepoViewModel = hiltViewModel()
    val appViewModel: AppViewModel = viewModel()
    // must be kept at top of hierarchy, else disposable of AuthService happens and causes crash
    val authViewModel: AuthViewModel = hiltViewModel()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentNavRoute = NavRoute.valueOf(
        currentDestination?.route ?: NavRoute.SEARCH.name
    )

    val detailRepoUiState by detailRepoViewModel.detailUiState.collectAsState()
    val lastDetailImageDataState by appViewModel.lastDetailImageData.collectAsState()

    SharedTransitionLayout {
        CompositionLocalProvider(
            LocalSharedTransitionScope provides this@SharedTransitionLayout,
        ) {
            NavHost(
                navController = navController,
                startDestination = NavRoute.SEARCH.name,
                modifier = modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
            ) {
                composable(route = NavRoute.SEARCH.name) {
                    CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                        SearchPage(
                            navigateToDetailRepoScreen = { ownerName, repoName, currentRepImageData ->
                                appViewModel.setLastDetailImageData(currentRepImageData)
                                detailRepoViewModel.fetchRepositoryAndOwner(ownerName, repoName)
                                navController.navigate(NavRoute.DETAIL_REPO.name)
                            },
                            lastDetailImageData = lastDetailImageDataState,
                            onBottomNavItemClick = navController::bottomNavigation,
                            currentDestination = currentDestination,
                        )
                    }
                }
                composable(route = NavRoute.DETAIL_REPO.name) {
                    CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                        DetailPage(
                            detailRepoUiState = detailRepoUiState,
                            currentRepoImageData = lastDetailImageDataState,
                            onNavigateUp = { navController.navigateUp() },
                        )
                    }
                }
                composable(route = NavRoute.GITHUB_AUTHENTICATION.name) {
                    AuthPage(
                        onBottomNavItemClick = navController::bottomNavigation,
                        currentDestination = currentDestination,
                        authViewModel = authViewModel,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    Wla_appTheme {
        App()
    }
}