package com.sahilos.recall.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
private fun DoodleCanvas(
    modifier: Modifier = Modifier,
    draw: androidx.compose.ui.graphics.drawscope.DrawScope.(Color) -> Unit
) {
    val ink = LocalContentColor.current
    Canvas(modifier = modifier.size(28.dp)) { draw(ink) }
}

@Composable
fun DoodleHomeIcon(modifier: Modifier = Modifier) {
    DoodleCanvas(modifier) { ink ->
        val s = Stroke(width = 5f)
        drawPath(Path().apply {
            moveTo(size.width * 0.12f, size.height * 0.55f)
            lineTo(size.width * 0.5f, size.height * 0.12f)
            lineTo(size.width * 0.88f, size.height * 0.55f)
        }, ink, style = s)
        drawRect(ink, Offset(size.width * 0.25f, size.height * 0.52f),
            size * 0.5f, style = s)
        drawCircle(ink, radius = 6f,
            center = Offset(size.width * 0.5f, size.height * 0.68f), style = s)
    }
}

@Composable
fun DoodleTasksIcon(modifier: Modifier = Modifier) {
    DoodleCanvas(modifier) { ink ->
        val s = Stroke(width = 5f)
        drawRect(ink, Offset(size.width * 0.15f, size.height * 0.1f),
            size * 0.55f, style = s)
        for (i in 0..2) {
            val y = size.height * (0.32f + i * 0.22f)
            drawLine(ink, Offset(size.width * 0.28f, y),
                Offset(size.width * 0.62f, y), strokeWidth = 5f)
        }
        drawPath(Path().apply {
            moveTo(size.width * 0.68f, size.height * 0.62f)
            lineTo(size.width * 0.82f, size.height * 0.88f)
            lineTo(size.width * 0.98f, size.height * 0.55f)
        }, ink, style = s)
    }
}

@Composable
fun DoodleBrainIcon(modifier: Modifier = Modifier) {
    DoodleCanvas(modifier) { ink ->
        val s = Stroke(width = 5f)
        drawCircle(ink, radius = size.width * 0.32f,
            center = Offset(size.width * 0.48f, size.height * 0.58f), style = s)
        drawPath(Path().apply {
            moveTo(size.width * 0.28f, size.height * 0.45f)
            quadraticTo(size.width * 0.5f, size.height * 0.85f,
                size.width * 0.72f, size.height * 0.45f)
        }, ink, style = s)
        drawLine(ink, Offset(size.width * 0.5f, size.height * 0.22f),
            Offset(size.width * 0.5f, size.height * 0.08f), strokeWidth = 5f)
        drawCircle(ink, radius = 5f,
            center = Offset(size.width * 0.5f, size.height * 0.05f), style = s)
    }
}

@Composable
fun DoodleBrainIcon(modifier: Modifier = Modifier) {
    DoodleCanvas(modifier) { ink ->
        val s = Stroke(width = 5f)
        drawCircle(ink, radius = size.width * 0.32f,
            center = Offset(size.width * 0.48f, size.height * 0.58f), style = s)
        drawPath(Path().apply {
            moveTo(size.width * 0.28f, size.height * 0.45f)
            quadraticTo(size.width * 0.5f, size.height * 0.85f,
                size.width * 0.72f, size.height * 0.45f)
        }, ink, style = s)
        drawLine(ink, Offset(size.width * 0.5f, size.height * 0.22f),
            Offset(size.width * 0.5f, size.height * 0.08f), strokeWidth = 5f)
        drawCircle(ink, radius = 5f,
            center = Offset(size.width * 0.5f, size.height * 0.05f), style = s)
    }
}
