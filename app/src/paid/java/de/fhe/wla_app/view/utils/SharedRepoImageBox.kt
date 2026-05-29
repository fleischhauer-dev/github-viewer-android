package de.fhe.wla_app.view.utils

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import de.fhe.wla_app.R
import de.fhe.wla_app.view.LocalAnimatedVisibilityScope
import de.fhe.wla_app.view.LocalSharedTransitionScope
import de.fhe.wla_app.view.model.SharedRepoImageData

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedRepoImageBox(
    sharedRepoImageData: SharedRepoImageData,
    lastDetailRepoImageData: SharedRepoImageData,
    modifier: Modifier = Modifier,
    imageSize: Dp = 100.dp,
    clipShape: Shape = CircleShape,
    onImageClick: () -> Unit = {},
    sparklePadding: Dp = 15.dp,
    animationDurationMillis: Int = 1000
) {
    val context = LocalContext.current
    val transitionScope = LocalSharedTransitionScope.current!!
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current!!
    val isPreview = LocalInspectionMode.current

    // is required, cause seemingly no preview due to with(transitionScope)
    if (isPreview) {
        PreviewImageBox(modifier, imageSize, clipShape)
    } else {
        DisplayTransitionImageBox(
            sharedRepoImageData = sharedRepoImageData,
            lastDetailRepoImageData = lastDetailRepoImageData,
            modifier = modifier,
            imageSize = imageSize,
            clipShape = clipShape,
            onImageClick = onImageClick,
            sparklePadding = sparklePadding,
            animationDurationMillis = animationDurationMillis,
            context = context,
            transitionScope = transitionScope,
            animatedVisibilityScope = animatedVisibilityScope
        )
    }
}

@Composable
private fun PreviewImageBox(
    modifier: Modifier,
    imageSize: Dp,
    clipShape: Shape
) {
    Box(
        modifier = modifier.size(imageSize),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.image_placeholder),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .clip(clipShape)
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun DisplayTransitionImageBox(
    sharedRepoImageData: SharedRepoImageData,
    lastDetailRepoImageData: SharedRepoImageData,
    modifier: Modifier,
    imageSize: Dp,
    clipShape: Shape,
    onImageClick: () -> Unit,
    sparklePadding: Dp,
    animationDurationMillis: Int,
    context: Context,
    transitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    with(transitionScope) {
        val currentImageUrl = sharedRepoImageData.currentImageUrl
        val itemIndex = sharedRepoImageData.itemIndex

        Box(
            modifier = modifier
                .sharedBounds(
                    sharedContentState = rememberSharedContentState(key = "$currentImageUrl/$itemIndex/box"),
                    animatedVisibilityScope = animatedVisibilityScope,
                    boundsTransform = { _, _ ->
                        tween(durationMillis = animationDurationMillis)
                    }
                )
                .size(imageSize),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(currentImageUrl)
                    .crossfade(true)
                    .allowHardware(false)
                    .placeholderMemoryCacheKey("$currentImageUrl/$itemIndex/image")
                    .memoryCacheKey("$currentImageUrl/$itemIndex/image")
                    .error(R.drawable.ic_error)
                    .build(),
                contentDescription = null,
                modifier = Modifier
                    .clickable(onClick = onImageClick)
                    .fillMaxSize()
                    .clip(clipShape)
                    .sharedElement(
                        state = rememberSharedContentState(key = "$currentImageUrl/$itemIndex/image"),
                        animatedVisibilityScope = animatedVisibilityScope,
                        boundsTransform = { _, _ ->
                            tween(durationMillis = animationDurationMillis)
                        },
                        clipInOverlayDuringTransition = OverlayClip(CircleShape),
                        placeHolderSize = SharedTransitionScope.PlaceHolderSize.animatedSize
                    )
            )

            if (transitionScope.isTransitionActive && lastDetailRepoImageData == sharedRepoImageData) {
                SparkleEffect(
                    modifier = Modifier
                        .sharedBounds(
                            sharedContentState = rememberSharedContentState(key = "$currentImageUrl/$itemIndex/sparkle"),
                            animatedVisibilityScope = animatedVisibilityScope,
                            boundsTransform = { _, _ ->
                                tween(durationMillis = animationDurationMillis)
                            }
                        )
                        .size(imageSize)
                        .padding(sparklePadding)
                )
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
@Preview(showBackground = true)
fun SharedRepoImageBoxPreview() {
    SharedTransitionLayout {
        AnimatedVisibility(visible = true) {
            CompositionLocalProvider(
                LocalSharedTransitionScope provides this@SharedTransitionLayout,
                LocalAnimatedVisibilityScope provides this
            ) {
                SharedRepoImageBox(SharedRepoImageData(), SharedRepoImageData())
            }
        }
    }
}