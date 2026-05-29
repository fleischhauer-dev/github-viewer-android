package de.fhe.wla_app.view.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import de.fhe.wla_app.utils.linearGradient
import de.fhe.wla_app.view.search.SearchHeaderPreview

@Composable
fun AppBarBackground(
    appBar: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xff225691),
            Color(0xff060f45)
        ),
        angleInDegrees = 270f
    )

    Box(
        modifier = modifier
            .background(gradient)
    ) {
        appBar()
    }
}

@Composable
@Preview
fun AppBarBackgroundPreview() {
    AppBarBackground(appBar = {
        SearchHeaderPreview()
    })
}