package com.elnon.launcher.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elnon.launcher.data.DeviceStatus
import com.elnon.launcher.ui.icons.Glyph
import com.elnon.launcher.ui.icons.IosGlyph
import com.elnon.launcher.ui.theme.strings
import kotlin.math.roundToInt

/**
 * In-launcher Dynamic Island pill positioned neatly near the Redmi A5 punch-hole camera.
 * Expands smoothly for charging, torch, and volume feedback. Always works even when Android Go
 * disables SYSTEM_ALERT_WINDOW overlays.
 */
@Composable
fun DynamicIslandPill(
    status: DeviceStatus,
    transientEvent: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = strings()
    val expanded = transientEvent != null || status.isTorchOn || status.isCharging

    val pillModifier = modifier
        .animateContentSize(animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow))
        .height(if (expanded) 34.dp else 28.dp)
        .widthIn(min = if (expanded) 156.dp else 96.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(Color(0xF5070709))
        .border(0.7.dp, Color(0x30FFFFFF), RoundedCornerShape(20.dp))
        .clickable { onClick() }
        .padding(horizontal = 12.dp)

    Box(modifier = pillModifier, contentAlignment = Alignment.Center) {
        if (!expanded) {
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF1A2230))
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when {
                    transientEvent == "volume" -> {
                        IosGlyph(
                            if (status.musicVolumeFraction <= 0.01f) Glyph.VOLUME_MUTE else Glyph.VOLUME,
                            Color(0xFF5AC8FA),
                            size = 15.dp
                        )
                        Text(
                            "${s.dynamicIslandVolume} ${(status.musicVolumeFraction * 100).roundToInt()}%",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    status.isTorchOn || transientEvent == "torch_on" -> {
                        IosGlyph(Glyph.FLASHLIGHT, Color(0xFFFFD60A), size = 14.dp)
                        Text(s.dynamicIslandTorch, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                    status.isCharging -> {
                        IosGlyph(Glyph.BATTERY, Color(0xFF34C759), size = 15.dp)
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            "${s.dynamicIslandCharging} ${status.batteryPercent}%",
                            color = Color(0xFF34C759),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    else -> {
                        IosGlyph(Glyph.SPARKLES, Color(0xFF5AC8FA), size = 14.dp)
                        Text(s.dynamicIslandReady, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
