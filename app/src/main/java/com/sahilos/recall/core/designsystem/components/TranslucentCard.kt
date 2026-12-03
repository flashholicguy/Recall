package com.sahilos.recall.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun TranslucentCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    contentPadding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            scheme.outlineVariant.copy(alpha = 0.55f),
            scheme.outlineVariant.copy(alpha = 0.18f)
        )
    )

    Surface(
        modifier = modifier,
        shape = shape,
        color = scheme.surfaceContainerHigh.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, borderBrush)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            scheme.primary.copy(alpha = 0.05f),
                            scheme.surfaceContainer.copy(alpha = 0.02f)
                        )
                    )
                )
                .padding(contentPadding),
            content = content
        )
    }
}
