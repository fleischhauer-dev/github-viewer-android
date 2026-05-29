package de.fhe.wla_app.view.utils

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun SparkleEffect(modifier: Modifier = Modifier) {
    val sparkleCount = 8
    val sparkles = remember { List(sparkleCount) { SparkleData() } }

    LaunchedEffect(Unit) {
        sparkles.forEach { sparkle ->
            launch {
                while (true) {
                    // Randomisierte Startzeit für jede Sparkle-Animation
                    delay((0..800).random().toLong())
                    sparkle.animate()
                }
            }
        }
    }

    // Canvas für die Glitzerpartikel
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // Zeichne die goldenen Sparkles
        sparkles.forEach { sparkle ->
            val offsetX = sparkle.offsetX * width
            val offsetY = sparkle.offsetY * height
            drawCircle(
                color = Color(0xFFFFD700).copy(alpha = sparkle.alpha.value),
                radius = sparkle.radius.value * 6f,
                center = Offset(offsetX, offsetY)
            )
        }
    }
}

// Sparkle Datenklasse, die Position und Animation steuert
class SparkleData {
    var offsetX = Random.nextFloat() // X Position (random)
    var offsetY = Random.nextFloat() // Y Position (random)
    var radius = Animatable(0f) // Initiale Größe
    var alpha = Animatable(0f) // Initiale Transparenz

    // Animation für Sparkle-Effekte
    suspend fun animate() {
        // Sparkle wird größer und transparenter
        radius.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 100)
        )
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 100)
        )

        // Sparkle verblasst und wird kleiner
        alpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 100)
        )
        radius.snapTo(0f)

        // Neue Position nach Ende der Animation
        offsetX = Random.nextFloat()
        offsetY = Random.nextFloat()
    }
}

