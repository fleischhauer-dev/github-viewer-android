package de.fhe.wla_app.view.auth

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import de.fhe.wla_app.storage.models.RemoteGitHubUser
import de.fhe.wla_app.utils.enums.PageState
import de.fhe.wla_app.view.viewmodel.AuthViewModel

@Composable
fun AuthPage(
    onBottomNavItemClick: (String) -> Unit,
    currentDestination: NavDestination?,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel,
) {
    val context = LocalContext.current
    val isAuthenticatedState by authViewModel.isAuthenticated.collectAsState()
    val toastMessageState by authViewModel.toastFlow.collectAsState()
    val isLoadingState by authViewModel.loadingFlow.collectAsState()

    val userInfoPageState by authViewModel.remoteUser.collectAsState()
    val loginPageIntentState by authViewModel.openAuthPageFlow.collectAsState()
    val logoutPageIntentState by authViewModel.logoutPageFlow.collectAsState()

    LaunchedEffect(toastMessageState) {
        toastMessageState?.let {
            Toast.makeText(context, toastMessageState, Toast.LENGTH_SHORT).show()
            authViewModel.resetToastMessage()
        }
    }

    AuthenticationContent(
        isAuthenticated = isAuthenticatedState,
        isLoading = isLoadingState,
        userInfoPageState = userInfoPageState,
        logoutPageIntent = logoutPageIntentState,
        loginPageIntent = loginPageIntentState,
        authViewModel = authViewModel,
        currentDestination = currentDestination,
        onBottomNavItemClick = onBottomNavItemClick,
        modifier = modifier
    )
}

@Composable
fun LoadingContent(modifier: Modifier) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        CircularProgressIndicator(
            modifier = Modifier
                .align(Alignment.Center)
                .size(200.dp)
        )
    }
}

@Composable
private fun AuthenticationContent(
    isAuthenticated: Boolean,
    isLoading: Boolean,
    userInfoPageState: PageState<RemoteGitHubUser>,
    logoutPageIntent: Intent?,
    loginPageIntent: Intent?,
    authViewModel: AuthViewModel,
    currentDestination: NavDestination?,
    onBottomNavItemClick: (String) -> Unit,
    modifier: Modifier
) {
    if (isAuthenticated) {
        AuthContent(
            userInfoPageState = userInfoPageState,
            isLoading = isLoading,
            logoutPageIntent = logoutPageIntent,
            handleWebLogoutCompletion = authViewModel::handleWebLogoutCompletion,
            resetLogoutPageIntent = authViewModel::resetLogoutPageIntent,
            logout = authViewModel::logout,
            currentDestination = currentDestination,
            onBottomNavItemClick = onBottomNavItemClick,
            modifier = modifier
        )
    } else {
        LoginContent(
            openAuthPageIntent = loginPageIntent,
            isLoading = isLoading,
            toastAuthorizationCancelled = authViewModel::toastAuthorizationCanceled,
            handleAuthResponseIntent = authViewModel::handleAuthResponseIntent,
            resetOpenAuthPageIntent = authViewModel::resetOpenAuthPageIntent,
            startLogin = authViewModel::startLogin,
            currentDestination = currentDestination,
            onBottomNavItemClick = onBottomNavItemClick,
            modifier = modifier
        )
    }
}


