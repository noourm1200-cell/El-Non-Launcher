package com.elnon.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elnon.launcher.data.AppItem
import com.elnon.launcher.data.DeviceStatus
import com.elnon.launcher.data.GridPreset
import com.elnon.launcher.data.IconStyle
import com.elnon.launcher.data.LanguagePref
import com.elnon.launcher.data.LauncherSettings
import com.elnon.launcher.data.ThemeMode
import com.elnon.launcher.data.WallpaperId
import com.elnon.launcher.ui.icons.Glyph
import com.elnon.launcher.ui.icons.IosGlyph
import com.elnon.launcher.ui.theme.LocalIosPalette
import com.elnon.launcher.ui.theme.LocalIsArabic
import com.elnon.launcher.ui.theme.strings
import com.elnon.launcher.ui.theme.wallpaperTitle

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    status: DeviceStatus,
    hiddenApps: List<AppItem>,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onRequestDefaultHome: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotifPermission: () -> Unit,
    onRequestWriteSettings: () -> Unit,
    onPickGalleryWallpaper: () -> Unit,
    onApplyWallpaperToSystem: (WallpaperId) -> Unit,
    onUnhideApp: (String) -> Unit,
    onOpenLockPreview: () -> Unit,
    onResetLayout: () -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalIosPalette.current
    val s = strings()
    val isArabic = LocalIsArabic.current
    var showHiddenApps by remember { mutableStateOf(false) }

    val tintPresets = listOf(
        0xFF4DA3FF, 0xFF34C759, 0xFFFF9F0A, 0xFFFF453A,
        0xFFBF5AF2, 0xFF2DD4BF, 0xFFFF375F, 0xFFE5E5EA
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.settingsBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // iOS 18 Settings top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = s.settingsTitle,
                color = palette.textPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.accentBlue.copy(alpha = 0.16f))
                    .clickable { onClose() }
                    .padding(horizontal = 16.dp, vertical = 7.dp)
            ) {
                Text(s.done, color = palette.accentBlue, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Hero Default Launcher Banner
            item {
                SettingsCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onRequestDefaultHome() }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SettingsIconBadge(
                            Glyph.HOME,
                            if (status.isDefaultHome) palette.accentGreen else palette.accentBlue
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.defaultLauncherTitle, color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (status.isDefaultHome) s.defaultLauncherActive else s.defaultLauncherTap,
                                color = palette.textSecondary,
                                fontSize = 12.5.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (status.isDefaultHome) palette.accentGreen.copy(alpha = 0.18f)
                                    else palette.accentBlue
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (status.isDefaultHome) s.granted else s.grant,
                                color = if (status.isDefaultHome) palette.accentGreen else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // APPEARANCE
            item {
                SectionHeader(s.appearanceSection)
                SettingsCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(s.themeMode, color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        SegmentedPicker(
                            options = listOf(
                                ThemeMode.AUTO to s.themeAuto,
                                ThemeMode.LIGHT to s.themeLight,
                                ThemeMode.DARK to s.themeDark
                            ),
                            selected = settings.themeMode,
                            onSelect = { m -> onUpdateSettings { it.copy(themeMode = m) } }
                        )
                    }
                    RowDivider()
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(s.iconStyle, color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        SegmentedPicker(
                            options = listOf(
                                IconStyle.LIGHT to s.iconStyleLight,
                                IconStyle.DARK to s.iconStyleDark,
                                IconStyle.TINTED to s.iconStyleTinted
                            ),
                            selected = settings.iconStyle,
                            onSelect = { st -> onUpdateSettings { it.copy(iconStyle = st) } }
                        )
                        if (settings.iconStyle == IconStyle.TINTED) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                tintPresets.forEach { hex ->
                                    val selected = settings.tintColorHex == hex
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color(hex))
                                            .border(
                                                width = if (selected) 3.dp else 1.dp,
                                                color = if (selected) palette.textPrimary else Color(0x44FFFFFF),
                                                shape = CircleShape
                                            )
                                            .clickable { onUpdateSettings { it.copy(tintColorHex = hex) } }
                                    )
                                }
                            }
                        }
                    }
                    RowDivider()
                    SettingsToggleRow(s.largeIcons, Glyph.GRID, palette.accentPurple, settings.largeIcons) { v ->
                        onUpdateSettings { it.copy(largeIcons = v) }
                    }
                    RowDivider()
                    SettingsToggleRow(s.iosSystemIcons, Glyph.SPARKLES, palette.accentTeal, settings.useIosSystemIcons) { v ->
                        onUpdateSettings { it.copy(useIosSystemIcons = v) }
                    }
                    RowDivider()
                    SettingsToggleRow(s.squircleMask, Glyph.SLIDERS, palette.accentOrange, settings.squircleMaskAll) { v ->
                        onUpdateSettings { it.copy(squircleMaskAll = v) }
                    }
                }
            }

            // HOME SCREEN LAYOUT
            item {
                SectionHeader(s.homeLayoutSection)
                SettingsCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(s.gridSize, color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        SegmentedPicker(
                            options = listOf(
                                GridPreset.COMPACT_4X5 to "4×5",
                                GridPreset.IOS_4X6 to "4×6",
                                GridPreset.DENSE_5X6 to "5×6"
                            ),
                            selected = settings.gridPreset,
                            onSelect = { g -> onUpdateSettings { it.copy(gridPreset = g) } }
                        )
                    }
                    RowDivider()
                    SettingsToggleRow(s.showLabels, Glyph.INFO, palette.accentBlue, settings.showLabels) { v ->
                        onUpdateSettings { it.copy(showLabels = v) }
                    }
                    RowDivider()
                    SettingsToggleRow(s.showSearchPill, Glyph.SEARCH, palette.accentTeal, settings.showSearchPill) { v ->
                        onUpdateSettings { it.copy(showSearchPill = v) }
                    }
                    RowDivider()
                    SettingsToggleRow(s.showDynamicIsland, Glyph.MOON, Color(0xFF1F222A), settings.showDynamicIsland) { v ->
                        onUpdateSettings { it.copy(showDynamicIsland = v) }
                    }
                }
            }

            // WALLPAPERS
            item {
                SectionHeader(s.wallpaperSection)
                SettingsCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(s.chooseWallpaper, color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            WallpaperId.entries.forEach { wp ->
                                val isSel = settings.wallpaperId == wp && settings.customWallpaperUri == null
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable {
                                        onUpdateSettings { it.copy(wallpaperId = wp, customWallpaperUri = null) }
                                    }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 64.dp, height = 104.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(wallpaperSwatchBrush(wp))
                                            .border(
                                                if (isSel) 2.5.dp else 1.dp,
                                                if (isSel) palette.accentBlue else Color(0x33FFFFFF),
                                                RoundedCornerShape(14.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (wp == WallpaperId.SYSTEM) {
                                            IosGlyph(Glyph.WALLPAPER, Color.White, size = 22.dp)
                                        } else if (isSel) {
                                            IosGlyph(Glyph.CHECK, Color.White, size = 22.dp)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        wallpaperTitle(wp, isArabic),
                                        color = palette.textSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ActionChip(s.pickFromGallery, Modifier.weight(1f), palette.accentBlue) {
                                onPickGalleryWallpaper()
                            }
                            if (settings.wallpaperId != WallpaperId.SYSTEM) {
                                ActionChip(s.applyToPhone, Modifier.weight(1f), palette.accentGreen) {
                                    onApplyWallpaperToSystem(settings.wallpaperId)
                                }
                            }
                        }
                    }
                }
            }

            // APPS & LANGUAGE
            item {
                SectionHeader(s.appsSection)
                SettingsCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(s.language, color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        SegmentedPicker(
                            options = listOf(
                                LanguagePref.AUTO to s.langAuto,
                                LanguagePref.AR to s.langAr,
                                LanguagePref.EN to s.langEn
                            ),
                            selected = settings.languagePref,
                            onSelect = { lp -> onUpdateSettings { it.copy(languagePref = lp) } }
                        )
                    }
                    RowDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showHiddenApps = !showHiddenApps }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            SettingsIconBadge(Glyph.EYE_OFF, palette.accentOrange)
                            Text("${s.hiddenApps} (${hiddenApps.size})", color = palette.textPrimary, fontSize = 15.sp)
                        }
                        IosGlyph(if (showHiddenApps) Glyph.CHEVRON_DOWN else Glyph.CHEVRON_RIGHT, palette.textSecondary, size = 16.dp)
                    }
                    if (showHiddenApps) {
                        if (hiddenApps.isEmpty()) {
                            Text(
                                s.noHiddenApps,
                                color = palette.textSecondary,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                            )
                        } else {
                            hiddenApps.forEach { app ->
                                RowDivider()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(app.label, color = palette.textPrimary, fontSize = 14.sp)
                                    Text(
                                        s.unhide,
                                        color = palette.accentBlue,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.clickable { onUnhideApp(app.componentKey) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // REDMI A5 / ANDROID GO COMPATIBILITY HUB
            item {
                SectionHeader(s.goSection)
                SettingsCard {
                    SettingsToggleRow(
                        title = s.lowRamMode,
                        glyph = Glyph.SPARKLES,
                        badgeColor = palette.accentGreen,
                        checked = settings.lowRamSmoothMode,
                        subtitle = s.lowRamAutoHint
                    ) { v -> onUpdateSettings { it.copy(lowRamSmoothMode = v) } }
                    RowDivider()
                    PermissionStatusRow(
                        title = s.overlayIsland,
                        subtitle = if (status.canDrawOverlays) s.overlayAllowed else s.overlayGoNote,
                        granted = status.canDrawOverlays,
                        glyph = Glyph.PIN,
                        badgeColor = palette.accentPurple,
                        onAction = onRequestOverlayPermission
                    )
                    if (status.canDrawOverlays) {
                        RowDivider()
                        SettingsToggleRow(
                            title = s.overlayIsland,
                            glyph = Glyph.MOON,
                            badgeColor = Color(0xFF1F222A),
                            checked = settings.enableOverlayIsland
                        ) { v -> onUpdateSettings { it.copy(enableOverlayIsland = v) } }
                    }
                    RowDivider()
                    PermissionStatusRow(
                        title = s.notificationBadges,
                        subtitle = if (status.notificationListenerEnabled) s.notifAllowed else s.notifGoNote,
                        granted = status.notificationListenerEnabled,
                        glyph = Glyph.BATTERY,
                        badgeColor = palette.accentRed,
                        onAction = onRequestNotifPermission
                    )
                    RowDivider()
                    PermissionStatusRow(
                        title = s.writeSettingsPerm,
                        subtitle = if (status.canWriteSettings) s.writeSettingsAllowed else s.grant,
                        granted = status.canWriteSettings,
                        glyph = Glyph.BRIGHTNESS,
                        badgeColor = palette.accentOrange,
                        onAction = onRequestWriteSettings
                    )
                }
            }

            // TOOLS & ABOUT
            item {
                SectionHeader(s.actionsSection)
                SettingsCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenLockPreview() }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SettingsIconBadge(Glyph.LOCK, palette.accentTeal)
                        Text(s.openLockPreview, color = palette.textPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        IosGlyph(Glyph.CHEVRON_RIGHT, palette.textSecondary, size = 16.dp)
                    }
                    RowDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onResetLayout() }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SettingsIconBadge(Glyph.TRASH, palette.accentRed)
                        Text(s.resetLayout, color = palette.accentRed, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            item {
                SectionHeader(s.aboutSection)
                SettingsCard {
                    Text(
                        text = s.aboutText + (if (status.isLowRamDevice) "\n• Android Go low-RAM flag detected" else ""),
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    val palette = LocalIosPalette.current
    Text(
        text = title,
        color = palette.textSecondary,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 14.dp, bottom = 6.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    val palette = LocalIosPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.settingsCard),
        content = content
    )
}

@Composable
private fun SettingsIconBadge(glyph: Glyph, bg: Color) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        IosGlyph(glyph, Color.White, size = 17.dp)
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    glyph: Glyph,
    badgeColor: Color,
    checked: Boolean,
    subtitle: String? = null,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalIosPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsIconBadge(glyph, badgeColor)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = palette.textPrimary, fontSize = 15.sp)
            if (subtitle != null) {
                Text(subtitle, color = palette.textSecondary, fontSize = 12.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = palette.accentGreen, checkedThumbColor = Color.White)
        )
    }
}

@Composable
private fun PermissionStatusRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    glyph: Glyph,
    badgeColor: Color,
    onAction: () -> Unit
) {
    val palette = LocalIosPalette.current
    val s = strings()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAction() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsIconBadge(glyph, badgeColor)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = palette.textSecondary, fontSize = 11.5.sp, lineHeight = 15.sp)
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (granted) s.granted else s.grant,
            color = if (granted) palette.accentGreen else palette.accentBlue,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun RowDivider() {
    val palette = LocalIosPalette.current
    HorizontalDivider(
        modifier = Modifier.padding(start = 56.dp),
        thickness = 0.5.dp,
        color = palette.settingsDivider.copy(alpha = 0.5f)
    )
}

@Composable
private fun <T> SegmentedPicker(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    val palette = LocalIosPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(palette.settingsBackground)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { (value, label) ->
            val isSel = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSel) palette.settingsCard else Color.Transparent)
                    .clickable { onSelect(value) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (isSel) palette.textPrimary else palette.textSecondary,
                    fontSize = 13.sp,
                    fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ActionChip(label: String, modifier: Modifier, color: Color, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.16f))
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

private fun wallpaperSwatchBrush(id: WallpaperId): Brush = when (id) {
    WallpaperId.IOS18_AZURE -> Brush.linearGradient(listOf(Color(0xFF00C2FF), Color(0xFF3E63DD), Color(0xFFFF5CA8)))
    WallpaperId.IOS18_VIOLET -> Brush.linearGradient(listOf(Color(0xFFA855F7), Color(0xFFEC4899), Color(0xFF1E1B4B)))
    WallpaperId.IOS18_TITANIUM_DESERT -> Brush.linearGradient(listOf(Color(0xFFE8C69F), Color(0xFFA66B3E), Color(0xFF23150E)))
    WallpaperId.IOS18_TEAL -> Brush.linearGradient(listOf(Color(0xFF2DD4BF), Color(0xFF0EA5E9), Color(0xFF062C30)))
    WallpaperId.IOS18_LIGHT_PEARL -> Brush.linearGradient(listOf(Color(0xFFF5F7FB), Color(0xFFBFDBFE), Color(0xFFFBCFE8)))
    WallpaperId.IOS18_MIDNIGHT -> Brush.linearGradient(listOf(Color(0xFF0B1120), Color(0xFF1E3A8A), Color(0xFF020308)))
    WallpaperId.IOS18_SUNSET -> Brush.linearGradient(listOf(Color(0xFFFF7A18), Color(0xFFFF375F), Color(0xFF2B0B1E)))
    WallpaperId.SYSTEM -> Brush.linearGradient(listOf(Color(0xFF3A3A3C), Color(0xFF1C1C1E)))
}
