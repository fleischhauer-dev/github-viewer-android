package de.fhe.wla_app.view.model

import de.fhe.wla_app.utils.enums.SortOption

data class SearchAppBarArgs(
    val searchQuery: String,
    val onSearchQueryChange: (String) -> Unit,
    val onSearchClear: () -> Unit,
    val selectedSortOption: SortOption?,
    val onSortOptionChange: (SortOption?) -> Unit
)
