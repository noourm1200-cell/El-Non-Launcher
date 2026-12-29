package com.elnon.launcher.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elnon.launcher.data.HomeNode
import com.elnon.launcher.data.WallpaperId
import com.elnon.launcher.ui.components.AppIconTile
import com.elnon.launcher.ui.components.ChooseFolderDialog
import com.elnon.launcher.ui.components.DynamicIslandPill
import com.elnon.launcher.ui.components.FolderOverlayModal
import com.elnon.launcher.ui.components.GlassSurface
import com.elnon.launcher.ui.components.QuickActionMenuModal
import com.elnon.launcher.ui.icons.Glyph
import com.elnon.launcher.ui.icons.IosGlyph
import com.elnon.launcher.ui.state.LauncherController
import com.elnon.launcher.ui.theme.LocalIosPalette
import com.elnon.launcher.ui.theme.strings
import com.elnon.launcher.ui.wallpaper.IosWallpapers
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherRootScreen(
    controller: LauncherController,
    activity: Activity?,
    onPickGalleryWallpaper: () -> Unit,
    registerHomeReset: (() -> Unit) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalIosPalette.current
    val s = strings()
    val scope = rememberCoroutineScope()

    val layout = controller.layout
    val settings = layout.settings
    val status = controller.deviceStatus
    val badgeCounts by controller.badgeCounts.collectAsState()

    // Pager layout: index 0 = Today View, 1..pageCount = Home Pages, pageCount+1 = App Library
    val homePageCount = layout.pageCount.coerceAtLeast(1)
    val totalPagerPages = homePageCount + 2
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { totalPagerPages })

    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage in 1..homePageCount) {
            controller.activeHomePage = pagerState.currentPage - 1
        }
    }

    LaunchedEffect(Unit) {
        registerHomeReset {
            scope.launch {
                pagerState.animateScrollToPage(1)
            }
        }
    }

    val wallpaperBitmap = remember(settings.wallpaperId, settings.customWallpaperUri) {
        IosWallpapers.renderWallpaper(context, settings.wallpaperId, settings.customWallpaperUri)
            ?.asImageBitmap()
    }

    val folders = remember(layout.nodes) {
        layout.nodes.filterIsInstance<HomeNode.FolderNode>()
    }
    val suggested = remember(controller.allApps, layout.hiddenKeys, layout.launchCounts, layout.lastLaunchedAt) {
        controller.suggestedApps(8)
    }
    val hiddenApps = remember(controller.allApps, layout.hiddenKeys) {
        controller.allApps.filter { it.componentKey in layout.hiddenKeys }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (settings.wallpaperId == WallpaperId.SYSTEM && settings.customWallpaperUri == null) {
                    Modifier.background(Color.Transparent)
                } else {
                    Modifier.background(Color(0xFF060A14))
                }
            )
    ) {
        // Wallpaper layer
        if (wallpaperBitmap != null) {
            Image(
                bitmap = wallpaperBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Main gesture-aware launcher area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .pointerInput(controller.isEditMode) {
                    var totalDragY = 0f
                    var startX = 0f
                    detectVerticalDragGestures(
                        onDragStart = { offset ->
                            totalDragY = 0f
                            startX = offset.x
                        },
                        onVerticalDrag = { _, dragAmount ->
                            totalDragY += dragAmount
                        },
                        onDragEnd = {
                            if (totalDragY > 110f && !controller.isEditMode) {
                                // Pull down on right 40% opens iOS 18 Control Center, elsewhere Spotlight!
                                val isRightSide = startX > size.width * 0.60f
                                if (isRightSide) {
                                    controller.refreshStatus(activity)
                                    controller.isControlCenterOpen = true
                                } else {
                                    controller.isSpotlightOpen = true
                                }
                            }
                        }
                    )
                }
        ) {
            // Top compact Dynamic Island + Edit Mode controls bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (controller.isEditMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassSurface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { controller.isWidgetPickerOpen = true },
                                cornerRadius = 16.dp,
                                tintOverride = Color(0x70FFFFFF),
                                lowRamMode = settings.lowRamSmoothMode
                            ) {
                                Text(
                                    "+ ${s.addWidget}",
                                    color = Color(0xFF111216),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            GlassSurface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { controller.addEmptyPage() },
                                cornerRadius = 16.dp,
                                tintOverride = Color(0x55FFFFFF),
                                lowRamMode = settings.lowRamSmoothMode
                            ) {
                                Text(
                                    "+",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        GlassSurface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { controller.isEditMode = false },
                            cornerRadius = 16.dp,
                            tintOverride = Color(0x99FFFFFF),
                            lowRamMode = settings.lowRamSmoothMode
                        ) {
                            Text(
                                s.done,
                                color = Color(0xFF111216),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Subtle left tap area to open Today/Lock or Settings quickly
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable { controller.isSettingsOpen = true },
                            contentAlignment = Alignment.Center
                        ) {
                            IosGlyph(Glyph.SLIDERS, palette.textOnWallpaper.copy(alpha = 0.7f), size = 15.dp)
                        }

                        if (settings.showDynamicIsland) {
                            DynamicIslandPill(
                                status = status,
                                transientEvent = controller.transientIslandEvent,
                                onClick = {
                                    controller.refreshStatus(activity)
                                    controller.isControlCenterOpen = true
                                }
                            )
                        } else {
                            Spacer(modifier = Modifier.size(30.dp))
                        }

                        // Top-right tap target for Control Center
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable {
                                    controller.refreshStatus(activity)
                                    controller.isControlCenterOpen = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            IosGlyph(Glyph.GRID, palette.textOnWallpaper.copy(alpha = 0.7f), size = 15.dp)
                        }
                    }
                }
            }

            // Horizontal Pager: [Today View] | [Home Pages...] | [App Library]
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { pagerIndex ->
                when (pagerIndex) {
                    0 -> TodayViewScreen(
                        suggestedApps = suggested,
                        settings = settings,
                        status = status,
                        iconEngine = controller.iconEngine,
                        badgeCounts = badgeCounts,
                        onLaunchApp = { controller.launchApp(it) },
                        onOpenSpotlight = { controller.isSpotlightOpen = true },
                        onTorchToggle = { controller.toggleTorch() },
                        onOpenWifi = { controller.deviceRepo.openWifiPanel() },
                        onOpenCamera = { controller.deviceRepo.openCamera() },
                        onOpenAlarms = { controller.deviceRepo.openAlarms() },
                        onOpenSettings = { controller.isSettingsOpen = true },
                        onOpenLockPreview = { controller.isLockScreenOpen = true }
                    )

                    totalPagerPages - 1 -> AppLibraryScreen(
                        allApps = controller.allApps,
                        hiddenKeys = layout.hiddenKeys,
                        suggestedApps = suggested,
                        settings = settings,
                        iconEngine = controller.iconEngine,
                        badgeCounts = badgeCounts,
                        onLaunchApp = { controller.launchApp(it) },
                        onOpenContextMenu = { app ->
                            controller.contextMenuApp = app
                            controller.contextMenuNodeId = null
                            controller.contextMenuInDock = app.componentKey in layout.dockKeys
                        }
                    )

                    else -> {
                        val homeIdx = pagerIndex - 1
                        val pageNodes = remember(layout.nodes, homeIdx) {
                            layout.nodes.filter { LauncherController.nodePage(it) == homeIdx }
                        }
                        HomePageContent(
                            pageIndex = homeIdx,
                            nodes = pageNodes,
                            appsByKey = controller.appsByKey,
                            settings = settings,
                            status = status,
                            iconEngine = controller.iconEngine,
                            badgeCounts = badgeCounts,
                            isEditMode = controller.isEditMode,
                            onEnterEditMode = { controller.isEditMode = true },
                            onExitEditMode = { controller.isEditMode = false },
                            onLaunchApp = { controller.launchApp(it) },
                            onOpenFolder = { controller.openFolderId = it.id },
                            onOpenContextMenu = { app, nodeId ->
                                controller.contextMenuApp = app
                                controller.contextMenuNodeId = nodeId
                                controller.contextMenuInDock = false
                            },
                            onRemoveNode = { controller.removeNode(it) },
                            onHideApp = { controller.hideApp(it) },
                            onMoveOrMerge = { id, r, c -> controller.swapOrMoveNodeOnPage(id, r, c) },
                            onTorchToggle = { controller.toggleTorch() },
                            onOpenWifi = { controller.deviceRepo.openWifiPanel() },
                            onOpenCamera = { controller.deviceRepo.openCamera() },
                            onOpenAlarms = { controller.deviceRepo.openAlarms() },
                            onOpenSettings = { controller.isSettingsOpen = true }
                        )
                    }
                }
            }

            // Bottom Search Pill + Page Dots + iOS 18 Dock (shown on home pages)
            val isHomePage = pagerState.currentPage in 1..homePageCount
            if (isHomePage) {
                if (settings.showSearchPill) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassSurface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { controller.isSpotlightOpen = true },
                            cornerRadius = 18.dp,
                            tintOverride = Color(0x55FFFFFF),
                            borderAlpha = 0.25f,
                            lowRamMode = settings.lowRamSmoothMode
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                IosGlyph(Glyph.SEARCH, Color(0xEBFFFFFF), size = 12.dp)
                                Text(s.search, color = Color(0xEBFFFFFF), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(homePageCount) { idx ->
                            val selected = pagerState.currentPage == idx + 1
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(if (selected) 8.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) Color.White else Color(0x66FFFFFF))
                            )
                        }
                    }
                }

                // Frosted Glass Dock
                GlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .height(86.dp),
                    cornerRadius = 32.dp,
                    tintOverride = palette.dockSurface,
                    borderAlpha = 0.30f,
                    lowRamMode = settings.lowRamSmoothMode
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        layout.dockKeys.take(4).forEachIndexed { idx, key ->
                            val app = controller.appsByKey[key]
                            if (app != null) {
                                AppIconTile(
                                    app = app,
                                    settings = settings.copy(showLabels = false),
                                    iconEngine = controller.iconEngine,
                                    iconSize = 58.dp,
                                    showLabel = false,
                                    badgeCount = badgeCounts[app.packageName] ?: 0,
                                    isEditMode = controller.isEditMode,
                                    jiggleSeed = idx + 31,
                                    onClick = {
                                        if (controller.isEditMode) {
                                            controller.contextMenuApp = app
                                            controller.contextMenuNodeId = null
                                            controller.contextMenuInDock = true
                                        } else {
                                            controller.launchApp(app)
                                        }
                                    },
                                    onLongClick = {
                                        controller.contextMenuApp = app
                                        controller.contextMenuNodeId = null
                                        controller.contextMenuInDock = true
                                    },
                                    onRemoveClick = { controller.unpinFromDock(app.componentKey) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        // Open Folder Modal
        controller.openFolderId?.let { fId ->
            folders.firstOrNull { it.id == fId }?.let { folder ->
                FolderOverlayModal(
                    folder = folder,
                    appsByKey = controller.appsByKey,
                    settings = settings,
                    iconEngine = controller.iconEngine,
                    badgeCounts = badgeCounts,
                    onDismiss = { controller.openFolderId = null },
                    onRename = { newTitle -> controller.renameFolder(folder.id, newTitle) },
                    onLaunchApp = { controller.launchApp(it) },
                    onRemoveAppFromFolder = { key -> controller.removeAppFromFolder(folder.id, key) }
                )
            }
        }

        // Quick Action Context Menu
        controller.contextMenuApp?.let { app ->
            QuickActionMenuModal(
                app = app,
                settings = settings,
                iconEngine = controller.iconEngine,
                isInDock = controller.contextMenuInDock,
                hasNodeOnGrid = controller.contextMenuNodeId != null,
                onDismiss = { controller.contextMenuApp = null },
                onPinOrUnpinDock = {
                    if (controller.contextMenuInDock) controller.unpinFromDock(app.componentKey)
                    else controller.pinToDock(app.componentKey, s.dockFullHint)
                    controller.contextMenuApp = null
                },
                onCreateFolder = {
                    controller.createFolderWithApp(app, s.newFolderName)
                    controller.contextMenuApp = null
                },
                onMoveToFolder = {
                    controller.folderTargetApp = app
                    controller.contextMenuApp = null
                },
                onMoveNextPage = {
                    controller.contextMenuNodeId?.let { controller.moveNodeToNextPage(it) }
                    controller.contextMenuApp = null
                },
                onEditHome = {
                    controller.isEditMode = true
                    controller.contextMenuApp = null
                },
                onHideApp = {
                    controller.hideApp(app.componentKey)
                    controller.contextMenuApp = null
                },
                onAppInfo = {
                    controller.appRepo.openAppInfo(app.packageName)
                    controller.contextMenuApp = null
                },
                onUninstall = {
                    controller.appRepo.uninstallApp(app.packageName)
                    controller.contextMenuApp = null
                }
            )
        }

        // Choose folder picker dialog
        controller.folderTargetApp?.let { targetApp ->
            ChooseFolderDialog(
                folders = folders,
                onDismiss = { controller.folderTargetApp = null },
                onCreateNew = {
                    controller.createFolderWithApp(targetApp, s.newFolderName)
                    controller.folderTargetApp = null
                },
                onPick = { f ->
                    controller.moveAppIntoFolder(targetApp.componentKey, f.id)
                    controller.folderTargetApp = null
                }
            )
        }

        // Spotlight Overlay
        AnimatedVisibility(
            visible = controller.isSpotlightOpen,
            enter = fadeIn() + slideInVertically { -it / 4 },
            exit = fadeOut() + slideOutVertically { -it / 4 }
        ) {
            SpotlightSheet(
                allApps = controller.allApps,
                folders = folders,
                suggestedApps = suggested,
                hiddenKeys = layout.hiddenKeys,
                settings = settings,
                iconEngine = controller.iconEngine,
                onDismiss = { controller.isSpotlightOpen = false },
                onLaunchApp = { controller.launchApp(it) },
                onOpenFolder = { controller.openFolderId = it.id },
                onQuickAction = { id ->
                    controller.isSpotlightOpen = false
                    when (id) {
                        "open_settings", "open_wallpapers" -> controller.isSettingsOpen = true
                        "open_control_center" -> {
                            controller.refreshStatus(activity)
                            controller.isControlCenterOpen = true
                        }
                        "open_lock_preview" -> controller.isLockScreenOpen = true
                        "open_default_launcher" -> if (activity != null) controller.deviceRepo.requestDefaultHome(activity)
                        "toggle_dark_mode" -> controller.toggleDarkModeQuick(activity)
                    }
                },
                onWebSearch = { q ->
                    controller.isSpotlightOpen = false
                    controller.appRepo.openWebSearch(q)
                }
            )
        }

        // Control Center Overlay
        AnimatedVisibility(
            visible = controller.isControlCenterOpen,
            enter = fadeIn() + slideInVertically { -it / 3 },
            exit = fadeOut() + slideOutVertically { -it / 3 }
        ) {
            ControlCenterSheet(
                status = status,
                settings = settings,
                onDismiss = { controller.isControlCenterOpen = false },
                onAirplane = { controller.deviceRepo.openAirplaneSettings() },
                onCellular = { controller.deviceRepo.openInternetPanel() },
                onWifi = { controller.deviceRepo.openWifiPanel() },
                onBluetooth = { controller.deviceRepo.openBluetoothSettings() },
                onTorchToggle = { controller.toggleTorch() },
                onBrightnessChange = { controller.setBrightness(it, activity) },
                onVolumeChange = { controller.setVolume(it) },
                onRotateToggle = { controller.toggleAutoRotate(activity) },
                onCycleRinger = { controller.cycleRingerMode(activity) },
                onDnd = { controller.deviceRepo.openDndSettings() },
                onBatterySaver = { controller.deviceRepo.openBatterySaverSettings() },
                onOpenCamera = {
                    controller.isControlCenterOpen = false
                    controller.deviceRepo.openCamera()
                },
                onOpenCalculator = {
                    controller.isControlCenterOpen = false
                    controller.deviceRepo.openCalculator(controller.allApps, controller.appRepo)
                },
                onOpenAlarms = {
                    controller.isControlCenterOpen = false
                    controller.deviceRepo.openAlarms()
                },
                onToggleDarkMode = { controller.toggleDarkModeQuick(activity) },
                onOpenSettings = {
                    controller.isControlCenterOpen = false
                    controller.isSettingsOpen = true
                }
            )
        }

        // Widget Picker Sheet
        AnimatedVisibility(
            visible = controller.isWidgetPickerOpen,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 }
        ) {
            WidgetPickerSheet(
                status = status,
                lowRamMode = settings.lowRamSmoothMode,
                onDismiss = { controller.isWidgetPickerOpen = false },
                onPick = { type -> controller.addWidget(type, controller.activeHomePage) }
            )
        }

        // Lock Screen Preview Overlay
        AnimatedVisibility(
            visible = controller.isLockScreenOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            LockScreenView(
                status = status,
                onUnlock = { controller.isLockScreenOpen = false },
                onTorchToggle = { controller.toggleTorch() },
                onOpenCamera = {
                    controller.isLockScreenOpen = false
                    controller.deviceRepo.openCamera()
                }
            )
        }

        // El Non Settings Full Screen Sheet
        AnimatedVisibility(
            visible = controller.isSettingsOpen,
            enter = fadeIn() + slideInVertically { it / 4 },
            exit = fadeOut() + slideOutVertically { it / 4 }
        ) {
            SettingsScreen(
                settings = settings,
                status = status,
                hiddenApps = hiddenApps,
                onUpdateSettings = { transform -> controller.updateSettings(activity, transform) },
                onRequestDefaultHome = { if (activity != null) controller.deviceRepo.requestDefaultHome(activity) },
                onRequestOverlayPermission = { controller.deviceRepo.requestOverlayPermission() },
                onRequestNotifPermission = { controller.deviceRepo.requestNotificationListenerSettings() },
                onRequestWriteSettings = { controller.deviceRepo.requestWriteSettingsPermission() },
                onPickGalleryWallpaper = onPickGalleryWallpaper,
                onApplyWallpaperToSystem = { wp -> controller.applyWallpaperToSystem(wp, settings.customWallpaperUri, s.wallpaperApplied) },
                onUnhideApp = { controller.unhideApp(it) },
                onOpenLockPreview = {
                    controller.isSettingsOpen = false
                    controller.isLockScreenOpen = true
                },
                onResetLayout = { controller.resetHomeLayout(activity, s.resetDone) },
                onClose = { controller.isSettingsOpen = false }
            )
        }

        // Floating toast pill
        AnimatedVisibility(
            visible = controller.toastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 112.dp)
        ) {
            GlassSurface(
                cornerRadius = 20.dp,
                tintOverride = Color(0xDD1C1E26),
                lowRamMode = settings.lowRamSmoothMode
            ) {
                Text(
                    text = controller.toastMessage ?: "",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
        }
    }
}
