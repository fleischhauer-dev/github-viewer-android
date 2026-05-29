package de.fhe.wla_app.view.auth

import android.app.Activity.RESULT_CANCELED
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import de.fhe.wla_app.R
import de.fhe.wla_app.utils.HelperFunctions.getPreviewNavDestination
import de.fhe.wla_app.utils.drawLayeredGradientBackground
import de.fhe.wla_app.utils.navigation.NavRoute
import de.fhe.wla_app.view.BottomNavigationBar

@Composable
fun LoginContent(
    openAuthPageIntent: Intent?,
    isLoading: Boolean,
    toastAuthorizationCancelled: () -> Unit,
    handleAuthResponseIntent: (Intent) -> Unit,
    resetOpenAuthPageIntent: () -> Unit,
    startLogin: () -> Unit,
    onBottomNavItemClick: (String) -> Unit,
    currentDestination: NavDestination?,
    modifier: Modifier = Modifier
) {
    val getAuthResponseLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        if (result.resultCode == RESULT_CANCELED) {
            toastAuthorizationCancelled()
        } else {
            val dataIntent = result.data
            if (dataIntent != null) {
                handleAuthResponseIntent(dataIntent)
            }
        }
    }

    openAuthPageIntent?.let {
        resetOpenAuthPageIntent()
        getAuthResponseLauncher.launch(it)
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButtonPosition = FabPosition.End,
        floatingActionButton = {
            AuthFab(
                onClick = startLogin,
                icon = Icons.AutoMirrored.Filled.Login,
                text = "Login"
            )
        },
        bottomBar = {
            BottomNavigationBar(
                currentDestination = currentDestination,
                onItemClick = onBottomNavItemClick
            )
        },
        modifier = modifier
            .drawBehind {
                drawLayeredGradientBackground()
            }
    ) { innerPadding ->
        if (isLoading) {
            LoadingContent(modifier = Modifier.padding(innerPadding))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_github),
                    contentDescription = null,
                    modifier = Modifier
                        .size(200.dp),
                    tint = Color(0xffe6e6e6)
                )
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun LoginScreenPreview() {
    LoginContent(
        openAuthPageIntent = null,
        isLoading = true,
        toastAuthorizationCancelled = { },
        handleAuthResponseIntent = { },
        resetOpenAuthPageIntent = { },
        startLogin = { },
        onBottomNavItemClick = {  },
        currentDestination = getPreviewNavDestination(NavRoute.GITHUB_AUTHENTICATION.name)
    )
}

