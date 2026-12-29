package com.nexus.ai.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val NexusDarkBg = Color(0xFF04060D)
val NexusCardBg = Color(0xFF0B1120)
val NexusNeonBlue = Color(0xFF00E5FF)
val NexusNeonPurple = Color(0xFFB537F2)
val NexusNeonPink = Color(0xFFFF2A85)
val NexusNeonCyan = Color(0xFF18FFFF)

private val DarkScheme = darkColorScheme(
    primary = NexusNeonBlue,
    secondary = NexusNeonPurple,
    tertiary = NexusNeonPink,
    background = NexusDarkBg,
    surface = NexusCardBg,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = Color(0xFFF0F7FF),
    onSurface = Color(0xFFF0F7FF)
)

@Composable
fun NexusAITheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkScheme, content = content)
}

@Composable
fun NeonBackdrop(modifier: Modifier = Modifier) {
    val tr = rememberInfiniteTransition(label = "neon_backdrop")
    val shift by tr.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(7000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "shift"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = NexusDarkBg)
        val w = size.width
        val h = size.height

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NexusNeonBlue.copy(alpha = 0.24f),
                    NexusNeonPurple.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = Offset(w * (0.18f + shift * 0.14f), h * 0.16f),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(w * (0.18f + shift * 0.14f), h * 0.16f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NexusNeonPink.copy(alpha = 0.18f),
                    NexusNeonPurple.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = Offset(w * (0.85f - shift * 0.12f), h * 0.76f),
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = Offset(w * (0.85f - shift * 0.12f), h * 0.76f)
        )
    }
}

@Composable
fun Modifier.neonGlassCard(
    cornerRadius: Dp = 20.dp,
    borderColor: Color = NexusNeonBlue.copy(alpha = 0.55f)
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .clip(shape)
        .background(
            Brush.linearGradient(
                listOf(
                    NexusCardBg.copy(alpha = 0.94f),
                    Color(0xFF131B33).copy(alpha = 0.92f)
                )
            )
        )
        .border(1.3.dp, borderColor, shape)
}

@Composable
fun AnimatedCoreOrb(size: Dp = 96.dp, active: Boolean = false) {
    val tr = rememberInfiniteTransition(label = "orb")
    val scale by tr.animateFloat(
        initialValue = 0.82f,
        targetValue = if (active) 1.0f else 0.92f,
        animationSpec = infiniteRepeatable(
            tween(if (active) 580 else 1450, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "scale"
    )
    val angle by tr.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(if (active) 1800 else 5800, easing = LinearEasing)
        ),
        label = "angle"
    )
    Canvas(modifier = Modifier.size(size)) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val r = (this.size.minDimension / 2f) * scale

        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    NexusNeonCyan.copy(alpha = 0.95f),
                    NexusNeonBlue.copy(alpha = 0.65f),
                    NexusNeonPurple.copy(alpha = 0.35f),
                    Color.Transparent
                ),
                center = c,
                radius = r * 1.15f
            ),
            radius = r * 1.15f,
            center = c
        )
        drawArc(
            brush = Brush.sweepGradient(listOf(NexusNeonBlue, NexusNeonPink, NexusNeonBlue)),
            startAngle = angle,
            sweepAngle = 240f,
            useCenter = false,
            style = Stroke(width = 6f)
        )
        drawArc(
            brush = Brush.sweepGradient(listOf(NexusNeonPurple, NexusNeonCyan, NexusNeonPurple)),
            startAngle = -angle * 1.25f,
            sweepAngle = 185f,
            useCenter = false,
            style = Stroke(width = 4f)
        )
    }
}
