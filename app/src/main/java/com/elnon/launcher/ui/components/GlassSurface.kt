package com.elnon.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.elnon.launcher.ui.theme.LocalIosPalette

/**
 * Lightweight frosted iOS 18 glass surface tuned for 120Hz performance on Redmi A5.
 * Uses layered translucent fills + top-specular hairline border instead of expensive per-frame GPU blur.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    tintOverride: Color? = null,
    borderAlpha: Float = 0.28f,
    lowRamMode: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalIosPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    val baseFill = tintOverride ?: palette.glassSurface

    val borderBrush = if (lowRamMode) {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = borderAlpha), Color.White.copy(alpha = borderAlpha)))
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = borderAlpha * 1.35f),
                Color.White.copy(alpha = borderAlpha * 0.45f)
            )
        )
    }

    val fillModifier = if (lowRamMode) {
        Modifier.background(baseFill, shape)
    } else {
        Modifier.background(
            Brush.verticalGradient(
                listOf(
                    baseFill.copy(alpha = (baseFill.alpha + 0.08f).coerceAtMost(0.95f)),
                    baseFill
                )
            ),
            shape
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .then(fillModifier)
            .border(0.75.dp, borderBrush, shape),
        content = content
    )
}
