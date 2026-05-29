package de.fhe.wla_app.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.navigation.NavDestination
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

object HelperFunctions {
    fun openUrlInBrowser(context: Context, url: String) {
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))

        try {
            context.startActivity(webIntent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "No application can handle this action.", Toast.LENGTH_SHORT)
                .show()
        }
    }

    @Composable
    fun HeightSpacer(height: Dp) {
        Spacer(modifier = Modifier.height(height))
    }

    @Composable
    fun WidthSpacer(width: Dp) {
        Spacer(modifier = Modifier.width(width))
    }

    fun getPreviewNavDestination(navRouteName: String): NavDestination {
        return NavDestination("dummy_route").apply {
            route = navRouteName
        }
    }
}