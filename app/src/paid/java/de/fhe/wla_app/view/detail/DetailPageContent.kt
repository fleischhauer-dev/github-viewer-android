package de.fhe.wla_app.view.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.fhe.wla_app.R
import de.fhe.wla_app.storage.models.detail.RepositoryResponse
import de.fhe.wla_app.utils.HelperFunctions.WidthSpacer
import de.fhe.wla_app.utils.HelperFunctions.openUrlInBrowser
import de.fhe.wla_app.utils.enums.PageState
import de.fhe.wla_app.utils.PaidPreviewData
import de.fhe.wla_app.utils.formatGitHubResponseDate
import de.fhe.wla_app.view.LocalAnimatedVisibilityScope
import de.fhe.wla_app.view.LocalSharedTransitionScope
import de.fhe.wla_app.view.detail.detailcontent.AboutSection
import de.fhe.wla_app.view.detail.detailcontent.HeaderSection
import de.fhe.wla_app.view.detail.detailcontent.OwnerCard
import de.fhe.wla_app.view.model.DetailUiState
import de.fhe.wla_app.view.model.SharedRepoImageData
import de.fhe.wla_app.view.utils.ZebraKeyValueTable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPageContent(
    detailUiState: DetailUiState,
    currentRepoImageData: SharedRepoImageData,
    repoImageSize: Dp,
    scrollBehavior: TopAppBarScrollBehavior,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val repositoryState = detailUiState.repository
    val commonPaddingValue = 16.dp

    LazyColumn(
        modifier = modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .testTag(context.getString(R.string.test_tag_detail_content))
            .padding(commonPaddingValue),
        verticalArrangement = Arrangement.spacedBy(commonPaddingValue)
    ) {
        item {
            HeaderSection(
                detailUiState = detailUiState,
                currentRepoImageData = currentRepoImageData,
                repoImageSize = repoImageSize,
            )
        }
        item { AboutSection(repositoryState = repositoryState) }
        item { InfoTable(repositoryState = repositoryState) }
        item {
            OpenProjectButton(
                repoUrl = repositoryState.repoUrl,
                modifier = Modifier.fillParentMaxWidth()
            )
        }
        item { OwnerCard(repositoryOwnerState = detailUiState.repositoryOwner,) }
    }
}

@Composable
fun InfoTable(
    repositoryState: RepositoryResponse,
    modifier: Modifier = Modifier
) {
    val zebraTableRowColors = listOf(Color(0xff3F3F6C), Color(0xff2c2c4c))
    val infoTableItems = listOf(
        "Created:" to repositoryState.createdAt.formatGitHubResponseDate(),
        "Last Updated:" to repositoryState.updatedAt.formatGitHubResponseDate(),
        "Language:" to (repositoryState.language ?: "Not specified"),
        "Size:" to "${repositoryState.size} KB",
        "Watchers:" to "${repositoryState.watchersCount}",
        "Open Issues:" to "${repositoryState.openIssuesCount}",
        "Default Branch:" to repositoryState.defaultBranch,
        "Visibility:" to repositoryState.visibility
    )

    ZebraKeyValueTable(
        zebraRowColors = zebraTableRowColors,
        items = infoTableItems,
        textColor = Color.White,
        columnModifier = modifier
    )
}


@Composable
fun OpenProjectButton(repoUrl: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val buttonShape = RoundedCornerShape(8.dp)

    Button(
        onClick = { openUrlInBrowser(context = context, url = repoUrl) },
        shape = buttonShape,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xffe6e6e6))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_github),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = Color(0xff1d1d1d)
            )
            WidthSpacer(width = 8.dp)
            Text(
                text = "Open project in browser",
                fontSize = 16.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
@Preview(showBackground = true)
fun DetailPageContentPreview() {
    val isRepositoryOwnerHireable = true
    val state = PageState.Success(
        DetailUiState(
            repository = PaidPreviewData.repositoryResponse,
            repositoryOwner = PaidPreviewData.getRepositoryOwnerResponse(
                isRepositoryOwnerHireable
            )
        )
    )
    val currentRepoImageData = SharedRepoImageData()

    SharedTransitionLayout {
        AnimatedVisibility(visible = true) {
            CompositionLocalProvider(
                LocalSharedTransitionScope provides this@SharedTransitionLayout,
                LocalAnimatedVisibilityScope provides this
            ) {
                DetailPage(
                    detailRepoUiState = state,
                    currentRepoImageData = currentRepoImageData,
                    onNavigateUp = {},
                    modifier = Modifier
                )
            }
        }
    }
}
