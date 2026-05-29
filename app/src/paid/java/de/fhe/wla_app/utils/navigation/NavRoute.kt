package de.fhe.wla_app.utils.navigation

import androidx.annotation.StringRes
import de.fhe.wla_app.R

enum class NavRoute(@StringRes val title: Int) {
    SEARCH(title = R.string.search_screen_title),
    DETAIL_REPO(title = R.string.detail_repo_screen_title),
    GITHUB_AUTHENTICATION(title = R.string.github_authentication_title)
}