package de.fhe.wla_app.view

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import de.fhe.wla_app.utils.HelperFunctions.getPreviewNavDestination
import de.fhe.wla_app.utils.angledGradientBackground
import de.fhe.wla_app.utils.navigation.NavRoute
import de.fhe.wla_app.utils.navigation.TopLevelDestinations

@Composable
fun BottomNavigationBar(
    currentDestination: NavDestination?,
    onItemClick: (String) -> Unit
) {
    val topLevelDestinations = TopLevelDestinations.topLevelDestinations
    if (!TopLevelDestinations.isTopLevelDestination(currentDestination?.route)) {
        return
    }

    BottomNavigation(
        backgroundColor = Color.Transparent,
        modifier = Modifier
            .angledGradientBackground(
                colors = listOf(
                    Color(0xff060f45),
                    Color(0xff225691)
                ),
                degrees = -90f
            )
            .navigationBarsPadding(),
        elevation = 0.dp,
    ) {
        topLevelDestinations.forEach { topLevelRoute ->
            val topLevelRouteName = topLevelRoute.route.name

            BottomNavigationItem(
                icon = { Icon(topLevelRoute.icon, contentDescription = topLevelRoute.name) },
                label = { Text(topLevelRoute.name) },
                selected = currentDestination?.hierarchy?.any {
                    it.hasRoute(
                        topLevelRouteName,
                        null
                    )
                } == true,
                onClick = { onItemClick(topLevelRouteName) },
                unselectedContentColor = Color(0xffa4a4a4),
                selectedContentColor = Color.White,
                modifier = Modifier
            )
        }
    }
}

@Composable
@Preview(
    showBackground = true
)
fun BottomNavigationBarPreview() {
    BottomNavigationBar(
        currentDestination = getPreviewNavDestination(NavRoute.SEARCH.name),
        onItemClick = {}
    )
}

