package de.fhe.wla_app.utils.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Search

object TopLevelDestinations {
    val topLevelDestinations = listOf(
        TopLevelRoute("Search", NavRoute.SEARCH, Icons.Default.Search),
        TopLevelRoute("Authentication", NavRoute.GITHUB_AUTHENTICATION, Icons.Default.AccountCircle)
    )
    fun isTopLevelDestination(routeName: String?): Boolean {
        if (routeName == null) return false
        return topLevelDestinations.any { it.route.name == routeName }
    }
}