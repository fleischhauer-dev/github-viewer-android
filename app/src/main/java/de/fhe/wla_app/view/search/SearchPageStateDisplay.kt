package de.fhe.wla_app.view.search

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import de.fhe.wla_app.storage.models.search.RepositoryItem
import de.fhe.wla_app.utils.enums.PageState
import de.fhe.wla_app.view.previewstateprovider.RepositoriesPreviewStateProvider
import de.fhe.wla_app.view.utils.IconTextDisplay

@Composable
fun SearchPageStateDisplay(
    repositoriesPageState: PageState<List<RepositoryItem>>,
    onErrorToast: (String) -> Unit,
    expandHeader: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        when (repositoriesPageState) {
            is PageState.Empty -> {
                IconTextDisplay(icon = Icons.Default.Search, text = "")
            }

            is PageState.Error -> {
                IconTextDisplay(
                    icon = Icons.Default.Clear,
                    text = "An error occurred",
                    textStyle = MaterialTheme.typography.titleLarge.copy(
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                )
                onErrorToast(repositoriesPageState.message!!)
                expandHeader()
            }

            is PageState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(150.dp)
                )
            }

            is PageState.Success -> Unit
        }
    }
}

@Composable
@Preview(
    showBackground = true
)
fun SearchPageStateDisplay(
    @PreviewParameter(RepositoriesPreviewStateProvider::class) state: PageState<List<RepositoryItem>>
) {
    SearchPageStateDisplay(
        repositoriesPageState = state,
        onErrorToast = {},
        expandHeader = {},
        modifier = Modifier
            .fillMaxSize()
    )
}