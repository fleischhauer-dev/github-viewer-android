package de.fhe.wla_app.view.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.fhe.wla_app.R
import de.fhe.wla_app.storage.models.search.RepositoryItem
import de.fhe.wla_app.utils.HelperFunctions.HeightSpacer
import de.fhe.wla_app.utils.HelperFunctions.WidthSpacer
import de.fhe.wla_app.utils.PreviewData
import de.fhe.wla_app.utils.formatGitHubResponseDate
import de.fhe.wla_app.view.LocalAnimatedVisibilityScope
import de.fhe.wla_app.view.LocalSharedTransitionScope
import de.fhe.wla_app.view.model.SharedRepoImageData
import de.fhe.wla_app.view.utils.SharedRepoImageBox

@Composable
fun RepositoryListItem(
    repository: RepositoryItem,
    onItemClick: () -> Unit,
    onThumbnailClick: () -> Unit,
    sharedRepoImageData: SharedRepoImageData,
    lastDetailRepoImageData: SharedRepoImageData,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onItemClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .background(Color(0xff34384b))
                .border(
                    border = BorderStroke(1.dp, Color(0xff565656)),
                    shape = RoundedCornerShape(4.dp)
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SharedRepoImageBox(
                sharedRepoImageData = sharedRepoImageData,
                lastDetailRepoImageData = lastDetailRepoImageData,
                imageSize = 48.dp,
                clipShape = CircleShape,
                onImageClick = onThumbnailClick,
                modifier = Modifier
            )

            WidthSpacer(width = 16.dp)

            RepositoryDetails(
                repository = repository,
                modifier = Modifier.weight(1f)
            )
        }
    }
}



@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
@Preview(showBackground = true)
fun RepositoryListItemPreview() {
    val sharedRepoImageData = SharedRepoImageData()

    SharedTransitionLayout {
        AnimatedVisibility(visible = true) {
            CompositionLocalProvider(
                LocalSharedTransitionScope provides this@SharedTransitionLayout,
                LocalAnimatedVisibilityScope provides this
            ) {
                RepositoryListItem(
                    repository = PreviewData.repositoryItem,
                    onItemClick = { },
                    onThumbnailClick = { },
                    sharedRepoImageData = sharedRepoImageData,
                    lastDetailRepoImageData = sharedRepoImageData
                )
            }
        }
    }
}

/*
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun RepositoryListItemOld(
    repository: RepositoryItem,
    onItemClick: () -> Unit,
    onThumbnailClick: () -> Unit,
    sharedRepoImageData: SharedRepoImageData,
    lastDetailRepoImageData: SharedRepoImageData,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable(onClick = onItemClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .background(Color(0xff34384b))
                .border(
                    border = BorderStroke(1.dp, Color(0xff565656)),
                    shape = RoundedCornerShape(4.dp)
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val imageSize = 48.dp

            SharedRepoImageBox(
                sharedRepoImageData = sharedRepoImageData,
                lastDetailRepoImageData = lastDetailRepoImageData,
                imageSize = imageSize,
                clipShape = CircleShape,
                onImageClick = onThumbnailClick
            )

            WidthSpacer(width = 16.dp)

            Column(
                modifier = Modifier
                    .weight(1f)
            ) {
                // Repository Name
                Text(
                    text = repository.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )

                Text(
                    text = "@${repository.owner.name}",
                    fontSize = 14.sp,
                    color = Color(0xffa7a7a7)
                )

                HeightSpacer(height = 8.dp)

                Text(
                    text = repository.description ?: "",
                    fontSize = 14.sp,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                )

                HeightSpacer(height = 8.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.StarBorder,
                                modifier = Modifier
                                    .size(16.dp),
                                tint = Color(0xfff2f2f7),
                                contentDescription = null
                            )

                            WidthSpacer(width = 4.dp)

                            Text(
                                text = repository.stargazers_count.toString(),
                                fontSize = 12.sp,
                                color = Color.White
                            )
                        }

                        WidthSpacer(width = 8.dp)

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_git_fork),
                                modifier = Modifier
                                    .size(16.dp),
                                tint = Color(0xfff2f2f7),
                                contentDescription = null
                            )

                            WidthSpacer(width = 4.dp)

                            Text(
                                text = repository.forks_count.toString(),
                                fontSize = 12.sp,
                                color = Color.White
                            )
                        }
                    }

                    Text(
                        text = "Updated: ${repository.updated_at.formatGitHubResponseDate()}",
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}
 */
