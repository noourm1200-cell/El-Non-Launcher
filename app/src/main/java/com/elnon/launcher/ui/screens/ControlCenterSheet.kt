package com.elnon.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elnon.launcher.data.DeviceStatus
import com.elnon.launcher.data.LauncherSettings
import com.elnon.launcher.ui.components.GlassSurface
import com.elnon.launcher.ui.icons.Glyph
import com.elnon.launcher.ui.icons.IosGlyph
import com.elnon.launcher.ui.theme.strings

@Composable
fun ControlCenterSheet(
    status: DeviceStatus,
    settings: LauncherSettings,
    onDismiss: () -> Unit,
    onAirplane: () -> Unit,
    onCellular: () -> Unit,
    onWifi: () -> Unit,
    onBluetooth: () -> Unit,
    onTorchToggle: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onRotateToggle: () -> Unit,
    onCycleRinger: () -> Unit,
    onDnd: () -> Unit,
    onBatterySaver: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenAlarms: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val s = strings()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC2090C14))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {},
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar (iOS 18 style)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0x33FFFFFF))
                        .clickable { onOpenSettings() },
                    contentAlignment = Alignment.Center
                ) {
                    IosGlyph(Glyph.SLIDERS, Color.White, size = 17.dp)
                }
                Text(
                    text = s.controlCenter,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0x33FFFFFF))
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    IosGlyph(Glyph.CLOSE, Color.White, size = 16.dp)
                }
            }

            // Row 1: Connectivity 2x2 pod + Media Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(166.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                GlassSurface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    cornerRadius = 32.dp,
                    tintOverride = Color(0x88202430),
                    lowRamMode = settings.lowRamSmoothMode
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            RoundToggle(Glyph.AIRPLANE, Color(0xFFFF9F0A), false, onAirplane)
                            RoundToggle(Glyph.CELLULAR, Color(0xFF34C759), true, onCellular)
                        }
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            RoundToggle(Glyph.WIFI, Color(0xFF0A84FF), true, onWifi)
                            RoundToggle(Glyph.BLUETOOTH, Color(0xFF0A84FF), true, onBluetooth)
                        }
                    }
                }

                GlassSurface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(32.dp))
                        .clickable { onCycleRinger() },
                    cornerRadius = 32.dp,
                    tintOverride = Color(0x88202430),
                    lowRamMode = settings.lowRamSmoothMode
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(s.mediaCardTitle, color = Color(0xD8FFFFFF), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IosGlyph(
                                if (status.isMuted) Glyph.VOLUME_MUTE else Glyph.VOLUME,
                                Color.White,
                                size = 28.dp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = when {
                                    status.isMuted -> s.silent
                                    status.isVibrate -> s.vibrate
                                    else -> s.sound
                                },
                                color = Color(0xCCFFFFFF),
                                fontSize = 12.sp
                            )
                        }
                        Text("${(status.musicVolumeFraction * 100).toInt()}%", color = Color(0xFF5AC8FA), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Row 2: Brightness & Volume tall iOS 18 pill sliders + 4 quick round controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                VerticalPillSlider(
                    value = status.brightnessFraction,
                    glyph = Glyph.BRIGHTNESS,
                    label = s.brightness,
                    onValueChange = onBrightnessChange,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                VerticalPillSlider(
                    value = status.musicVolumeFraction,
                    glyph = if (status.musicVolumeFraction <= 0.01f) Glyph.VOLUME_MUTE else Glyph.VOLUME,
                    label = s.volume,
                    onValueChange = onVolumeChange,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                Column(
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(14.dp)) {
                        LargeRoundToggle(
                            glyph = Glyph.ROTATE,
                            active = !status.autoRotateEnabled,
                            activeBg = Color(0xFFFF453A),
                            onClick = onRotateToggle,
                            modifier = Modifier.weight(1f)
                        )
                        LargeRoundToggle(
                            glyph = Glyph.MOON,
                            active = false,
                            activeBg = Color(0xFFBF5AF2),
                            onClick = onDnd,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(14.dp)) {
                        LargeRoundToggle(
                            glyph = Glyph.BATTERY,
                            active = false,
                            activeBg = Color(0xFFFFCC00),
                            onClick = onBatterySaver,
                            modifier = Modifier.weight(1f)
                        )
                        LargeRoundToggle(
                            glyph = Glyph.SPARKLES,
                            active = true,
                            activeBg = Color(0xFF5E5CE6),
                            onClick = onToggleDarkMode,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Row 3: Classic bottom iOS 18 utility buttons (Torch, Alarms, Calculator, Camera)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ControlCircleTile(Glyph.FLASHLIGHT, s.flashlight, status.isTorchOn, Color.White, Color(0xFF0A84FF), onTorchToggle, Modifier.weight(1f))
                ControlCircleTile(Glyph.CLOCK, s.alarms, false, Color.White, Color(0xFFFF9F0A), onOpenAlarms, Modifier.weight(1f))
                ControlCircleTile(Glyph.CALC, s.calculator, false, Color.White, Color(0xFFFF9F0A), onOpenCalculator, Modifier.weight(1f))
                ControlCircleTile(Glyph.CAMERA, s.camera, false, Color.White, Color(0xFF34C759), onOpenCamera, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.weight(1f))

            // Home grabber pill
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(width = 128.dp, height = 5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0x88FFFFFF))
                        .clickable { onDismiss() }
                )
            }
        }
    }
}

@Composable
private fun RoundToggle(glyph: Glyph, activeColor: Color, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(58.dp)
            .clip(CircleShape)
            .background(if (active) activeColor else Color(0x38FFFFFF))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        IosGlyph(glyph, Color.White, size = 24.dp)
    }
}

@Composable
private fun LargeRoundToggle(
    glyph: Glyph,
    active: Boolean,
    activeBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(80.dp)
            .clip(RoundedCornerShape(40.dp))
            .background(if (active) activeBg else Color(0x70242834))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        IosGlyph(glyph, Color.White, size = 26.dp)
    }
}

@Composable
private fun ControlCircleTile(
    glyph: Glyph,
    label: String,
    active: Boolean,
    activeBg: Color,
    iconTintActive: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(if (active) activeBg else Color(0x70242834)),
            contentAlignment = Alignment.Center
        ) {
            IosGlyph(glyph, if (active) iconTintActive else Color.White, size = 28.dp)
        }
        Text(label, color = Color(0xD8FFFFFF), fontSize = 11.5.sp, maxLines = 1)
    }
}

@Composable
private fun VerticalPillSlider(
    value: Float,
    glyph: Glyph,
    label: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val clamped = value.coerceIn(0.02f, 1f)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(30.dp))
            .background(Color(0x70242834))
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, dragAmount ->
                    change.consume()
                    val delta = -dragAmount / size.height.toFloat()
                    onValueChange((clamped + delta).coerceIn(0f, 1f))
                }
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(clamped)
                .background(Color(0xEBFFFFFF))
        )
        IosGlyph(
            glyph = glyph,
            color = if (clamped > 0.28f) Color(0xFF3A3A3C) else Color.White,
            size = 24.dp,
            modifier = Modifier.padding(bottom = 18.dp)
        )
    }
}
