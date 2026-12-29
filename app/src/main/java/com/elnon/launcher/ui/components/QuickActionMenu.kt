package com.elnon.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elnon.launcher.data.AppItem
import com.elnon.launcher.data.AppRepository
import com.elnon.launcher.data.HomeNode
import com.elnon.launcher.data.LauncherSettings
import com.elnon.launcher.ui.icons.Glyph
import com.elnon.launcher.ui.icons.IosGlyph
import com.elnon.launcher.ui.icons.IosIconEngine
import com.elnon.launcher.ui.theme.LocalIosPalette
import com.elnon.launcher.ui.theme.strings

@Composable
fun QuickActionMenuModal(
    app: AppItem,
    settings: LauncherSettings,
    iconEngine: IosIconEngine,
    isInDock: Boolean,
    hasNodeOnGrid: Boolean,
    onDismiss: () -> Unit,
    onPinOrUnpinDock: () -> Unit,
    onCreateFolder: () -> Unit,
    onMoveToFolder: () -> Unit,
    onMoveNextPage: () -> Unit,
    onEditHome: () -> Unit,
    onHideApp: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    val palette = LocalIosPalette.current
    val s = strings()
    val isVirtual = app.activityName == AppRepository.VIRTUAL_SETTINGS_ACTIVITY

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x88000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {},
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppIconArtwork(app, settings, iconEngine, size = 72.dp, useShadow = true)
            Spacer(modifier = Modifier.height(10.dp))
            Text(app.label, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(18.dp))

            GlassSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                tintOverride = if (palette.isDark) Color(0xEA24262E) else Color(0xF0F7F7FA),
                lowRamMode = settings.lowRamSmoothMode
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    MenuRow(s.editHomeScreen, Glyph.GRID, palette.textPrimary, onEditHome)
                    MenuDivider(palette.settingsDivider)
                    MenuRow(if (isInDock) s.removeFromDock else s.moveToDock, Glyph.PIN, palette.textPrimary, onPinOrUnpinDock)
                    MenuDivider(palette.settingsDivider)
                    MenuRow(s.createFolder, Glyph.FOLDER, palette.textPrimary, onCreateFolder)
                    MenuDivider(palette.settingsDivider)
                    MenuRow(s.moveToFolder, Glyph.PLUS, palette.textPrimary, onMoveToFolder)
                    if (hasNodeOnGrid) {
                        MenuDivider(palette.settingsDivider)
                        MenuRow(s.swapNextPage, Glyph.CHEVRON_RIGHT, palette.textPrimary, onMoveNextPage)
                    }
                    if (!isVirtual) {
                        MenuDivider(palette.settingsDivider)
                        MenuRow(s.appInfo, Glyph.INFO, palette.textPrimary, onAppInfo)
                        MenuDivider(palette.settingsDivider)
                        MenuRow(s.hide, Glyph.EYE_OFF, palette.accentOrange, onHideApp)
                        if (!app.isSystemApp) {
                            MenuDivider(palette.settingsDivider)
                            MenuRow(s.uninstall, Glyph.TRASH, palette.accentRed, onUninstall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuRow(label: String, glyph: Glyph, color: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = color, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.width(12.dp))
        IosGlyph(glyph, color, size = 18.dp)
    }
}

@Composable
private fun MenuDivider(color: Color) {
    HorizontalDivider(thickness = 0.5.dp, color = color.copy(alpha = 0.45f))
}

@Composable
fun ChooseFolderDialog(
    folders: List<HomeNode.FolderNode>,
    onDismiss: () -> Unit,
    onCreateNew: () -> Unit,
    onPick: (HomeNode.FolderNode) -> Unit
) {
    val palette = LocalIosPalette.current
    val s = strings()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x88000000))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {},
            cornerRadius = 20.dp,
            tintOverride = if (palette.isDark) Color(0xF024262E) else Color(0xF5FFFFFF)
        ) {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                    s.chooseTargetFolder,
                    color = palette.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
                MenuDivider(palette.settingsDivider)
                MenuRow(s.createFolder, Glyph.PLUS, palette.accentBlue, onCreateNew)
                folders.forEach { folder ->
                    MenuDivider(palette.settingsDivider)
                    MenuRow("${folder.title} (${folder.componentKeys.size})", Glyph.FOLDER, palette.textPrimary) {
                        onPick(folder)
                    }
                }
            }
        }
    }
}
