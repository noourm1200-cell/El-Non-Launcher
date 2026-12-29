package com.elnon.launcher.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elnon.launcher.data.IconStyle
import com.elnon.launcher.data.IosIconKind
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IosSystemIcon(
    kind: IosIconKind,
    iconStyle: IconStyle,
    tintColor: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val corner = size * 0.235f
    val isDarkIcon = iconStyle == IconStyle.DARK
    val isTinted = iconStyle == IconStyle.TINTED
    val darkBg = Color(0xFF1A1C21)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .background(if (isDarkIcon || isTinted) darkBg else Color.White),
        contentAlignment = Alignment.Center
    ) {
        when (kind) {
            IosIconKind.CALENDAR -> LiveCalendarIcon(isDarkIcon, isTinted, tintColor, size)
            else -> Canvas(modifier = Modifier.fillMaxSize()) {
                val fg = if (isTinted) tintColor else Color.White
                when (kind) {
                    IosIconKind.PHONE -> drawPhone(isDarkIcon, isTinted, fg)
                    IosIconKind.MESSAGES -> drawMessages(isDarkIcon, isTinted, fg)
                    IosIconKind.CAMERA -> drawCamera(isDarkIcon, isTinted, fg)
                    IosIconKind.PHOTOS -> drawPhotos(isDarkIcon, isTinted, tintColor)
                    IosIconKind.SETTINGS -> drawSettings(isDarkIcon, isTinted, fg)
                    IosIconKind.CLOCK -> drawClock(isDarkIcon, isTinted, fg)
                    IosIconKind.CALCULATOR -> drawCalculator(isDarkIcon, isTinted, fg)
                    IosIconKind.NOTES -> drawNotes(isDarkIcon, isTinted, fg)
                    IosIconKind.CONTACTS -> drawContacts(isDarkIcon, isTinted, fg)
                    IosIconKind.BROWSER -> drawBrowser(isDarkIcon, isTinted, fg)
                    IosIconKind.APP_STORE -> drawAppStore(isDarkIcon, isTinted, fg)
                    IosIconKind.FILES -> drawFiles(isDarkIcon, isTinted, fg)
                    IosIconKind.WEATHER -> drawWeather(isDarkIcon, isTinted, fg)
                    IosIconKind.MUSIC -> drawMusic(isDarkIcon, isTinted, fg)
                    IosIconKind.MAIL -> drawMail(isDarkIcon, isTinted, fg)
                    IosIconKind.MAPS -> drawMaps(isDarkIcon, isTinted, fg)
                    IosIconKind.EL_NON_SETTINGS -> drawElNonIcon(isDarkIcon, isTinted, fg)
                    IosIconKind.CALENDAR -> Unit
                }
            }
        }
    }
}

@Composable
private fun LiveCalendarIcon(
    isDark: Boolean,
    isTinted: Boolean,
    tintColor: Color,
    size: Dp
) {
    val cal = Calendar.getInstance()
    val weekday = SimpleDateFormat("EEE", Locale.getDefault()).format(cal.time).uppercase()
    val dayNum = cal.get(Calendar.DAY_OF_MONTH).toString()

    val bg = if (isDark || isTinted) Color(0xFF1A1C21) else Color.White
    val weekdayColor = when {
        isTinted -> tintColor
        else -> Color(0xFFFF3B30)
    }
    val dayColor = when {
        isTinted -> tintColor
        isDark -> Color.White
        else -> Color(0xFF1C1C1E)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(vertical = size * 0.08f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = weekday.take(3),
            color = weekdayColor,
            fontSize = (size.value * 0.16f).sp,
            fontWeight = FontWeight.Bold,
            lineHeight = (size.value * 0.17f).sp
        )
        Text(
            text = dayNum,
            color = dayColor,
            fontSize = (size.value * 0.48f).sp,
            fontWeight = FontWeight.Light,
            lineHeight = (size.value * 0.48f).sp
        )
    }
}

private fun DrawScope.drawBackdrop(
    top: Color,
    bottom: Color,
    isDark: Boolean,
    isTinted: Boolean
) {
    if (isDark || isTinted) {
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF282A30), Color(0xFF141519)))
        )
    } else {
        drawRect(brush = Brush.verticalGradient(listOf(top, bottom)))
    }
}

private fun DrawScope.drawPhone(isDark: Boolean, isTinted: Boolean, fg: Color) {
    drawBackdrop(Color(0xFF67E275), Color(0xFF1DB954), isDark, isTinted)
    val handsetColor = if (isDark && !isTinted) Color(0xFF34C759) else fg
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.27f, h * 0.30f)
        cubicTo(w * 0.22f, h * 0.46f, w * 0.54f, h * 0.78f, w * 0.70f, h * 0.73f)
        lineTo(w * 0.77f, h * 0.65f)
        cubicTo(w * 0.79f, h * 0.62f, w * 0.77f, h * 0.58f, w * 0.73f, h * 0.56f)
        lineTo(w * 0.63f, h * 0.53f)
        cubicTo(w * 0.60f, h * 0.52f, w * 0.57f, h * 0.54f, w * 0.55f, h * 0.56f)
        lineTo(w * 0.52f, h * 0.59f)
        cubicTo(w * 0.46f, h * 0.56f, w * 0.43f, h * 0.53f, w * 0.41f, h * 0.47f)
        lineTo(w * 0.44f, h * 0.44f)
        cubicTo(w * 0.46f, h * 0.42f, w * 0.48f, h * 0.39f, w * 0.47f, h * 0.36f)
        lineTo(w * 0.44f, h * 0.27f)
        cubicTo(w * 0.42f, h * 0.23f, w * 0.38f, h * 0.21f, w * 0.35f, h * 0.23f)
        close()
    }
    drawPath(path, handsetColor)
}

private fun DrawScope.drawMessages(isDark: Boolean, isTinted: Boolean, fg: Color) {
    drawBackdrop(Color(0xFF69E67B), Color(0xFF1CC856), isDark, isTinted)
    val c = if (isDark && !isTinted) Color(0xFF34C759) else fg
    val w = size.width
    val h = size.height
    drawOval(c, topLeft = Offset(w * 0.16f, h * 0.21f), size = Size(w * 0.68f, h * 0.52f))
    val tail = Path().apply {
        moveTo(w * 0.34f, h * 0.66f)
        lineTo(w * 0.22f, h * 0.79f)
        lineTo(w * 0.47f, h * 0.70f)
        close()
    }
    drawPath(tail, c)
}

private fun DrawScope.drawCamera(isDark: Boolean, isTinted: Boolean, fg: Color) {
    drawBackdrop(Color(0xFFE5E5EA), Color(0xFF8E8E93), isDark, isTinted)
    val body = if (isDark && !isTinted) Color(0xFFD1D1D6) else if (isTinted) fg else Color(0xFF1C1C1E)
    val lensBg = if (isTinted) Color(0xFF15161A) else if (isDark) Color(0xFF15161A) else Color(0xFFD1D1D6)
    val w = size.width
    val h = size.height
    // Camera bump
    drawRoundRect(body, Offset(w * 0.38f, h * 0.26f), Size(w * 0.24f, h * 0.10f), CornerRadius(w * 0.04f))
    // Body
    drawRoundRect(body, Offset(w * 0.16f, h * 0.32f), Size(w * 0.68f, h * 0.43f), CornerRadius(w * 0.09f))
    // Lens ring
    drawCircle(lensBg, radius = w * 0.15f, center = Offset(w * 0.5f, h * 0.54f), style = Stroke(w * 0.055f))
    // Shutter indicator dot
    drawCircle(if (isTinted) fg else Color(0xFFFFD60A), radius = w * 0.032f, center = Offset(w * 0.72f, h * 0.41f))
}

private fun DrawScope.drawPhotos(isDark: Boolean, isTinted: Boolean, tintColor: Color) {
    drawBackdrop(Color(0xFFFFFFFF), Color(0xFFF2F2F7), isDark, isTinted)
    val petalColors = if (isTinted) {
        List(8) { tintColor.copy(alpha = 0.72f) }
    } else {
        listOf(
            Color(0xFFFF9F0A), Color(0xFFFFCC00), Color(0xFF8FD448), Color(0xFF34C759),
            Color(0xFF32ADE6), Color(0xFF007AFF), Color(0xFFAF52DE), Color(0xFFFF375F)
        )
    }
    val w = size.width
    val center = Offset(w / 2f, size.height / 2f)
    petalColors.forEachIndexed { i, color ->
        rotate(degrees = i * 45f, pivot = center) {
            drawRoundRect(
                color = color.copy(alpha = 0.80f),
                topLeft = Offset(w * 0.41f, w * 0.16f),
                size = Size(w * 0.18f, w * 0.31f),
                cornerRadius = CornerRadius(w * 0.09f)
            )
        }
    }
}

private fun DrawScope.drawSettings(isDark: Boolean, isTinted: Boolean, fg: Color) {
    drawBackdrop(Color(0xFFC7C7CC), Color(0xFF636366), isDark, isTinted)
    val gearColor = if (isTinted) fg else Color(0xFFE5E5EA)
    val inner = if (isDark || isTinted) Color(0xFF1A1C21) else Color(0xFF48484A)
    val c = Offset(size.width / 2f, size.height / 2f)
    val outerR = size.width * 0.32f
    for (i in 0 until 12) {
        rotate(i * 30f, c) {
            drawRoundRect(
                gearColor,
                topLeft = Offset(c.x - size.width * 0.045f, c.y - outerR - size.width * 0.06f),
                size = Size(size.width * 0.09f, size.width * 0.14f),
                cornerRadius = CornerRadius(size.width * 0.02f)
            )
        }
    }
    drawCircle(gearColor, radius = outerR, center = c, style = Stroke(size.width * 0.11f))
    drawCircle(inner, radius = size.width * 0.14f, center = c, style = Stroke(size.width * 0.045f))
    for (i in 0 until 3) {
        rotate(i * 120f, c) {
            drawLine(
                gearColor,
                start = c,
                end = Offset(c.x, c.y - size.width * 0.28f),
                strokeWidth = size.width * 0.04f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawClock(isDark: Boolean, isTinted: Boolean, fg: Color) {
    drawBackdrop(Color(0xFF1C1C1E), Color(0xFF0A0A0C), isDark, isTinted)
    val face = if (isTinted) Color(0xFF1F2127) else Color.White
    val hand = if (isTinted) fg else Color(0xFF1C1C1E)
    val accent = if (isTinted) fg else Color(0xFFFF9F0A)
    val c = Offset(size.width / 2f, size.height / 2f)
    val r = size.width * 0.39f
    drawCircle(face, r, c)

    val cal = Calendar.getInstance()
    val hour = cal.get(Calendar.HOUR)
    val minute = cal.get(Calendar.MINUTE)
    val hourAngle = ((hour + minute / 60f) * 30f - 90f) * PI / 180.0
    val minAngle = (minute * 6f - 90f) * PI / 180.0

    drawLine(
        hand, c,
        Offset(c.x + (cos(hourAngle) * r * 0.48f).toFloat(), c.y + (sin(hourAngle) * r * 0.48f).toFloat()),
        strokeWidth = size.width * 0.055f, cap = StrokeCap.Round
    )
    drawLine(
        hand, c,
        Offset(c.x + (cos(minAngle) * r * 0.72f).toFloat(), c.y + (sin(minAngle) * r * 0.72f).toFloat()),
        strokeWidth = size.width * 0.04f, cap = StrokeCap.Round
    )
    drawCircle(accent, size.width * 0.045f, c)
}

private fun DrawScope.drawCalculator(isDark: Boolean, isTinted: Boolean, fg: Color) {
    drawBackdrop(Color(0xFF2C2C2E), Color(0xFF141416), isDark, isTinted)
    val w = size.width
    val pad = w * 0.16f
    val btn = w * 0.28f
    val gap = w * 0.12f
    val neutral = if (isTinted) fg.copy(alpha = 0.28f) else Color(0xFF505054)
    val accent = if (isTinted) fg else Color(0xFFFF9F0A)
    drawRoundRect(neutral, Offset(pad, pad), Size(btn, btn), CornerRadius(btn * 0.35f))
    drawRoundRect(neutral, Offset(pad + btn + gap, pad), Size(btn, btn), CornerRadius(btn * 0.35f))
    drawRoundRect(neutral, Offset(pad, pad + btn + gap), Size(btn, btn), CornerRadius(btn * 0.35f))
    drawRoundRect(accent, Offset(pad + btn + gap, pad + btn + gap), Size(btn, btn), CornerRadius(btn * 0.35f))

    val sym = if (isTinted) Color(0xFF111216) else Color.White
    // plus
    drawLine(sym, Offset(pad + btn * 0.28f, pad + btn * 0.5f), Offset(pad + btn * 0.72f, pad + btn * 0.5f), w * 0.045f, StrokeCap.Round)
    drawLine(sym, Offset(pad + btn * 0.5f, pad + btn * 0.28f), Offset(pad + btn * 0.5f, pad + btn * 0.72f), w * 0.045f, StrokeCap.Round)
    // minus
    drawLine(sym, Offset(pad + btn + gap + btn * 0.28f, pad + btn * 0.5f), Offset(pad + btn + gap + btn * 0.72f, pad + btn * 0.5f), w * 0.045f, StrokeCap.Round)
    // equals
    val ex = pad + btn + gap
    val ey = pad + btn + gap
    drawLine(sym, Offset(ex + btn * 0.28f, ey + btn * 0.38f), Offset(ex + btn * 0.72f, ey + btn * 0.38f), w * 0.045f, StrokeCap.Round)
    drawLine(sym, Offset(ex + btn * 0.28f, ey + btn * 0.62f), Offset(ex + btn * 0.72f, ey + btn * 0.62f), w * 0.045f, StrokeCap.Round)
}

private fun DrawScope.drawNotes(isDark: Boolean, isTinted: Boolean, fg: Color) {
    drawBackdrop(Color(0xFFFFFFFF), Color(0xFFF5F5F7), isDark, isTinted)
    val header = if (isTinted) fg else Color(0xFFFFCC00)
    val lineCol = if (isTinted) fg.copy(alpha = 0.5f) else Color(0xFFC7C7CC)
    drawRect(header, topLeft = Offset.Zero, size = Size(size.width, size.height * 0.29f))
    for (i in 1..3) {
        val y = size.height * (0.30f + i * 0.17f)
        drawLine(lineCol, Offset(size.width * 0.12f, y), Offset(size.width * 0.88f, y), size.width * 0.025f)
    }
}

private fun DrawScope.drawContacts(isDark: Boolean, isTinted: Boolean, fg: Color) {
    drawBackdrop(Color(0xFF98989D), Color(0xFF5A5A5E), isDark, isTinted)
    val person = if (isTinted) fg else Color.White
    val w = size.width
    drawCircle(person, radius = w * 0.16f, center = Offset(w * 0.5f, w * 0.37f))
    drawArc(
        color = person,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(w * 0.22f, w * 0.56f),
        size = Size(w * 0.56f, w * 0.48f)
    )
}

private fun DrawScope.drawBrowser(isDark: Boolean, isTinted: Boolean, fg: Color) {
    drawBackdrop(Color(0xFF39B2FF), Color(0xFF0A6BFF), isDark, isTinted)
    val ring = if (isTinted) fg else Color.White
    val needle = if (isTinted) fg else Color(0xFFFF3B30)
    val c = Offset(size.width / 2f, size.height / 2f)
    drawCircle(ring, radius = size.width * 0.35f, center = c, style = Stroke(size.width * 0.055f))
    val north = Path().apply {
        moveTo(c.x, c.y)
        lineTo(c.x - size.width * 0.07f, c.y - size.width * 0.07f)
        lineTo(c.x + size.width * 0.20f, c.y - size.width * 0.22f)
        close()
    }
    val south = Path().apply {
        moveTo(c.x, c.y)
        lineTo(c.x + size.width * 0.07f, c.y + size.width * 0.07f)
        lineTo(c.x - size.width * 0.20f, c.y + size.width * 0.22f)
        close()
    }
    drawPath(north, needle)
    drawPath(south, ring)
}

private fun DrawScope.drawAppStore(isDark: Boolean, isTinted: Boolean, fg: Color) {
    drawBackdrop(Color(0xFF33B5FF), Color(0xFF0A6BFF), isDark, isTinted)
    val col = if (isDark && !isTinted) Color(0xFF32ADE6) else fg
    val w = size.width
    val sw = w * 0.085f
    drawLine(col, Offset(w * 0.50f, w * 0.22f), Offset(w * 0.26f, w * 0.72f), sw, StrokeCap.Round)
    drawLine(col, Offset(w * 0.50f, w * 0.22f), Offset(w * 0.74f, w * 0.72f), sw, StrokeCap.Round)
    drawLine(col, Offset(w * 0.22f, w * 0.58f), Offset(w * 0.78f, w * 0.58f), sw, StrokeCap.Round)
}

private fun DrawScope.drawFiles(isDark: Boolean, isTinted: Boolean, fg: Color) {
    drawBackdrop(Color(0xFFFFFFFF), Color(0xFFF2F2F7), isDark, isTinted)
    val blue = if (isTinted) fg else Color(0xFF0A84FF)
    val w = size.width
    val h = size.height
    drawRoundRect(blue.copy(alpha = 0.78f), Offset(w * 0.16f, h * 0.25f), Size(w * 0.30f, h * 0.20f), CornerRadius(w * 0.05f))
    drawRoundRect(blue, Offset(w * 0.16f, h * 0.33f), Size(w * 0.68f, h * 0.44f), CornerRadius(w * 0.07f))
}

private fun DrawScope.drawWeather(isDark: Boolean, isTinted: Boolean, fg: Color) {
    drawBackdrop(Color(0xFF288EFF), Color(0xFF69C5FF), isDark, isTinted)
    val sun = if (isTinted) fg else Color(0xFFFFD60A)
    val cloud = if (isTinted) fg.copy(alpha = 0.85f) else Color.White
    val w = size.width
    drawCircle(sun, radius = w * 0.17f, center = Offset(w * 0.60f, w * 0.36f))
    drawCircle(cloud, radius = w * 0.16f, center = Offset(w * 0.42f, w * 0.56f))
    drawCircle(cloud, radius = w * 0.14f, center = Offset(w * 0.58f, w * 0.58f))
    drawRoundRect(cloud, Offset(w * 0.28f, w * 0.56f), Size(w * 0.44f, w * 0.16f), CornerRadius(w * 0.08f))
}

private fun DrawScope.drawMusic(isDark: Boolean, isTinted: Boolean, fg: Color) {
    drawBackdrop(Color(0xFFFF5E73), Color(0xFFFA233B), isDark, isTinted)
    val col = if (isDark && !isTinted) Color(0xFFFF375F) else fg
    val w = size.width
    drawRoundRect(col, Offset(w * 0.36f, w * 0.24f), Size(w * 0.34f, w * 0.11f), CornerRadius(w * 0.03f))
    drawRect(col, Offset(w * 0.36f, w * 0.28f), Size(w * 0.075f, w * 0.38f))
    drawRect(col, Offset(w * 0.625f, w * 0.24f), Size(w * 0.075f, w * 0.38f))
    drawOval(col, Offset(w * 0.23f, w * 0.59f), Size(w * 0.21f, w * 0.15f))
    drawOval(col, Offset(w * 0.495f, w * 0.55f), Size(w * 0.21f, w * 0.15f))
}

private fun DrawScope.drawMail(isDark: Boolean, isTinted: Boolean, fg: Color) {
    drawBackdrop(Color(0xFF33B5FF), Color(0xFF007AFF), isDark, isTinted)
    val env = if (isDark && !isTinted) Color(0xFF0A84FF) else fg
    val line = if (isTinted) Color(0xFF15161A) else if (isDark) Color(0xFF1A1C21) else Color(0xFF0A7AFF)
    val w = size.width
    val h = size.height
    drawRoundRect(env, Offset(w * 0.16f, h * 0.29f), Size(w * 0.68f, h * 0.44f), CornerRadius(w * 0.06f))
    val flap = Path().apply {
        moveTo(w * 0.18f, h * 0.31f)
        lineTo(w * 0.50f, h * 0.54f)
        lineTo(w * 0.82f, h * 0.31f)
    }
    drawPath(flap, line, style = Stroke(w * 0.035f, cap = StrokeCap.Round))
}

private fun DrawScope.drawMaps(isDark: Boolean, isTinted: Boolean, fg: Color) {
    drawBackdrop(Color(0xFFE5F6DF), Color(0xFFBCE6B5), isDark, isTinted)
    val road = if (isTinted) fg else Color(0xFF0A84FF)
    val w = size.width
    drawLine(road, Offset(w * 0.12f, w * 0.68f), Offset(w * 0.88f, w * 0.30f), w * 0.14f, StrokeCap.Round)
    drawCircle(if (isTinted) Color(0xFF15161A) else Color.White, w * 0.12f, Offset(w * 0.50f, w * 0.48f))
    drawCircle(if (isTinted) fg else Color(0xFFFF3B30), w * 0.07f, Offset(w * 0.50f, w * 0.48f))
}

private fun DrawScope.drawElNonIcon(isDark: Boolean, isTinted: Boolean, fg: Color) {
    drawBackdrop(Color(0xFF123462), Color(0xFF563BA4), isDark, isTinted)
    val w = size.width
    val p = w * 0.22f
    val s = w * 0.24f
    val g = w * 0.08f
    drawRoundRect(if (isTinted) fg else Color.White, Offset(p, p), Size(s, s), CornerRadius(w * 0.07f))
    drawRoundRect(if (isTinted) fg.copy(alpha = 0.7f) else Color(0xFF5AC8FA), Offset(p + s + g, p), Size(s, s), CornerRadius(w * 0.07f))
    drawRoundRect(if (isTinted) fg.copy(alpha = 0.5f) else Color(0xFF34C759), Offset(p, p + s + g), Size(s, s), CornerRadius(w * 0.07f))
    drawRoundRect(if (isTinted) fg.copy(alpha = 0.85f) else Color(0xFFFF9F0A), Offset(p + s + g, p + s + g), Size(s, s), CornerRadius(w * 0.07f))
}
