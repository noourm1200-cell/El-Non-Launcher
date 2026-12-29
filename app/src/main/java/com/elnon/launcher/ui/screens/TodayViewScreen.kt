package com.elnon.launcher.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import com.elnon.launcher.data.AppItem
import com.elnon.launcher.data.DeviceStatus
import com.elnon.launcher.data.LauncherSettings
import com.elnon.launcher.data.WidgetType
import com.elnon.launcher.ui.components.AppIconTile
import com.elnon.launcher.ui.components.GlassSurface
import com.elnon.launcher.ui.components.IosWidgetCard
import com.elnon.launcher.ui.icons.Glyph
import com.elnon.launcher.ui.icons.IosGlyph
import com.elnon.launcher.ui.icons.IosIconEngine
import com.elnon.launcher.ui.theme.strings

@Composable
fun TodayViewScreen(
    suggestedApps: List<AppItem>,
    settings: LauncherSettings,
    status: DeviceStatus,
    iconEngine: IosIconEngine,
    badgeCounts: Map<String, Int>,
    onLaunchApp: (AppItem) -> Unit,
    onOpenSpotlight: () -> Unit,
    onTorchToggle: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenAlarms: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLockPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = strings()
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(21.dp))
                    .clickable { onOpenSpotlight() },
                cornerRadius = 21.dp,
                tintOverride = Color(0x66FFFFFF),
                lowRamMode = settings.lowRamSmoothMode
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    IosGlyph(Glyph.SEARCH, Color(0xE6FFFFFF), size = 16.dp)
                    Text(
                        text = "  ${s.search}",
                        color = Color(0xE6FFFFFF),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        item {
            IosWidgetCard(
                type = WidgetType.SMART_GREETING,
                status = status,
                lowRamMode = settings.lowRamSmoothMode,
                isEditMode = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IosWidgetCard(
                    type = WidgetType.CLOCK_ANALOG,
                    status = status,
                    lowRamMode = settings.lowRamSmoothMode,
                    isEditMode = false,
                    onOpenAlarms = onOpenAlarms,
                    modifier = Modifier
                        .weight(1f)
                        .height(152.dp)
                )
                IosWidgetCard(
                    type = WidgetType.CALENDAR,
                    status = status,
                    lowRamMode = settings.lowRamSmoothMode,
                    isEditMode = false,
                    modifier = Modifier
                        .weight(1f)
                        .height(152.dp)
                )
            }
        }

        item {
            IosWidgetCard(
                type = WidgetType.DEVICE_STATUS,
                status = status,
                lowRamMode = settings.lowRamSmoothMode,
                isEditMode = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
            )
        }

        item {
            IosWidgetCard(
                type = WidgetType.QUICK_CONTROLS,
                status = status,
                lowRamMode = settings.lowRamSmoothMode,
                isEditMode = false,
                onTorchToggle = onTorchToggle,
                onOpenWifi = onOpenWifi,
                onOpenCamera = onOpenCamera,
                onOpenSettings = onOpenSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            )
        }

        item {
            GlassSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp,
                tintOverride = Color(0x9E191B24),
                lowRamMode = settings.lowRamSmoothMode
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(s.suggested, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(12.dp))
                    val rows = suggestedApps.take(8).chunked(4)
                    rows.forEach { rowApps ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            rowApps.forEach { app ->
                                AppIconTile(
                                    app = app,
                                    settings = settings.copy(largeIcons = false, showLabels = true),
                                    iconEngine = iconEngine,
                                    iconSize = 52.dp,
                                    badgeCount = badgeCounts[app.packageName] ?: 0,
                                    onClick = { onLaunchApp(app) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat((4 - rowApps.size).coerceAtLeast(0)) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        item {
            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onOpenLockPreview() },
                cornerRadius = 22.dp,
                tintOverride = Color(0x88242838),
                lowRamMode = settings.lowRamSmoothMode
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IosGlyph(Glyph.LOCK, Color(0xFF5AC8FA), size = 18.dp)
                        Text(s.openLockPreview, color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                    }
                    IosGlyph(Glyph.CHEVRON_RIGHT, Color(0xAAFFFFFF), size = 16.dp)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(84.dp)) }
    }
}
