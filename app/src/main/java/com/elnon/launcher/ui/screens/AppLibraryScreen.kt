package com.elnon.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elnon.launcher.data.AppCategory
import com.elnon.launcher.data.AppItem
import com.elnon.launcher.data.LauncherSettings
import com.elnon.launcher.ui.components.AppIconArtwork
import com.elnon.launcher.ui.components.AppIconTile
import com.elnon.launcher.ui.components.GlassSurface
import com.elnon.launcher.ui.icons.Glyph
import com.elnon.launcher.ui.icons.IosGlyph
import com.elnon.launcher.ui.icons.IosIconEngine
import com.elnon.launcher.ui.theme.LocalIosPalette
import com.elnon.launcher.ui.theme.LocalIsArabic
import com.elnon.launcher.ui.theme.categoryTitle
import com.elnon.launcher.ui.theme.strings

@Composable
fun AppLibraryScreen(
    allApps: List<AppItem>,
    hiddenKeys: Set<String>,
    suggestedApps: List<AppItem>,
    settings: LauncherSettings,
    iconEngine: IosIconEngine,
    badgeCounts: Map<String, Int>,
    onLaunchApp: (AppItem) -> Unit,
    onOpenContextMenu: (AppItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = strings()
    val isArabic = LocalIsArabic.current
    val palette = LocalIosPalette.current

    var query by remember { mutableStateOf("") }
    var expandedCategory by remember { mutableStateOf<Pair<String, List<AppItem>>?>(null) }

    val visibleApps = remember(allApps, hiddenKeys) {
        allApps.filter { it.componentKey !in hiddenKeys }
    }

    val categorizedGroups = remember(visibleApps, suggestedApps) {
        val result = mutableListOf<Pair<AppCategory, List<AppItem>>>()
        if (suggestedApps.isNotEmpty()) {
            result.add(AppCategory.SUGGESTIONS to suggestedApps.take(8))
        }
        val recent = visibleApps.sortedByDescending { it.installedTimeMs }.take(8)
        if (recent.isNotEmpty()) {
            result.add(AppCategory.RECENT to recent)
        }
        val order = listOf(
            AppCategory.SOCIAL, AppCategory.UTILITIES, AppCategory.ENTERTAINMENT,
            AppCategory.PRODUCTIVITY, AppCategory.PHOTOGRAPHY, AppCategory.GAMES,
            AppCategory.SHOPPING, AppCategory.EDUCATION, AppCategory.SYSTEM, AppCategory.OTHER
        )
        val grouped = visibleApps.groupBy { it.category }
        order.forEach { cat ->
            val list = grouped[cat]
            if (!list.isNullOrEmpty()) {
                result.add(cat to list.sortedBy { it.label.lowercase() })
            }
        }
        result
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            // App Library search bar
            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                cornerRadius = 16.dp,
                tintOverride = Color(0x6E2A2D38),
                lowRamMode = settings.lowRamSmoothMode
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IosGlyph(Glyph.SEARCH, Color(0xCCFFFFFF), size = 16.dp)
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(s.appLibrary, color = Color(0xB3FFFFFF), fontSize = 15.sp)
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                            cursorBrush = SolidColor(Color.White),
                            modifier = Modifier.fillMaxWidth()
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

            Spacer(modifier = Modifier.height(14.dp))

            if (query.isNotBlank()) {
                val filtered = visibleApps
                    .filter {
                        it.label.lowercase().contains(query.trim().lowercase()) ||
                            it.packageName.lowercase().contains(query.trim().lowercase())
                    }
                    .sortedBy { it.label.lowercase() }

                if (filtered.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(s.noResults, color = palette.textOnWallpaperMuted, fontSize = 15.sp)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 84.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.componentKey }) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onLaunchApp(app) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                AppIconArtwork(app, settings.copy(largeIcons = false), iconEngine, size = 48.dp)
                                Text(
                                    text = app.label,
                                    color = palette.textOnWallpaper,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(categorizedGroups, key = { it.first.key }) { (cat, apps) ->
                        val title = categoryTitle(cat, isArabic)
                        CategoryPod(
                            title = title,
                            apps = apps,
                            settings = settings,
                            iconEngine = iconEngine,
                            onLaunchApp = onLaunchApp,
                            onExpand = { expandedCategory = title to apps }
                        )
                    }
                }
            }
        }

        // Expanded category folder modal
        expandedCategory?.let { (title, apps) ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xA6000000))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { expandedCategory = null },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.90f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {},
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    GlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp),
                        cornerRadius = 34.dp,
                        tintOverride = Color(0x7030323E),
                        lowRamMode = settings.lowRamSmoothMode
                    ) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(apps, key = { it.componentKey }) { app ->
                                AppIconTile(
                                    app = app,
                                    settings = settings.copy(largeIcons = false, showLabels = true),
                                    iconEngine = iconEngine,
                                    iconSize = 54.dp,
                                    badgeCount = badgeCounts[app.packageName] ?: 0,
                                    onClick = {
                                        expandedCategory = null
                                        onLaunchApp(app)
                                    },
                                    onLongClick = { onOpenContextMenu(app) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryPod(
    title: String,
    apps: List<AppItem>,
    settings: LauncherSettings,
    iconEngine: IosIconEngine,
    onLaunchApp: (AppItem) -> Unit,
    onExpand: () -> Unit
) {
    val palette = LocalIosPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(166.dp),
            cornerRadius = 30.dp,
            tintOverride = Color(0x66272A36),
            borderAlpha = 0.25f,
            lowRamMode = settings.lowRamSmoothMode
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PodAppSlot(apps.getOrNull(0), settings, iconEngine, onLaunchApp)
                    PodAppSlot(apps.getOrNull(1), settings, iconEngine, onLaunchApp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PodAppSlot(apps.getOrNull(2), settings, iconEngine, onLaunchApp)
                    if (apps.size == 4) {
                        PodAppSlot(apps.getOrNull(3), settings, iconEngine, onLaunchApp)
                    } else if (apps.size > 4) {
                        val mini = apps.drop(3).take(4)
                        Column(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onExpand() }
                                .padding(3.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                mini.getOrNull(0)?.let { AppIconArtwork(it, settings.copy(largeIcons = false), iconEngine, 24.dp) }
                                mini.getOrNull(1)?.let { AppIconArtwork(it, settings.copy(largeIcons = false), iconEngine, 24.dp) }
                            }
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                mini.getOrNull(2)?.let { AppIconArtwork(it, settings.copy(largeIcons = false), iconEngine, 24.dp) }
                                mini.getOrNull(3)?.let { AppIconArtwork(it, settings.copy(largeIcons = false), iconEngine, 24.dp) }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.size(60.dp))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            color = palette.textOnWallpaper,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.clickable { onExpand() }
        )
    }
}

@Composable
private fun PodAppSlot(
    app: AppItem?,
    settings: LauncherSettings,
    iconEngine: IosIconEngine,
    onLaunchApp: (AppItem) -> Unit
) {
    if (app != null) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { onLaunchApp(app) }
        ) {
            AppIconArtwork(app, settings.copy(largeIcons = false), iconEngine, size = 60.dp, useShadow = false)
        }
    } else {
        Spacer(modifier = Modifier.size(60.dp))
    }
}
