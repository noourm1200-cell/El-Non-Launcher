package com.elnon.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elnon.launcher.data.DeviceStatus
import com.elnon.launcher.data.WidgetType
import com.elnon.launcher.ui.icons.Glyph
import com.elnon.launcher.ui.icons.IosGlyph
import com.elnon.launcher.ui.theme.LocalIsArabic
import com.elnon.launcher.ui.theme.strings
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun rememberCurrentTimeMillis(tickMs: Long = 15_000L): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(tickMs) {
        while (true) {
            delay(tickMs)
            now = System.currentTimeMillis()
        }
    }
    return now
}

@Composable
fun IosWidgetCard(
    type: WidgetType,
    status: DeviceStatus,
    lowRamMode: Boolean,
    isEditMode: Boolean,
    onRemove: (() -> Unit)? = null,
    onTorchToggle: () -> Unit = {},
    onOpenWifi: () -> Unit = {},
    onOpenCamera: () -> Unit = {},
    onOpenAlarms: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val now = rememberCurrentTimeMillis()
    val isArabic = LocalIsArabic.current
    val locale = if (isArabic) Locale("ar") else Locale.getDefault()

    Box(modifier = modifier) {
        GlassSurface(
            modifier = Modifier.fillMaxSize(),
            cornerRadius = 26.dp,
            tintOverride = Color(0x9E191B24),
            borderAlpha = 0.28f,
            lowRamMode = lowRamMode
        ) {
            when (type) {
                WidgetType.CLOCK_DIGITAL -> DigitalClockWidget(now, locale, onOpenAlarms)
                WidgetType.CLOCK_ANALOG -> AnalogClockWidget(now, onOpenAlarms)
                WidgetType.CALENDAR -> CalendarWidget(now, locale)
                WidgetType.BATTERY -> BatteryWidget(status)
                WidgetType.DEVICE_STATUS -> DeviceStatusWidget(status)
                WidgetType.QUICK_CONTROLS -> QuickControlsWidget(status, onTorchToggle, onOpenWifi, onOpenCamera, onOpenSettings)
                WidgetType.SMART_GREETING -> SmartGreetingWidget(now, locale, status)
            }
        }

        if (isEditMode && onRemove != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(0xDCEBEBF5))
                    .clickable { onRemove() },
                contentAlignment = Alignment.Center
            ) {
                IosGlyph(Glyph.MINUS, Color(0xFF1C1C1E), size = 13.dp)
            }
        }
    }
}

@Composable
private fun DigitalClockWidget(now: Long, locale: Locale, onClick: () -> Unit) {
    val timeText = SimpleDateFormat("hh:mm", Locale.US).format(now)
    val amPm = SimpleDateFormat("a", locale).format(now)
    val dayText = SimpleDateFormat("EEEE", locale).format(now)
    val dateText = SimpleDateFormat("d MMM", locale).format(now)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onClick() }
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(dayText, color = Color(0xFFFF9F0A), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            IosGlyph(Glyph.CLOCK, Color(0xFFFF9F0A), size = 15.dp)
        }
        Column {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(timeText, color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Light, letterSpacing = (-1).sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(amPm, color = Color(0xB3FFFFFF), fontSize = 12.sp, modifier = Modifier.padding(bottom = 7.dp))
            }
            Text(dateText, color = Color(0xCCFFFFFF), fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun AnalogClockWidget(now: Long, onClick: () -> Unit) {
    val cal = Calendar.getInstance().apply { timeInMillis = now }
    val hour = cal.get(Calendar.HOUR)
    val minute = cal.get(Calendar.MINUTE)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onClick() }
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = minOf(size.width, size.height) * 0.44f
            drawCircle(Color(0x28FFFFFF), r, c)
            for (i in 0 until 12) {
                val a = (i * 30f - 90f) * PI / 180.0
                val inner = if (i % 3 == 0) r * 0.78f else r * 0.86f
                drawLine(
                    color = if (i % 3 == 0) Color.White else Color(0x88FFFFFF),
                    start = Offset(c.x + (cos(a) * inner).toFloat(), c.y + (sin(a) * inner).toFloat()),
                    end = Offset(c.x + (cos(a) * r * 0.94f).toFloat(), c.y + (sin(a) * r * 0.94f).toFloat()),
                    strokeWidth = if (i % 3 == 0) 3.5f else 2f,
                    cap = StrokeCap.Round
                )
            }
            val ha = ((hour + minute / 60f) * 30f - 90f) * PI / 180.0
            val ma = (minute * 6f - 90f) * PI / 180.0
            drawLine(
                Color.White, c,
                Offset(c.x + (cos(ha) * r * 0.48f).toFloat(), c.y + (sin(ha) * r * 0.48f).toFloat()),
                strokeWidth = 6f, cap = StrokeCap.Round
            )
            drawLine(
                Color.White, c,
                Offset(c.x + (cos(ma) * r * 0.72f).toFloat(), c.y + (sin(ma) * r * 0.72f).toFloat()),
                strokeWidth = 4f, cap = StrokeCap.Round
            )
            drawCircle(Color(0xFFFF9F0A), 5.5f, c)
        }
    }
}

@Composable
private fun CalendarWidget(now: Long, locale: Locale) {
    val weekday = SimpleDateFormat("EEEE", locale).format(now).uppercase()
    val day = SimpleDateFormat("d", Locale.US).format(now)
    val month = SimpleDateFormat("MMMM yyyy", locale).format(now)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = weekday,
            color = Color(0xFFFF453A),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = day,
            color = Color.White,
            fontSize = 48.sp,
            fontWeight = FontWeight.Light,
            lineHeight = 48.sp
        )
        Text(
            text = month,
            color = Color(0xCCFFFFFF),
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BatteryWidget(status: DeviceStatus) {
    val s = strings()
    val ringColor = when {
        status.isCharging -> Color(0xFF34C759)
        status.batteryPercent <= 20 -> Color(0xFFFF453A)
        status.batteryPercent <= 40 -> Color(0xFFFFD60A)
        else -> Color(0xFF34C759)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(62.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 7.dp.toPx()
                    val inset = stroke / 2f
                    drawArc(
                        color = Color(0x33FFFFFF),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - stroke, size.height - stroke),
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * (status.batteryPercent / 100f),
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - stroke, size.height - stroke),
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "${status.batteryPercent}%",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                IosGlyph(Glyph.BATTERY, ringColor, size = 18.dp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (status.isCharging) s.charging else s.battery,
                    color = Color(0xCCFFFFFF),
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }
        Text(
            text = if (status.batteryTempC > 0f) "Redmi A5 • ${status.batteryTempC.roundToInt()}°C" else "Redmi A5",
            color = Color(0xB3FFFFFF),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun DeviceStatusWidget(status: DeviceStatus) {
    val s = strings()
    val ramRatio = (status.usedRamMb.toFloat() / status.totalRamMb.coerceAtLeast(1L)).coerceIn(0f, 1f)
    val storageRatio = (status.usedStorageGb / status.totalStorageGb.coerceAtLeast(1f)).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Redmi A5 • ${s.ram} & ${s.storage}",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${status.batteryPercent}%",
                color = Color(0xFF34C759),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricBar(
                label = "${s.ram}: ${String.format(Locale.US, "%.1f", status.usedRamMb / 1024f)} / ${String.format(Locale.US, "%.1f", status.totalRamMb / 1024f)} GB",
                fraction = ramRatio,
                color = Color(0xFF32ADE6)
            )
            MetricBar(
                label = "${s.storage}: ${String.format(Locale.US, "%.0f", status.usedStorageGb)} / ${String.format(Locale.US, "%.0f", status.totalStorageGb)} GB",
                fraction = storageRatio,
                color = Color(0xFFBF5AF2)
            )
        }
    }
}

@Composable
private fun MetricBar(label: String, fraction: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = Color(0xCCFFFFFF), fontSize = 11.5.sp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0x33FFFFFF))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceAtLeast(0.05f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
    }
}

@Composable
private fun QuickControlsWidget(
    status: DeviceStatus,
    onTorchToggle: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val s = strings()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(s.quickActions, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            QuickTileButton(Glyph.WIFI, s.wifi, Color(0xFF0A84FF), false, onOpenWifi)
            QuickTileButton(Glyph.FLASHLIGHT, s.flashlight, Color(0xFFFFD60A), status.isTorchOn, onTorchToggle)
            QuickTileButton(Glyph.CAMERA, s.camera, Color(0xFF34C759), false, onOpenCamera)
            QuickTileButton(Glyph.SLIDERS, s.edit, Color(0xFFBF5AF2), false, onOpenSettings)
        }
    }
}

@Composable
private fun QuickTileButton(glyph: Glyph, label: String, color: Color, active: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(if (active) color else Color(0x30FFFFFF)),
            contentAlignment = Alignment.Center
        ) {
            IosGlyph(glyph, if (active) Color(0xFF111216) else Color.White, size = 21.dp)
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(label, color = Color(0xD8FFFFFF), fontSize = 11.sp, maxLines = 1)
    }
}

@Composable
private fun SmartGreetingWidget(now: Long, locale: Locale, status: DeviceStatus) {
    val s = strings()
    val hour = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.HOUR_OF_DAY)
    val greeting = when (hour) {
        in 5..11 -> s.todayGreetingMorning
        in 12..17 -> s.todayGreetingAfternoon
        else -> s.todayGreetingEvening
    }
    val fullDate = SimpleDateFormat("EEEE, d MMMM", locale).format(now)

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(greeting, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(fullDate, color = Color(0xCCFFFFFF), fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${s.battery} ${status.batteryPercent}% • ${s.ram} ${String.format(Locale.US, "%.1f", status.usedRamMb / 1024f)} GB",
                color = Color(0xFF5AC8FA),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0x305AC8FA)),
            contentAlignment = Alignment.Center
        ) {
            IosGlyph(Glyph.SPARKLES, Color(0xFF5AC8FA), size = 28.dp)
        }
    }
}
