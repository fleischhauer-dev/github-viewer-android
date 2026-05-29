package de.fhe.wla_app.view.detail.detailcontent

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.fhe.wla_app.R
import de.fhe.wla_app.utils.HelperFunctions.HeightSpacer
import de.fhe.wla_app.utils.HelperFunctions.WidthSpacer
import de.fhe.wla_app.utils.HelperFunctions.openUrlInBrowser
import de.fhe.wla_app.utils.PaidPreviewData
import de.fhe.wla_app.view.LocalAnimatedVisibilityScope
import de.fhe.wla_app.view.LocalSharedTransitionScope
import de.fhe.wla_app.view.detail.DetailPageBackground
import de.fhe.wla_app.view.model.DetailUiState
import de.fhe.wla_app.view.model.SharedRepoImageData
import de.fhe.wla_app.view.utils.SharedRepoImageBox

@Composable
fun HeaderSection(
    detailUiState: DetailUiState,
    currentRepoImageData: SharedRepoImageData,
    repoImageSize: Dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
    ) {
        RepoImageWithBorder(
            currentRepoImageData = currentRepoImageData,
            imageSize = repoImageSize
        )

        WidthSpacer(width = 8.dp)

        Column(
            verticalArrangement = Arrangement.Bottom,
            modifier = Modifier
                .height(repoImageSize)
                .weight(1f)
        ) {
            RepoStats(detailUiState)

            HeightSpacer(height = (22 * 0.75f).dp)
            HeightSpacer(height = 22.dp)

            RepoName(detailUiState)
        }
    }
}

@Composable
fun RepoImageWithBorder(
    currentRepoImageData: SharedRepoImageData,
    imageSize: Dp,
) {
    val imageBorderLinearGradient = Brush.linearGradient(
        colorStops = arrayOf(
            0.0f to Color(0xffa8e0f6),
            0.73f to Color(0xff1d4a71),
            1.0f to Color(0xff8d1f86)
        )
    )

    Box(
        modifier = Modifier
            .size(imageSize),
        contentAlignment = Alignment.Center
    ) {
        SharedRepoImageBox(
            sharedRepoImageData = currentRepoImageData,
            lastDetailRepoImageData = currentRepoImageData,
            imageSize = imageSize,
            clipShape = CircleShape,
            modifier = Modifier
                .border(
                    width = 4.dp,
                    brush = imageBorderLinearGradient,
                    shape = CircleShape
                )
                .clickable(enabled = false, onClick = {})
        )
    }
}

@Composable
fun RepoStats(detailUiState: DetailUiState) {
    val iconSize = 16.dp
    val iconColor = Color.White

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        RepoStat(
            count = detailUiState.repository.stargazersCount.toString(),
            label = "Stars",
            contentColor = iconColor,
            icon = {
                Icon(
                    imageVector = Icons.Default.StarBorder,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier
                        .size(iconSize)
                )
            }
        )

        WidthSpacer(width = 16.dp)

        RepoStat(
            count = detailUiState.repository.forksCount.toString(),
            label = "Forks",
            contentColor = iconColor,
            icon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_git_fork),
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier
                        .size(iconSize)
                )
            }
        )
    }
}

@Composable
fun RepoStat(
    count: String,
    label: String,
    contentColor: Color,
    icon: @Composable () -> Unit
) {
    Column {
        Text(
            text = count,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = contentColor,
        )

        HeightSpacer(height = 4.dp)

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()

            WidthSpacer(width = 4.dp)

            Text(
                text = label,
                fontSize = 14.sp,
                color = contentColor,
            )
        }
    }
}

@Composable
fun RepoName(detailUiState: DetailUiState) {
    Text(
        text = detailUiState.repository.name,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .fillMaxWidth()
    )

    Text(
        text = "@${detailUiState.repositoryOwner.login}",
        fontSize = 14.sp,
        color = Color(0xffa7a7a7),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .fillMaxWidth()
    )
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
@Preview(
    showBackground = true,
    backgroundColor = 0xff2c2c4c
)
fun HeaderSectionPreview() {
    val repoImageSize = 158.dp
    val repositoryOwnerIsHireable = true
    val detailUiState = DetailUiState(
        repository = PaidPreviewData.repositoryResponse,
        repositoryOwner = PaidPreviewData.getRepositoryOwnerResponse(repositoryOwnerIsHireable)
    )

    SharedTransitionLayout {
        AnimatedVisibility(visible = true) {
            CompositionLocalProvider(
                LocalSharedTransitionScope provides this@SharedTransitionLayout,
                LocalAnimatedVisibilityScope provides this
            ) {
                DetailPageBackground(
                    content = {
                        HeaderSection(
                            detailUiState = detailUiState,
                            currentRepoImageData = SharedRepoImageData(),
                            repoImageSize = repoImageSize,
                            modifier = Modifier
                                .padding(16.dp)
                        )
                    }
                )
            }
        }
    }
}