package com.elnon.launcher.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elnon.launcher.data.AppItem
import com.elnon.launcher.data.HomeNode
import com.elnon.launcher.data.LauncherSettings
import com.elnon.launcher.data.SpotlightEngine
import com.elnon.launcher.data.SpotlightResult
import com.elnon.launcher.ui.components.AppIconArtwork
import com.elnon.launcher.ui.components.AppIconTile
import com.elnon.launcher.ui.components.GlassSurface
import com.elnon.launcher.ui.icons.Glyph
import com.elnon.launcher.ui.icons.IosGlyph
import com.elnon.launcher.ui.icons.IosIconEngine
import com.elnon.launcher.ui.theme.LocalIsArabic
import com.elnon.launcher.ui.theme.strings

@Composable
fun SpotlightSheet(
    allApps: List<AppItem>,
    folders: List<HomeNode.FolderNode>,
    suggestedApps: List<AppItem>,
    hiddenKeys: Set<String>,
    settings: LauncherSettings,
    iconEngine: IosIconEngine,
    onDismiss: () -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOpenFolder: (HomeNode.FolderNode) -> Unit,
    onQuickAction: (String) -> Unit,
    onWebSearch: (String) -> Unit
) {
    val s = strings()
    val isArabic = LocalIsArabic.current
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        try { focusRequester.requestFocus() } catch (_: Exception) {}
    }

    val results = remember(query, allApps, folders, hiddenKeys) {
        SpotlightEngine.search(query, allApps, folders, hiddenKeys)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC2090B12))
            .clickable(onClick = onDismiss)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .clickable(enabled = false) {}
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassSurface(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    cornerRadius = 15.dp,
                    tintOverride = Color(0x992D313E),
                    lowRamMode = settings.lowRamSmoothMode
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IosGlyph(Glyph.SEARCH, Color(0xCCFFFFFF), size = 17.dp)
                        Box(modifier = Modifier.weight(1f)) {
                            if (query.isEmpty()) {
                                Text(s.spotlightPlaceholder, color = Color(0xA6FFFFFF), fontSize = 15.sp, maxLines = 1)
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                                cursorBrush = SolidColor(Color(0xFF0A84FF)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequester)
                            )
                        }
                        if (query.isNotEmpty()) {
                            IosGlyph(
                                Glyph.CLOSE,
                                Color(0xCCFFFFFF),
                                size = 15.dp,
                                modifier = Modifier.clickable { query = "" }
                            )
                        }
                    }
                }
                Text(
                    text = s.cancel,
                    color = Color(0xFF5AC8FA),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onDismiss() }
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (query.isBlank()) {
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    tintOverride = Color(0x991C1F2B),
                    lowRamMode = settings.lowRamSmoothMode
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(s.suggested, color = Color(0xCCFFFFFF), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(12.dp))
                        suggestedApps.take(8).chunked(4).forEach { row ->
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
                                row.forEach { app ->
                                    AppIconTile(
                                        app = app,
                                        settings = settings.copy(largeIcons = false, showLabels = true),
                                        iconEngine = iconEngine,
                                        iconSize = 54.dp,
                                        onClick = { onLaunchApp(app) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat((4 - row.size).coerceAtLeast(0)) { Spacer(Modifier.weight(1f)) }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(results) { res ->
                        when (res) {
                            is SpotlightResult.MathAnswer -> {
                                GlassSurface(
                                    modifier = Modifier.fillMaxWidth(),
                                    cornerRadius = 18.dp,
                                    tintOverride = Color(0xBB1E222E),
                                    lowRamMode = settings.lowRamSmoothMode
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(res.expression, color = Color(0xB3FFFFFF), fontSize = 14.sp)
                                            Text(res.formattedResult, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Light)
                                        }
                                        IosGlyph(Glyph.CALC, Color(0xFFFF9F0A), size = 26.dp)
                                    }
                                }
                            }
                            is SpotlightResult.AppResult -> {
                                GlassSurface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onLaunchApp(res.app) },
                                    cornerRadius = 16.dp,
                                    tintOverride = Color(0x991C1F2B),
                                    lowRamMode = settings.lowRamSmoothMode
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        AppIconArtwork(res.app, settings.copy(largeIcons = false), iconEngine, size = 44.dp)
                                        Text(
                                            res.app.label,
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            is SpotlightResult.FolderResult -> {
                                GlassSurface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            onDismiss()
                                            onOpenFolder(res.folder)
                                        },
                                    cornerRadius = 16.dp,
                                    tintOverride = Color(0x991C1F2B),
                                    lowRamMode = settings.lowRamSmoothMode
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0x33FFFFFF)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            IosGlyph(Glyph.FOLDER, Color.White, size = 20.dp)
                                        }
                                        Text(res.folder.title, color = Color.White, fontSize = 15.5.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                            is SpotlightResult.SettingResult -> {
                                GlassSurface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onQuickAction(res.action.id) },
                                    cornerRadius = 16.dp,
                                    tintOverride = Color(0x991C1F2B),
                                    lowRamMode = settings.lowRamSmoothMode
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0x330A84FF)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            IosGlyph(Glyph.SLIDERS, Color(0xFF5AC8FA), size = 19.dp)
                                        }
                                        Column {
                                            Text(
                                                if (isArabic) res.action.titleAr else res.action.titleEn,
                                                color = Color.White,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                if (isArabic) res.action.subtitleAr else res.action.subtitleEn,
                                                color = Color(0xB3FFFFFF),
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        GlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onWebSearch(query.trim()) },
                            cornerRadius = 16.dp,
                            tintOverride = Color(0x991C1F2B),
                            lowRamMode = settings.lowRamSmoothMode
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                IosGlyph(Glyph.GLOBE, Color(0xFF5AC8FA), size = 20.dp)
                                Text(
                                    "${s.searchWeb} \"$query\"",
                                    color = Color(0xFF5AC8FA),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
