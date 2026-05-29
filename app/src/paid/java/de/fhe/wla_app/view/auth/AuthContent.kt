package de.fhe.wla_app.view.auth

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination
import de.fhe.wla_app.R
import de.fhe.wla_app.storage.models.RemoteGitHubUser
import de.fhe.wla_app.utils.HelperFunctions.HeightSpacer
import de.fhe.wla_app.utils.HelperFunctions.getPreviewNavDestination
import de.fhe.wla_app.utils.enums.PageState
import de.fhe.wla_app.utils.drawLayeredGradientBackground
import de.fhe.wla_app.utils.navigation.NavRoute
import de.fhe.wla_app.view.BottomNavigationBar
import de.fhe.wla_app.view.utils.IconTextDisplay

@Composable
fun AuthContent(
    userInfoPageState: PageState<RemoteGitHubUser>,
    isLoading: Boolean,
    logoutPageIntent: Intent?,
    handleWebLogoutCompletion: () -> Unit,
    resetLogoutPageIntent: () -> Unit,
    logout: () -> Unit,
    onBottomNavItemClick: (String) -> Unit,
    currentDestination: NavDestination?,
    modifier: Modifier = Modifier
) {
    val logoutResponseLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _: ActivityResult ->
        // github doesnt redirect back to app, so after closing the CCT, the result will be cancelled
        handleWebLogoutCompletion()
    }

    logoutPageIntent?.let {
        resetLogoutPageIntent()
        logoutResponseLauncher.launch(it)
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButtonPosition = FabPosition.End,
        floatingActionButton = { LogoutFab(logout) },
        bottomBar = {
            BottomNavigationBar(
                currentDestination = currentDestination,
                onItemClick = onBottomNavItemClick
            )
        },
        modifier = modifier
            .drawBehind { drawLayeredGradientBackground() }
    ) { innerPadding ->
        if (isLoading) {
            LoadingContent(modifier = Modifier.padding(innerPadding))
        } else {
            AuthContentBody(
                userInfoPageState = userInfoPageState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}

@Composable
fun LogoutFab(onClick: () -> Unit) {
    AuthFab(
        onClick = onClick,
        icon = Icons.AutoMirrored.Filled.Logout,
        text = "Logout"
    )
}

@Composable
fun AuthContentBody(
    userInfoPageState: PageState<RemoteGitHubUser>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (userInfoPageState) {
            is PageState.Loading -> LoadingContent()
            is PageState.Error -> ErrorContent(
                errorMessage = userInfoPageState.message
            )
            else -> userInfoPageState.data?.let { SuccessContent(it) }
        }
    }
}

@Composable
fun LoadingContent() {
    CircularProgressIndicator(
        modifier = Modifier.size(200.dp)
    )
}

@Composable
fun ErrorContent(errorMessage: String?) {
    val context = LocalContext.current
    val isNotPreview = !LocalInspectionMode.current

    IconTextDisplay(
        icon = Icons.Default.Clear,
        text = "An error occurred",
        textStyle = MaterialTheme.typography.titleLarge.copy(
            color = Color.Gray,
            fontWeight = FontWeight.Bold
        )
    )
    if (isNotPreview) {
        Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun SuccessContent(user: RemoteGitHubUser) {
    val containerShape = RoundedCornerShape(16.dp)

    Icon(
        painter = painterResource(id = R.drawable.ic_github),
        contentDescription = null,
        modifier = Modifier.size(100.dp),
        tint = Color(0xffe6e6e6)
    )

    HeightSpacer(height = 16.dp)

    Column(
        modifier = Modifier
            .background(
                color = Color(0xff34384b),
                shape = containerShape
            )
            .border(
                border = BorderStroke(1.dp, Color(0xff565656)),
                shape = containerShape
            )
            .padding(32.dp)
    ) {
        Text(
            text = "Welcome,",
            fontSize = 30.sp,
            color = Color(0xffa7a7a7),
            fontWeight = FontWeight.Bold,
        )
        HeightSpacer(height = 4.dp)
        Text(
            text = "@${user.login}",
            fontSize = 28.sp,
            color = Color(0xffa7a7a7),
            fontStyle = FontStyle.Italic
        )
    }
}

@Composable
@Preview(showBackground = true)
fun AuthContentPreview(
    @PreviewParameter(AuthPreviewStateProvider::class) state: PageState<RemoteGitHubUser>
) {
    AuthContent(
        userInfoPageState = state,
        isLoading = false,
        logoutPageIntent = null,
        handleWebLogoutCompletion = {  },
        resetLogoutPageIntent = {  },
        logout = {  },
        onBottomNavItemClick = {  },
        currentDestination = getPreviewNavDestination(NavRoute.GITHUB_AUTHENTICATION.name)
    )
}

private class AuthPreviewStateProvider : PreviewParameterProvider<PageState<RemoteGitHubUser>> {
    override val values: Sequence<PageState<RemoteGitHubUser>>
        get() = sequenceOf(
            PageState.Empty(),
            PageState.Error(message = "error"),
            PageState.Loading(),
            PageState.Success(data =
                              RemoteGitHubUser(
                                  id = 1,
                                  login = "TestUser"
                              )
            )
        )
}