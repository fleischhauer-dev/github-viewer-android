package de.fhe.wla_app.view.previewstateprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import de.fhe.wla_app.storage.models.search.RepositoryItem
import de.fhe.wla_app.utils.enums.PageState
import de.fhe.wla_app.utils.PreviewData

class RepositoriesPreviewStateProvider : PreviewParameterProvider<PageState<List<RepositoryItem>>> {
    private fun getListItems(): List<RepositoryItem> {
        return mutableListOf<RepositoryItem>().apply {
            repeat(5) {
                add(
                    PreviewData.repositoryItem.copy(id = it)
                )
            }
        }
    }

    override val values: Sequence<PageState<List<RepositoryItem>>>
        get() = sequenceOf(
            PageState.Empty(),
            PageState.Error(message = "error"),
            PageState.Loading(),
            PageState.Success(data = emptyList()),
            PageState.Success(data = getListItems())
        )
}