package com.elnon.launcher.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class Glyph {
    SEARCH, WIFI, BLUETOOTH, AIRPLANE, CELLULAR, FLASHLIGHT,
    BRIGHTNESS, VOLUME, VOLUME_MUTE, ROTATE, LOCK, CAMERA,
    CALC, CLOCK, BATTERY, MOON, CLOSE, PLUS, MINUS, CHEVRON_RIGHT,
    CHEVRON_DOWN, CHECK, GEAR, TRASH, INFO, EYE_OFF, FOLDER,
    GRID, WALLPAPER, GLOBE, SPARKLES, PIN, PLAY, PAUSE, HOME, SLIDERS
}

@Composable
fun IosGlyph(
    glyph: Glyph,
    color: Color,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = (w * 0.095f).coerceAtLeast(1.4f)
        val stroke = Stroke(width = sw, cap = StrokeCap.Round)

        when (glyph) {
            Glyph.SEARCH -> {
                drawCircle(color, w * 0.28f, Offset(w * 0.43f, h * 0.43f), style = stroke)
                drawLine(color, Offset(w * 0.64f, h * 0.64f), Offset(w * 0.84f, h * 0.84f), sw, StrokeCap.Round)
            }
            Glyph.WIFI -> {
                drawArc(color, 218f, 104f, false, Offset(w * 0.06f, h * 0.20f), Size(w * 0.88f, h * 0.82f), style = stroke)
                drawArc(color, 222f, 96f, false, Offset(w * 0.21f, h * 0.37f), Size(w * 0.58f, h * 0.52f), style = stroke)
                drawArc(color, 226f, 88f, false, Offset(w * 0.35f, h * 0.54f), Size(w * 0.30f, h * 0.28f), style = stroke)
                drawCircle(color, w * 0.075f, Offset(w * 0.50f, h * 0.77f))
            }
            Glyph.BLUETOOTH -> {
                val p = Path().apply {
                    moveTo(w * 0.32f, h * 0.32f)
                    lineTo(w * 0.68f, h * 0.68f)
                    lineTo(w * 0.50f, h * 0.86f)
                    lineTo(w * 0.50f, h * 0.14f)
                    lineTo(w * 0.68f, h * 0.32f)
                    lineTo(w * 0.32f, h * 0.68f)
                }
                drawPath(p, color, style = stroke)
            }
            Glyph.AIRPLANE -> {
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.12f)
                    lineTo(w * 0.56f, h * 0.42f)
                    lineTo(w * 0.88f, h * 0.58f)
                    lineTo(w * 0.88f, h * 0.66f)
                    lineTo(w * 0.56f, h * 0.56f)
                    lineTo(w * 0.54f, h * 0.78f)
                    lineTo(w * 0.66f, h * 0.86f)
                    lineTo(w * 0.50f, h * 0.83f)
                    lineTo(w * 0.34f, h * 0.86f)
                    lineTo(w * 0.46f, h * 0.78f)
                    lineTo(w * 0.44f, h * 0.56f)
                    lineTo(w * 0.12f, h * 0.66f)
                    lineTo(w * 0.12f, h * 0.58f)
                    lineTo(w * 0.44f, h * 0.42f)
                    close()
                }
                drawPath(p, color)
            }
            Glyph.CELLULAR -> {
                for (i in 0 until 4) {
                    val bh = h * (0.22f + i * 0.18f)
                    drawRoundRect(
                        color,
                        Offset(w * (0.14f + i * 0.20f), h * 0.82f - bh),
                        Size(w * 0.12f, bh),
                        CornerRadius(w * 0.04f)
                    )
                }
            }
            Glyph.FLASHLIGHT -> {
                drawRoundRect(color, Offset(w * 0.30f, h * 0.16f), Size(w * 0.40f, h * 0.20f), CornerRadius(w * 0.04f))
                drawRoundRect(color, Offset(w * 0.36f, h * 0.36f), Size(w * 0.28f, h * 0.48f), CornerRadius(w * 0.06f))
            }
            Glyph.BRIGHTNESS -> {
                drawCircle(color, w * 0.18f, Offset(w * 0.5f, h * 0.5f))
                for (i in 0 until 8) {
                    rotate(i * 45f, Offset(w * 0.5f, h * 0.5f)) {
                        drawLine(color, Offset(w * 0.5f, h * 0.12f), Offset(w * 0.5f, h * 0.23f), sw, StrokeCap.Round)
                    }
                }
            }
            Glyph.VOLUME -> {
                val p = Path().apply {
                    moveTo(w * 0.16f, h * 0.40f)
                    lineTo(w * 0.33f, h * 0.40f)
                    lineTo(w * 0.54f, h * 0.22f)
                    lineTo(w * 0.54f, h * 0.78f)
                    lineTo(w * 0.33f, h * 0.60f)
                    lineTo(w * 0.16f, h * 0.60f)
                    close()
                }
                drawPath(p, color)
                drawArc(color, -45f, 90f, false, Offset(w * 0.48f, h * 0.34f), Size(w * 0.22f, h * 0.32f), style = stroke)
                drawArc(color, -45f, 90f, false, Offset(w * 0.44f, h * 0.20f), Size(w * 0.40f, h * 0.60f), style = stroke)
            }
            Glyph.VOLUME_MUTE -> {
                val p = Path().apply {
                    moveTo(w * 0.16f, h * 0.40f)
                    lineTo(w * 0.33f, h * 0.40f)
                    lineTo(w * 0.54f, h * 0.22f)
                    lineTo(w * 0.54f, h * 0.78f)
                    lineTo(w * 0.33f, h * 0.60f)
                    lineTo(w * 0.16f, h * 0.60f)
                    close()
                }
                drawPath(p, color)
                drawLine(color, Offset(w * 0.66f, h * 0.39f), Offset(w * 0.86f, h * 0.61f), sw, StrokeCap.Round)
                drawLine(color, Offset(w * 0.86f, h * 0.39f), Offset(w * 0.66f, h * 0.61f), sw, StrokeCap.Round)
            }
            Glyph.ROTATE -> {
                drawArc(color, 30f, 290f, false, Offset(w * 0.18f, h * 0.18f), Size(w * 0.64f, h * 0.64f), style = stroke)
                drawLine(color, Offset(w * 0.68f, h * 0.22f), Offset(w * 0.84f, h * 0.30f), sw, StrokeCap.Round)
                drawLine(color, Offset(w * 0.68f, h * 0.22f), Offset(w * 0.70f, h * 0.40f), sw, StrokeCap.Round)
            }
            Glyph.LOCK -> {
                drawArc(color, 180f, 180f, false, Offset(w * 0.31f, h * 0.14f), Size(w * 0.38f, h * 0.44f), style = stroke)
                drawRoundRect(color, Offset(w * 0.20f, h * 0.42f), Size(w * 0.60f, h * 0.44f), CornerRadius(w * 0.10f))
            }
            Glyph.CAMERA -> {
                drawRoundRect(color, Offset(w * 0.14f, h * 0.30f), Size(w * 0.72f, h * 0.46f), CornerRadius(w * 0.10f), style = stroke)
                drawCircle(color, w * 0.14f, Offset(w * 0.5f, h * 0.53f), style = stroke)
            }
            Glyph.CALC -> {
                drawRoundRect(color, Offset(w * 0.22f, h * 0.14f), Size(w * 0.56f, h * 0.72f), CornerRadius(w * 0.10f), style = stroke)
                drawRoundRect(color, Offset(w * 0.32f, h * 0.24f), Size(w * 0.36f, h * 0.14f), CornerRadius(w * 0.03f))
                drawCircle(color, w * 0.05f, Offset(w * 0.38f, h * 0.54f))
                drawCircle(color, w * 0.05f, Offset(w * 0.62f, h * 0.54f))
                drawCircle(color, w * 0.05f, Offset(w * 0.38f, h * 0.70f))
                drawCircle(color, w * 0.05f, Offset(w * 0.62f, h * 0.70f))
            }
            Glyph.CLOCK -> {
                drawCircle(color, w * 0.37f, Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawLine(color, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.5f, h * 0.28f), sw, StrokeCap.Round)
                drawLine(color, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.68f, h * 0.58f), sw, StrokeCap.Round)
            }
            Glyph.BATTERY -> {
                drawRoundRect(color, Offset(w * 0.10f, h * 0.30f), Size(w * 0.70f, h * 0.40f), CornerRadius(w * 0.09f), style = stroke)
                drawRoundRect(color, Offset(w * 0.20f, h * 0.39f), Size(w * 0.44f, h * 0.22f), CornerRadius(w * 0.04f))
                drawRoundRect(color, Offset(w * 0.83f, h * 0.42f), Size(w * 0.08f, h * 0.16f), CornerRadius(w * 0.03f))
            }
            Glyph.MOON -> {
                val p = Path().apply {
                    moveTo(w * 0.62f, h * 0.16f)
                    cubicTo(w * 0.32f, h * 0.18f, w * 0.16f, h * 0.48f, w * 0.32f, h * 0.72f)
                    cubicTo(w * 0.46f, h * 0.90f, w * 0.76f, h * 0.84f, w * 0.84f, h * 0.62f)
                    cubicTo(w * 0.58f, h * 0.68f, w * 0.42f, h * 0.44f, w * 0.62f, h * 0.16f)
                    close()
                }
                drawPath(p, color)
            }
            Glyph.CLOSE -> {
                drawLine(color, Offset(w * 0.24f, h * 0.24f), Offset(w * 0.76f, h * 0.76f), sw, StrokeCap.Round)
                drawLine(color, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.24f, h * 0.76f), sw, StrokeCap.Round)
            }
            Glyph.PLUS -> {
                drawLine(color, Offset(w * 0.5f, h * 0.20f), Offset(w * 0.5f, h * 0.80f), sw, StrokeCap.Round)
                drawLine(color, Offset(w * 0.20f, h * 0.5f), Offset(w * 0.80f, h * 0.5f), sw, StrokeCap.Round)
            }
            Glyph.MINUS -> {
                drawLine(color, Offset(w * 0.22f, h * 0.5f), Offset(w * 0.78f, h * 0.5f), sw * 1.2f, StrokeCap.Round)
            }
            Glyph.CHEVRON_RIGHT -> {
                drawLine(color, Offset(w * 0.36f, h * 0.24f), Offset(w * 0.64f, h * 0.50f), sw, StrokeCap.Round)
                drawLine(color, Offset(w * 0.64f, h * 0.50f), Offset(w * 0.36f, h * 0.76f), sw, StrokeCap.Round)
            }
            Glyph.CHEVRON_DOWN -> {
                drawLine(color, Offset(w * 0.24f, h * 0.36f), Offset(w * 0.50f, h * 0.64f), sw, StrokeCap.Round)
                drawLine(color, Offset(w * 0.50f, h * 0.64f), Offset(w * 0.76f, h * 0.36f), sw, StrokeCap.Round)
            }
            Glyph.CHECK -> {
                drawLine(color, Offset(w * 0.18f, h * 0.52f), Offset(w * 0.42f, h * 0.75f), sw * 1.15f, StrokeCap.Round)
                drawLine(color, Offset(w * 0.42f, h * 0.75f), Offset(w * 0.82f, h * 0.26f), sw * 1.15f, StrokeCap.Round)
            }
            Glyph.GEAR -> {
                drawCircle(color, w * 0.26f, Offset(w * 0.5f, h * 0.5f), style = stroke)
                for (i in 0 until 8) {
                    rotate(i * 45f, Offset(w * 0.5f, h * 0.5f)) {
                        drawLine(color, Offset(w * 0.5f, h * 0.14f), Offset(w * 0.5f, h * 0.24f), sw * 1.15f, StrokeCap.Round)
                    }
                }
            }
            Glyph.TRASH -> {
                drawLine(color, Offset(w * 0.18f, h * 0.26f), Offset(w * 0.82f, h * 0.26f), sw, StrokeCap.Round)
                drawRoundRect(color, Offset(w * 0.26f, h * 0.26f), Size(w * 0.48f, h * 0.58f), CornerRadius(w * 0.08f), style = stroke)
                drawLine(color, Offset(w * 0.39f, h * 0.16f), Offset(w * 0.61f, h * 0.16f), sw, StrokeCap.Round)
            }
            Glyph.INFO -> {
                drawCircle(color, w * 0.37f, Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawCircle(color, w * 0.05f, Offset(w * 0.5f, h * 0.33f))
                drawLine(color, Offset(w * 0.5f, h * 0.48f), Offset(w * 0.5f, h * 0.70f), sw, StrokeCap.Round)
            }
            Glyph.EYE_OFF -> {
                drawArc(color, 180f, 180f, false, Offset(w * 0.12f, h * 0.34f), Size(w * 0.76f, h * 0.54f), style = stroke)
                drawLine(color, Offset(w * 0.20f, h * 0.20f), Offset(w * 0.80f, h * 0.80f), sw, StrokeCap.Round)
            }
            Glyph.FOLDER -> {
                val p = Path().apply {
                    moveTo(w * 0.14f, h * 0.26f)
                    lineTo(w * 0.42f, h * 0.26f)
                    lineTo(w * 0.50f, h * 0.36f)
                    lineTo(w * 0.86f, h * 0.36f)
                    lineTo(w * 0.86f, h * 0.78f)
                    lineTo(w * 0.14f, h * 0.78f)
                    close()
                }
                drawPath(p, color, style = stroke)
            }
            Glyph.GRID -> {
                val s = w * 0.28f
                drawRoundRect(color, Offset(w * 0.16f, h * 0.16f), Size(s, s), CornerRadius(w * 0.06f))
                drawRoundRect(color, Offset(w * 0.56f, h * 0.16f), Size(s, s), CornerRadius(w * 0.06f))
                drawRoundRect(color, Offset(w * 0.16f, h * 0.56f), Size(s, s), CornerRadius(w * 0.06f))
                drawRoundRect(color, Offset(w * 0.56f, h * 0.56f), Size(s, s), CornerRadius(w * 0.06f))
            }
            Glyph.WALLPAPER -> {
                drawRoundRect(color, Offset(w * 0.14f, h * 0.20f), Size(w * 0.72f, h * 0.60f), CornerRadius(w * 0.10f), style = stroke)
                drawCircle(color, w * 0.07f, Offset(w * 0.34f, h * 0.40f))
                val m = Path().apply {
                    moveTo(w * 0.18f, h * 0.74f)
                    lineTo(w * 0.42f, h * 0.50f)
                    lineTo(w * 0.60f, h * 0.66f)
                    lineTo(w * 0.72f, h * 0.55f)
                    lineTo(w * 0.84f, h * 0.74f)
                }
                drawPath(m, color, style = stroke)
            }
            Glyph.GLOBE -> {
                drawCircle(color, w * 0.36f, Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawOval(color, Offset(w * 0.33f, h * 0.14f), Size(w * 0.34f, h * 0.72f), style = stroke)
                drawLine(color, Offset(w * 0.14f, h * 0.5f), Offset(w * 0.86f, h * 0.5f), sw)
            }
            Glyph.SPARKLES -> {
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.12f)
                    quadraticTo(w * 0.56f, h * 0.44f, w * 0.88f, h * 0.50f)
                    quadraticTo(w * 0.56f, h * 0.56f, w * 0.50f, h * 0.88f)
                    quadraticTo(w * 0.44f, h * 0.56f, w * 0.12f, h * 0.50f)
                    quadraticTo(w * 0.44f, h * 0.44f, w * 0.50f, h * 0.12f)
                    close()
                }
                drawPath(p, color)
            }
            Glyph.PIN -> {
                drawRoundRect(color, Offset(w * 0.28f, h * 0.18f), Size(w * 0.44f, h * 0.32f), CornerRadius(w * 0.08f))
                drawLine(color, Offset(w * 0.5f, h * 0.50f), Offset(w * 0.5f, h * 0.84f), sw, StrokeCap.Round)
            }
            Glyph.PLAY -> {
                val p = Path().apply {
                    moveTo(w * 0.28f, h * 0.18f)
                    lineTo(w * 0.80f, h * 0.50f)
                    lineTo(w * 0.28f, h * 0.82f)
                    close()
                }
                drawPath(p, color)
            }
            Glyph.PAUSE -> {
                drawRoundRect(color, Offset(w * 0.26f, h * 0.20f), Size(w * 0.17f, h * 0.60f), CornerRadius(w * 0.05f))
                drawRoundRect(color, Offset(w * 0.57f, h * 0.20f), Size(w * 0.17f, h * 0.60f), CornerRadius(w * 0.05f))
            }
            Glyph.HOME -> {
                val p = Path().apply {
                    moveTo(w * 0.14f, h * 0.48f)
                    lineTo(w * 0.50f, h * 0.16f)
                    lineTo(w * 0.86f, h * 0.48f)
                    lineTo(w * 0.76f, h * 0.48f)
                    lineTo(w * 0.76f, h * 0.82f)
                    lineTo(w * 0.24f, h * 0.82f)
                    lineTo(w * 0.24f, h * 0.48f)
                    close()
                }
                drawPath(p, color, style = stroke)
            }
            Glyph.SLIDERS -> {
                drawLine(color, Offset(w * 0.16f, h * 0.30f), Offset(w * 0.84f, h * 0.30f), sw, StrokeCap.Round)
                drawCircle(color, w * 0.09f, Offset(w * 0.36f, h * 0.30f))
                drawLine(color, Offset(w * 0.16f, h * 0.54f), Offset(w * 0.84f, h * 0.54f), sw, StrokeCap.Round)
                drawCircle(color, w * 0.09f, Offset(w * 0.66f, h * 0.54f))
                drawLine(color, Offset(w * 0.16f, h * 0.76f), Offset(w * 0.84f, h * 0.76f), sw, StrokeCap.Round)
                drawCircle(color, w * 0.09f, Offset(w * 0.44f, h * 0.76f))
            }
        }
    }
}
