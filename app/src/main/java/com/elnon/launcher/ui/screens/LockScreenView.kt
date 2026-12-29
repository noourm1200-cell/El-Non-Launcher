package com.elnon.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elnon.launcher.data.DeviceStatus
import com.elnon.launcher.ui.components.GlassSurface
import com.elnon.launcher.ui.components.rememberCurrentTimeMillis
import com.elnon.launcher.ui.icons.Glyph
import com.elnon.launcher.ui.icons.IosGlyph
import com.elnon.launcher.ui.theme.LocalIsArabic
import com.elnon.launcher.ui.theme.strings
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun LockScreenView(
    status: DeviceStatus,
    onUnlock: () -> Unit,
    onTorchToggle: () -> Unit,
    onOpenCamera: () -> Unit
) {
    val now = rememberCurrentTimeMillis(10_000L)
    val isArabic = LocalIsArabic.current
    val locale = if (isArabic) Locale("ar") else Locale.getDefault()
    val s = strings()

    val dateStr = SimpleDateFormat("EEEE, d MMMM", locale).format(now)
    val timeStr = SimpleDateFormat("hh:mm", Locale.US).format(now)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x52000000))
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -18f) onUnlock()
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            IosGlyph(Glyph.LOCK, Color(0xE6FFFFFF), size = 20.dp)
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = dateStr,
                color = Color(0xE8FFFFFF),
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = timeStr,
                color = Color(0xF5FFFFFF),
                fontSize = 86.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-2).sp,
                lineHeight = 90.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // iOS 18 compact lock screen status widgets strip
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassSurface(
                    cornerRadius = 18.dp,
                    tintOverride = Color(0x66202430),
                    borderAlpha = 0.25f
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IosGlyph(Glyph.BATTERY, if (status.isCharging) Color(0xFF34C759) else Color.White, size = 16.dp)
                        Text("${status.batteryPercent}%", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                GlassSurface(
                    cornerRadius = 18.dp,
                    tintOverride = Color(0x66202430),
                    borderAlpha = 0.25f
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IosGlyph(Glyph.SPARKLES, Color(0xFF5AC8FA), size = 14.dp)
                        Text("El Non", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(if (status.isTorchOn) Color(0xEBFFFFFF) else Color(0x70222430))
                        .clickable { onTorchToggle() },
                    contentAlignment = Alignment.Center
                ) {
                    IosGlyph(Glyph.FLASHLIGHT, if (status.isTorchOn) Color(0xFF111216) else Color.White, size = 24.dp)
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0x70222430))
                        .clickable { onOpenCamera() },
                    contentAlignment = Alignment.Center
                ) {
                    IosGlyph(Glyph.CAMERA, Color.White, size = 24.dp)
                }
            }

            Text(
                text = s.lockScreenHint,
                color = Color(0xB8FFFFFF),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clickable { onUnlock() }
                    .padding(bottom = 10.dp)
            )
            Box(
                modifier = Modifier
                    .size(width = 134.dp, height = 5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xD8FFFFFF))
                    .clickable { onUnlock() }
            )
        }
    }
}
