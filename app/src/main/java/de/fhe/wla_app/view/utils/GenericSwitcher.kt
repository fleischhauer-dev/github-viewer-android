package de.fhe.wla_app.view.utils

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.ui.tooling.preview.Preview
import de.fhe.wla_app.utils.enums.SortOrder

@Composable
fun GenericSwitcher(
    isSelected: Boolean = false,
    size: Dp = 150.dp,
    iconSize: Dp = size / 3,
    padding: Dp = 10.dp,
    borderWidth: Dp = 1.dp,
    parentShape: Shape = CircleShape,
    toggleShape: Shape = CircleShape,
    animationSpec: AnimationSpec<Dp> = tween(durationMillis = 300),
    onClick: () -> Unit,
    contentA: @Composable () -> Unit,
    contentB: @Composable () -> Unit,
    modifier: Modifier
) {
    val offset by animateDpAsState(
        targetValue = if (isSelected) 0.dp else size,
        animationSpec = animationSpec, label = ""
    )

    Box(
        modifier = modifier
            .width(size * 2)
            .height(size)
            .clip(shape = parentShape)
            .clickable { onClick() }
            .background(MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .offset(x = offset)
                .padding(all = padding / 3f)
                .clip(shape = toggleShape)
                .background(MaterialTheme.colorScheme.primary)
        ) {}

        Row(
            modifier = Modifier
                .border(
                    border = BorderStroke(
                        width = borderWidth,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    shape = parentShape
                )
        ) {
            Box(
                modifier = Modifier.size(size),
                contentAlignment = Alignment.Center
            ) {
                contentA()
            }
            
            Box(
                modifier = Modifier.size(size),
                contentAlignment = Alignment.Center
            ) {
                contentB()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GenericSwitcherPreview() {
    GenericSwitcher(
        onClick = {  },
        contentA = {
            Text(
                text = SortOrder.DESC.toString(),
                color = MaterialTheme.colorScheme.secondaryContainer
            )
                   },
        contentB = {
            Text(
                text = SortOrder.ASC.toString(),
                color = MaterialTheme.colorScheme.primary
            )
        },
        modifier = Modifier
    )
}


