package com.elnon.launcher.ui.screens

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.elnon.launcher.data.AppItem
import com.elnon.launcher.data.DeviceStatus
import com.elnon.launcher.data.HomeNode
import com.elnon.launcher.data.LauncherSettings
import com.elnon.launcher.ui.components.AppIconTile
import com.elnon.launcher.ui.components.FolderTile
import com.elnon.launcher.ui.components.IosWidgetCard
import com.elnon.launcher.ui.icons.IosIconEngine
import kotlin.math.roundToInt

@Composable
fun HomePageContent(
    pageIndex: Int,
    nodes: List<HomeNode>,
    appsByKey: Map<String, AppItem>,
    settings: LauncherSettings,
    status: DeviceStatus,
    iconEngine: IosIconEngine,
    badgeCounts: Map<String, Int>,
    isEditMode: Boolean,
    onEnterEditMode: () -> Unit,
    onExitEditMode: () -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOpenFolder: (HomeNode.FolderNode) -> Unit,
    onOpenContextMenu: (AppItem, String) -> Unit,
    onRemoveNode: (String) -> Unit,
    onHideApp: (String) -> Unit,
    onMoveOrMerge: (String, Int, Int) -> Unit,
    onTorchToggle: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenAlarms: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cols = settings.gridPreset.columns
    val rows = settings.gridPreset.rows
    val density = LocalDensity.current

    var draggingNodeId by remember { mutableStateOf<String?>(null) }
    var dragDelta by remember { mutableStateOf(Offset.Zero) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(isEditMode) {
                detectTapGestures(
                    onTap = { if (isEditMode) onExitEditMode() },
                    onLongPress = { onEnterEditMode() }
                )
            }
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        val cellWidth = maxWidth / cols
        val cellHeight = maxHeight / rows
        val cellWidthPx = with(density) { cellWidth.toPx() }
        val cellHeightPx = with(density) { cellHeight.toPx() }
        val iconSize = (minOf(cellWidth, cellHeight) * 0.68f).coerceIn(46.dp, 64.dp)

        nodes.forEachIndexed { idx, node ->
            when (node) {
                is HomeNode.WidgetNode -> {
                    val spanX = node.widgetType.spanX.coerceAtMost(cols)
                    val spanY = node.widgetType.spanY.coerceAtMost(rows)
                    val x = cellWidth * node.col.coerceIn(0, (cols - spanX).coerceAtLeast(0))
                    val y = cellHeight * node.row.coerceIn(0, (rows - spanY).coerceAtLeast(0))
                    val w = cellWidth * spanX
                    val h = cellHeight * spanY

                    IosWidgetCard(
                        type = node.widgetType,
                        status = status,
                        lowRamMode = settings.lowRamSmoothMode,
                        isEditMode = isEditMode,
                        onRemove = { onRemoveNode(node.id) },
                        onTorchToggle = onTorchToggle,
                        onOpenWifi = onOpenWifi,
                        onOpenCamera = onOpenCamera,
                        onOpenAlarms = onOpenAlarms,
                        onOpenSettings = onOpenSettings,
                        modifier = Modifier
                            .offset(x = x, y = y)
                            .size(width = w, height = h)
                            .padding(6.dp)
                    )
                }

                is HomeNode.AppShortcut -> {
                    val app = appsByKey[node.componentKey] ?: return@forEachIndexed
                    val isDragging = draggingNodeId == node.id
                    val baseX = cellWidthPx * node.col.coerceIn(0, cols - 1)
                    val baseY = cellHeightPx * node.row.coerceIn(0, rows - 1)

                    Box(
                        modifier = Modifier
                            .zIndex(if (isDragging) 10f else 1f)
                            .offset {
                                IntOffset(
                                    (baseX + if (isDragging) dragDelta.x else 0f).roundToInt(),
                                    (baseY + if (isDragging) dragDelta.y else 0f).roundToInt()
                                )
                            }
                            .size(cellWidth, cellHeight)
                            .graphicsLayer {
                                if (isDragging) {
                                    scaleX = 1.12f
                                    scaleY = 1.12f
                                    alpha = 0.92f
                                }
                            }
                            .pointerInput(node.id, node.row, node.col, isEditMode) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggingNodeId = node.id
                                        dragDelta = Offset.Zero
                                        if (!isEditMode) {
                                            onEnterEditMode()
                                        }
                                    },
                                    onDragEnd = {
                                        val finalCol = ((baseX + dragDelta.x + cellWidthPx / 2f) / cellWidthPx).toInt().coerceIn(0, cols - 1)
                                        val finalRow = ((baseY + dragDelta.y + cellHeightPx / 2f) / cellHeightPx).toInt().coerceIn(0, rows - 1)
                                        val moved = finalCol != node.col || finalRow != node.row
                                        draggingNodeId = null
                                        dragDelta = Offset.Zero
                                        if (moved) {
                                            onMoveOrMerge(node.id, finalRow, finalCol)
                                        } else {
                                            onOpenContextMenu(app, node.id)
                                        }
                                    },
                                    onDragCancel = {
                                        draggingNodeId = null
                                        dragDelta = Offset.Zero
                                    },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        dragDelta += amount
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        AppIconTile(
                            app = app,
                            settings = settings,
                            iconEngine = iconEngine,
                            iconSize = iconSize,
                            badgeCount = badgeCounts[app.packageName] ?: 0,
                            isEditMode = isEditMode,
                            jiggleSeed = idx + pageIndex * 11,
                            onClick = {
                                if (isEditMode) onOpenContextMenu(app, node.id) else onLaunchApp(app)
                            },
                            onLongClick = { onOpenContextMenu(app, node.id) },
                            onRemoveClick = { onHideApp(app.componentKey) }
                        )
                    }
                }

                is HomeNode.FolderNode -> {
                    val isDragging = draggingNodeId == node.id
                    val baseX = cellWidthPx * node.col.coerceIn(0, cols - 1)
                    val baseY = cellHeightPx * node.row.coerceIn(0, rows - 1)

                    Box(
                        modifier = Modifier
                            .zIndex(if (isDragging) 10f else 1f)
                            .offset {
                                IntOffset(
                                    (baseX + if (isDragging) dragDelta.x else 0f).roundToInt(),
                                    (baseY + if (isDragging) dragDelta.y else 0f).roundToInt()
                                )
                            }
                            .size(cellWidth, cellHeight)
                            .pointerInput(node.id, node.row, node.col, isEditMode) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggingNodeId = node.id
                                        dragDelta = Offset.Zero
                                        if (!isEditMode) onEnterEditMode()
                                    },
                                    onDragEnd = {
                                        val finalCol = ((baseX + dragDelta.x + cellWidthPx / 2f) / cellWidthPx).toInt().coerceIn(0, cols - 1)
                                        val finalRow = ((baseY + dragDelta.y + cellHeightPx / 2f) / cellHeightPx).toInt().coerceIn(0, rows - 1)
                                        draggingNodeId = null
                                        dragDelta = Offset.Zero
                                        if (finalCol != node.col || finalRow != node.row) {
                                            onMoveOrMerge(node.id, finalRow, finalCol)
                                        }
                                    },
                                    onDragCancel = {
                                        draggingNodeId = null
                                        dragDelta = Offset.Zero
                                    },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        dragDelta += amount
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        FolderTile(
                            folder = node,
                            appsByKey = appsByKey,
                            settings = settings,
                            iconEngine = iconEngine,
                            iconSize = iconSize,
                            isEditMode = isEditMode,
                            jiggleSeed = idx + pageIndex * 7,
                            onClick = { onOpenFolder(node) },
                            onLongClick = { onEnterEditMode() }
                        )
                    }
                }
            }
        }
    }
}
