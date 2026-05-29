package de.fhe.wla_app.utils

import de.fhe.wla_app.storage.models.search.RepositoriesOwner
import de.fhe.wla_app.storage.models.search.RepositoryItem
import de.fhe.wla_app.view.model.SearchAppBarArgs

object PreviewData {
    private val repositoriesOwner = RepositoriesOwner(
        avatarUrl = null,
        profileUrl = "https://github.com/ExampleOwner",
        name = "ExampleOwner"
    )
    val repositoryItem = RepositoryItem(
        id = 1,
        name = "Example Repo",
        description = "this is such a good repo that I have to write a long description for it, so everybody will understand this repo better than forever",
        stargazers_count = 500,
        forks_count = 600,
        updated_at = "2011-01-26T19:14:43Z",
        html_url = "https://github.com/ExampleOwner/ExampleRepo",
        owner = repositoriesOwner,
    )
    val searchAppBarArgs = SearchAppBarArgs(
        searchQuery = "",
        onSearchQueryChange = {},
        onSearchClear = {},
        selectedSortOption = null,
        onSortOptionChange = {}
    )
}