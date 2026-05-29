package de.fhe.wla_app.view.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.fhe.wla_app.R
import de.fhe.wla_app.utils.enums.PageState
import de.fhe.wla_app.utils.PaidPreviewData
import de.fhe.wla_app.utils.navigation.NavRoute
import de.fhe.wla_app.view.LocalAnimatedVisibilityScope
import de.fhe.wla_app.view.LocalSharedTransitionScope
import de.fhe.wla_app.view.model.DetailUiState
import de.fhe.wla_app.view.model.SharedRepoImageData
import de.fhe.wla_app.view.utils.AppBarBackground
import de.fhe.wla_app.view.utils.FlexibleTopBar
import de.fhe.wla_app.view.utils.IconTextDisplay
import de.fhe.wla_app.view.utils.SharedRepoImageBox

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPage(
    detailRepoUiState: PageState<DetailUiState>,
    currentRepoImageData: SharedRepoImageData,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val repoImageSize = 158.dp
    val exitScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            FlexibleTopBar(
                scrollBehavior = exitScrollBehavior
            ) {
                DetailPageTopBar(
                    navigateUp = onNavigateUp
                )
            }
        },
        modifier = modifier,
    ) { innerPadding ->
        DetailPageBackground(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xff2c2c4c))
                .padding(innerPadding),
            content = {
                when (detailRepoUiState) {
                    is PageState.Loading -> {
                        DetailPageLoadingContent(
                            repoImageSize = repoImageSize,
                            currentRepoImageData = currentRepoImageData
                        )
                    }

                    is PageState.Success -> {
                        DetailPageContent(
                            detailUiState = detailRepoUiState.data!!,
                            currentRepoImageData = currentRepoImageData,
                            repoImageSize = repoImageSize,
                            scrollBehavior = exitScrollBehavior,
                            modifier = modifier
                        )
                    }

                    else -> {
                        IconTextDisplay(
                            icon = Icons.Default.Clear,
                            text = detailRepoUiState.message!!,
                            textStyle = MaterialTheme.typography.titleLarge.copy(
                                color = Color.Gray,
                                fontWeight = FontWeight.Bold
                            ),
                            iconTint = Color.Gray
                        )
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPageTopBar(
    navigateUp: () -> Unit,
) {
    val contentColor = Color.White

    AppBarBackground(appBar = {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = stringResource(NavRoute.DETAIL_REPO.title),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            colors = TopAppBarDefaults.mediumTopAppBarColors(
                containerColor = Color.Transparent,
                navigationIconContentColor = contentColor,
                titleContentColor = contentColor,
                scrolledContainerColor = Color.Transparent
            ),
            navigationIcon = {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null
                    )
                }
            },
        )
    })
}

@Composable
fun DetailPageBackground(
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
    ) {
        Image(
            painter = painterResource(id = R.drawable.detail_header_background),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopCenter)
        )

        content()
    }
}

@Composable
fun DetailPageLoadingContent(
    repoImageSize: Dp,
    currentRepoImageData: SharedRepoImageData,
) {
    Box(
        modifier = Modifier
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.TopCenter)
        ) {
            Box(
                modifier = Modifier
                    .size(repoImageSize),
                contentAlignment = Alignment.Center
            ) {
                SharedRepoImageBox(
                    sharedRepoImageData = currentRepoImageData,
                    lastDetailRepoImageData = currentRepoImageData,
                    imageSize = repoImageSize,
                    clipShape = CircleShape,
                )
            }
        }

        CircularProgressIndicator(
            modifier = Modifier
                .size(150.dp)
                .align(Alignment.Center)
        )

    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
@Preview(showBackground = true)
fun DetailPagePreview(
    @PreviewParameter(DetailPagePreviewProvider::class) state: PageState<DetailUiState>
) {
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

private class DetailPagePreviewProvider : PreviewParameterProvider<PageState<DetailUiState>> {
    private val isRepositoryOwnerHireable = true

    override val values: Sequence<PageState<DetailUiState>>
        get() = sequenceOf(
            PageState.Loading(),
            PageState.Error(message = "error"),
            PageState.Success(
                DetailUiState(
                    repository = PaidPreviewData.repositoryResponse,
                    repositoryOwner = PaidPreviewData.getRepositoryOwnerResponse(
                        isRepositoryOwnerHireable
                    )
                )
            )
        )
}




