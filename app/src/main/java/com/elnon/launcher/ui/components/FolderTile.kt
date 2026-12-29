package com.elnon.launcher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elnon.launcher.data.AppItem
import com.elnon.launcher.data.HomeNode
import com.elnon.launcher.data.LauncherSettings
import com.elnon.launcher.ui.icons.Glyph
import com.elnon.launcher.ui.icons.IosGlyph
import com.elnon.launcher.ui.icons.IosIconEngine
import com.elnon.launcher.ui.theme.LocalIosPalette
import com.elnon.launcher.ui.theme.strings

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderTile(
    folder: HomeNode.FolderNode,
    appsByKey: Map<String, AppItem>,
    settings: LauncherSettings,
    iconEngine: IosIconEngine,
    iconSize: Dp = 60.dp,
    showLabel: Boolean = settings.showLabels && !settings.largeIcons,
    isEditMode: Boolean = false,
    jiggleSeed: Int = 0,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalIosPalette.current
    val effectiveSize = if (settings.largeIcons) iconSize + 8.dp else iconSize
    val previewApps = folder.componentKeys.mapNotNull { appsByKey[it] }.take(9)

    val rotation = if (isEditMode && !settings.lowRamSmoothMode) {
        val t = rememberInfiniteTransition(label = "fj_$jiggleSeed")
        val a by t.animateFloat(
            initialValue = -1.5f,
            targetValue = 1.5f,
            animationSpec = infiniteRepeatable(tween(155), RepeatMode.Reverse),
            label = "fa"
        )
        if (jiggleSeed % 2 == 0) a else -a
    } else 0f

    Column(
        modifier = modifier
            .graphicsLayer { rotationZ = rotation }
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GlassSurface(
            modifier = Modifier.size(effectiveSize),
            cornerRadius = effectiveSize * 0.24f,
            tintOverride = Color(0x55FFFFFF),
            borderAlpha = 0.30f,
            lowRamMode = settings.lowRamSmoothMode
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(effectiveSize * 0.11f),
                verticalArrangement = Arrangement.spacedBy(effectiveSize * 0.055f)
            ) {
                val miniSize = effectiveSize * 0.22f
                for (r in 0 until 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(effectiveSize * 0.055f)
                    ) {
                        for (c in 0 until 3) {
                            val idx = r * 3 + c
                            val app = previewApps.getOrNull(idx)
                            if (app != null) {
                                AppIconArtwork(
                                    app = app,
                                    settings = settings,
                                    iconEngine = iconEngine,
                                    size = miniSize,
                                    useShadow = false
                                )
                            } else {
                                Spacer(modifier = Modifier.size(miniSize))
                            }
                        }
                    }
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = folder.title,
                color = palette.textOnWallpaper,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = effectiveSize + 18.dp)
            )
        }
    }
}

@Composable
fun FolderOverlayModal(
    folder: HomeNode.FolderNode,
    appsByKey: Map<String, AppItem>,
    settings: LauncherSettings,
    iconEngine: IosIconEngine,
    badgeCounts: Map<String, Int>,
    onDismiss: () -> Unit,
    onRename: (String) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onRemoveAppFromFolder: (String) -> Unit
) {
    val s = strings()
    var titleText by remember(folder.id, folder.title) { mutableStateOf(folder.title) }
    val apps = folder.componentKeys.mapNotNull { appsByKey[it] }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onRename(titleText)
                onDismiss()
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {},
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Editable iOS folder title
            BasicTextField(
                value = titleText,
                onValueChange = { titleText = it.take(24) },
                singleLine = true,
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp)
            )

            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp),
                cornerRadius = 36.dp,
                tintOverride = Color(0x6630323C),
                borderAlpha = 0.35f,
                lowRamMode = settings.lowRamSmoothMode
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(apps, key = { it.componentKey }) { app ->
                        Box(contentAlignment = Alignment.TopEnd) {
                            AppIconTile(
                                app = app,
                                settings = settings.copy(largeIcons = false, showLabels = true),
                                iconEngine = iconEngine,
                                iconSize = 62.dp,
                                showLabel = true,
                                badgeCount = badgeCounts[app.packageName] ?: 0,
                                onClick = {
                                    onRename(titleText)
                                    onLaunchApp(app)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x55FFFFFF))
                                    .clickable { onRemoveAppFromFolder(app.componentKey) },
                                contentAlignment = Alignment.Center
                            ) {
                                IosGlyph(Glyph.MINUS, Color.White, size = 11.dp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            GlassSurface(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .clickable {
                        onRename(titleText)
                        onDismiss()
                    },
                cornerRadius = 22.dp,
                tintOverride = Color(0x44FFFFFF),
                lowRamMode = settings.lowRamSmoothMode
            ) {
                Text(
                    text = s.done,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                )
            }
        }
    }
}
