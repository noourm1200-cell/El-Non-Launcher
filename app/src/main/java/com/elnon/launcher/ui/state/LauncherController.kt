package com.elnon.launcher.ui.state

import android.app.Activity
import android.content.Context
import android.content.pm.LauncherApps
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.elnon.launcher.ElNonApplication
import com.elnon.launcher.data.AppItem
import com.elnon.launcher.data.AppRepository
import com.elnon.launcher.data.DeviceStatus
import com.elnon.launcher.data.DeviceStatusRepository
import com.elnon.launcher.data.HomeNode
import com.elnon.launcher.data.IosIconKind
import com.elnon.launcher.data.LauncherLayout
import com.elnon.launcher.data.LauncherSettings
import com.elnon.launcher.data.LayoutStore
import com.elnon.launcher.data.ThemeMode
import com.elnon.launcher.data.WallpaperId
import com.elnon.launcher.data.WidgetType
import com.elnon.launcher.service.DynamicIslandOverlayService
import com.elnon.launcher.service.NotificationBadgeService
import com.elnon.launcher.ui.icons.IosIconEngine
import com.elnon.launcher.ui.wallpaper.IosWallpapers
import java.util.UUID
import java.util.concurrent.Executors

@Stable
class LauncherController(private val context: Context) {

    val isLowRamDevice: Boolean = (context.applicationContext as? ElNonApplication)?.isLowRamDevice == true
    val appRepo = AppRepository(context, isLowRamDevice)
    val deviceRepo = DeviceStatusRepository(context)
    val layoutStore = LayoutStore(context, isLowRamDevice)
    val iconEngine = IosIconEngine(isLowRamDevice)

    private val bgExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    var allApps by mutableStateOf<List<AppItem>>(emptyList())
        private set

    var appsByKey by mutableStateOf<Map<String, AppItem>>(emptyMap())
        private set

    var layout by mutableStateOf(LauncherLayout(settings = LauncherSettings(lowRamSmoothMode = isLowRamDevice)))
        private set

    var deviceStatus by mutableStateOf(DeviceStatus(isLowRamDevice = isLowRamDevice))
        private set

    var isEditMode by mutableStateOf(false)
    var isSpotlightOpen by mutableStateOf(false)
    var isControlCenterOpen by mutableStateOf(false)
    var isSettingsOpen by mutableStateOf(false)
    var isLockScreenOpen by mutableStateOf(false)
    var isWidgetPickerOpen by mutableStateOf(false)
    var openFolderId by mutableStateOf<String?>(null)
    var contextMenuApp by mutableStateOf<AppItem?>(null)
    var contextMenuNodeId by mutableStateOf<String?>(null)
    var contextMenuInDock by mutableStateOf(false)
    var folderTargetApp by mutableStateOf<AppItem?>(null)
    var toastMessage by mutableStateOf<String?>(null)
    var transientIslandEvent by mutableStateOf<String?>(null)
    var activeHomePage by mutableStateOf(0)

    private var packageCallback: LauncherApps.Callback? = null
    private var torchCallback: CameraManager.TorchCallback? = null
    private var initialized = false

    val badgeCounts get() = NotificationBadgeService.badgeCounts

    fun start(activity: Activity?) {
        if (!initialized) {
            initialized = true
            reloadAppsAndLayout(activity)
            packageCallback = appRepo.registerPackageCallback {
                mainHandler.post { reloadAppsAndLayout(activity) }
            }
            torchCallback = deviceRepo.registerTorchCallback { enabled ->
                mainHandler.post {
                    deviceStatus = deviceStatus.copy(isTorchOn = enabled)
                    pulseIsland(if (enabled) "torch_on" else "torch_off")
                }
            }
        } else {
            refreshStatus(activity)
        }
    }

    fun destroy() {
        appRepo.unregisterPackageCallback(packageCallback)
        packageCallback = null
        deviceRepo.unregisterTorchCallback(torchCallback)
        torchCallback = null
        bgExecutor.shutdownNow()
    }

    fun reloadAppsAndLayout(activity: Activity?) {
        bgExecutor.execute {
            val loadedApps = appRepo.loadInstalledApps()
            val map = loadedApps.associateBy { it.componentKey }
            val stored = layoutStore.load()
            val nextLayout = if (stored == null || stored.nodes.isEmpty()) {
                buildDefaultIosLayout(loadedApps, stored?.settings ?: LauncherSettings(lowRamSmoothMode = isLowRamDevice))
            } else {
                reconcileInstalledApps(stored, loadedApps, map)
            }
            layoutStore.save(nextLayout)
            val status = deviceRepo.snapshot(activity)
            mainHandler.post {
                allApps = loadedApps
                appsByKey = map
                layout = nextLayout
                deviceStatus = status
            }
        }
    }

    fun refreshStatus(activity: Activity?) {
        deviceStatus = deviceRepo.snapshot(activity)
    }

    private fun buildDefaultIosLayout(apps: List<AppItem>, settings: LauncherSettings): LauncherLayout {
        val cols = settings.gridPreset.columns
        val rows = settings.gridPreset.rows
        val dockPriority = listOf(IosIconKind.PHONE, IosIconKind.MESSAGES, IosIconKind.BROWSER, IosIconKind.CAMERA)
        val dockKeys = mutableListOf<String>()
        for (kind in dockPriority) {
            apps.firstOrNull { it.iosIconKind == kind && it.componentKey !in dockKeys }?.let {
                dockKeys.add(it.componentKey)
            }
        }
        // Fill remaining dock slots if needed
        for (app in apps) {
            if (dockKeys.size >= 4) break
            if (app.componentKey !in dockKeys && app.iosIconKind != IosIconKind.EL_NON_SETTINGS) {
                dockKeys.add(app.componentKey)
            }
        }

        val nodes = mutableListOf<HomeNode>()
        // Page 0: Classic iOS 18 top widgets (Clock 2x2 + Battery 2x2)
        nodes.add(HomeNode.WidgetNode(newId("w"), WidgetType.CLOCK_DIGITAL, page = 0, row = 0, col = 0))
        nodes.add(HomeNode.WidgetNode(newId("w"), WidgetType.BATTERY, page = 0, row = 0, col = 2))

        val remaining = apps
            .filter { it.componentKey !in dockKeys }
            .sortedWith(
                compareByDescending<AppItem> { it.iosIconKind != null && it.iosIconKind != IosIconKind.EL_NON_SETTINGS }
                    .thenByDescending { it.iosIconKind == IosIconKind.EL_NON_SETTINGS }
                    .thenBy { it.label.lowercase() }
            )

        // Reserve rows 0..1 on page 0 for the two 2x2 widgets
        var page = 0
        var row = 2
        var col = 0
        val placedKeys = mutableSetOf<String>()

        // Put up to 16 curated apps on page 0 (4 rows x 4 cols) plus El Non Settings
        for (app in remaining) {
            if (page == 0 && row >= rows) {
                page = 1
                row = 0
                col = 0
            }
            if (row >= rows) {
                page++
                row = 0
                col = 0
            }
            if (page >= 3) {
                // Keep page count compact: bundle extra apps into a neat Utilities/Extras folder on page 2
                break
            }
            nodes.add(HomeNode.AppShortcut(newId("a"), app.componentKey, page, row, col))
            placedKeys.add(app.componentKey)
            col++
            if (col >= cols) {
                col = 0
                row++
            }
        }

        val overflow = remaining.filter { it.componentKey !in placedKeys }.map { it.componentKey }
        if (overflow.isNotEmpty()) {
            // Find next free slot
            val fPage = page.coerceAtMost(2)
            nodes.add(
                HomeNode.FolderNode(
                    id = newId("f"),
                    title = "Extras",
                    componentKeys = overflow,
                    page = fPage,
                    row = (rows - 1).coerceAtLeast(0),
                    col = (cols - 1).coerceAtLeast(0)
                )
            )
        }

        val totalPages = (nodes.maxOfOrNull { nodePage(it) } ?: 0) + 1
        return LauncherLayout(
            nodes = nodes,
            dockKeys = dockKeys.take(4),
            pageCount = totalPages.coerceAtLeast(2),
            settings = settings
        )
    }

    private fun reconcileInstalledApps(
        existing: LauncherLayout,
        apps: List<AppItem>,
        map: Map<String, AppItem>
    ): LauncherLayout {
        val validDock = existing.dockKeys.filter { it in map }.toMutableList()
        val validNodes = mutableListOf<HomeNode>()
        val referenced = mutableSetOf<String>()
        referenced.addAll(validDock)

        for (node in existing.nodes) {
            when (node) {
                is HomeNode.AppShortcut -> {
                    if (node.componentKey in map) {
                        validNodes.add(node)
                        referenced.add(node.componentKey)
                    }
                }
                is HomeNode.FolderNode -> {
                    val keys = node.componentKeys.filter { it in map }
                    if (keys.isNotEmpty()) {
                        validNodes.add(node.copy(componentKeys = keys))
                        referenced.addAll(keys)
                    }
                }
                is HomeNode.WidgetNode -> validNodes.add(node)
            }
        }

        // Place newly installed apps automatically into first open grid spot
        val cols = existing.settings.gridPreset.columns
        val rows = existing.settings.gridPreset.rows
        var maxPage = existing.pageCount.coerceAtLeast(1)
        for (app in apps) {
            if (app.componentKey in referenced) continue
            if (app.componentKey in existing.hiddenKeys) continue
            val slot = findFirstFreeCell(validNodes, maxPage, rows, cols)
            if (slot != null) {
                validNodes.add(HomeNode.AppShortcut(newId("a"), app.componentKey, slot.first, slot.second, slot.third))
            } else {
                validNodes.add(HomeNode.AppShortcut(newId("a"), app.componentKey, maxPage, 0, 0))
                maxPage++
            }
            referenced.add(app.componentKey)
        }

        val pageCount = maxOf(maxPage, (validNodes.maxOfOrNull { nodePage(it) } ?: 0) + 1)
        return existing.copy(nodes = validNodes, dockKeys = validDock, pageCount = pageCount)
    }

    private fun updateLayout(transform: (LauncherLayout) -> LauncherLayout) {
        val updated = transform(layout)
        layout = updated
        bgExecutor.execute { layoutStore.save(updated) }
    }

    fun launchApp(app: AppItem) {
        if (app.activityName == AppRepository.VIRTUAL_SETTINGS_ACTIVITY) {
            isSpotlightOpen = false
            isControlCenterOpen = false
            openFolderId = null
            isSettingsOpen = true
            return
        }
        val launched = appRepo.launchApp(app)
        if (launched) {
            isSpotlightOpen = false
            openFolderId = null
            updateLayout { current ->
                val counts = current.launchCounts.toMutableMap()
                counts[app.componentKey] = (counts[app.componentKey] ?: 0) + 1
                val lasts = current.lastLaunchedAt.toMutableMap()
                lasts[app.componentKey] = System.currentTimeMillis()
                current.copy(launchCounts = counts, lastLaunchedAt = lasts)
            }
        }
    }

    fun updateSettings(activity: Activity?, transform: (LauncherSettings) -> LauncherSettings) {
        val before = layout.settings
        val after = transform(before)
        if (before.iconStyle != after.iconStyle || before.tintColorHex != after.tintColorHex || before.squircleMaskAll != after.squircleMaskAll) {
            iconEngine.clear()
        }
        if (before.enableOverlayIsland != after.enableOverlayIsland) {
            if (after.enableOverlayIsland) {
                DynamicIslandOverlayService.startIfAllowed(context)
            } else {
                DynamicIslandOverlayService.stop(context)
            }
        }
        updateLayout { it.copy(settings = after) }
        refreshStatus(activity)
    }

    fun toggleDarkModeQuick(activity: Activity?) {
        updateSettings(activity) { s ->
            val next = if (s.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
            s.copy(themeMode = next)
        }
    }

    fun resetHomeLayout(activity: Activity?, message: String) {
        val settings = layout.settings
        val fresh = buildDefaultIosLayout(allApps, settings)
        layout = fresh
        bgExecutor.execute { layoutStore.save(fresh) }
        isEditMode = false
        openFolderId = null
        showToast(message)
        refreshStatus(activity)
    }

    fun applyWallpaperToSystem(id: WallpaperId, customUri: String?, successText: String) {
        bgExecutor.execute {
            val ok = IosWallpapers.applyToSystemWallpaper(context, id, customUri)
            mainHandler.post {
                if (ok) showToast(successText)
            }
        }
    }

    fun addWidget(type: WidgetType, preferredPage: Int) {
        val cols = layout.settings.gridPreset.columns
        val rows = layout.settings.gridPreset.rows
        val targetPage = preferredPage.coerceIn(0, (layout.pageCount - 1).coerceAtLeast(0))
        val slot = findFreeWidgetSlot(layout.nodes, targetPage, rows, cols, type.spanX, type.spanY)
        updateLayout { current ->
            val nodes = current.nodes.toMutableList()
            val (p, r, c) = slot ?: Triple(current.pageCount, 0, 0)
            nodes.add(HomeNode.WidgetNode(newId("w"), type, p, r, c))
            current.copy(nodes = nodes, pageCount = maxOf(current.pageCount, p + 1))
        }
        isWidgetPickerOpen = false
    }

    fun removeNode(nodeId: String) {
        updateLayout { current ->
            current.copy(nodes = current.nodes.filterNot { it.id == nodeId })
        }
    }

    fun hideApp(componentKey: String) {
        updateLayout { current ->
            val nextHidden = current.hiddenKeys + componentKey
            val nextDock = current.dockKeys.filterNot { it == componentKey }
            val nextNodes = current.nodes.mapNotNull { node ->
                when (node) {
                    is HomeNode.AppShortcut -> if (node.componentKey == componentKey) null else node
                    is HomeNode.FolderNode -> {
                        val keys = node.componentKeys.filterNot { it == componentKey }
                        if (keys.isEmpty()) null else node.copy(componentKeys = keys)
                    }
                    is HomeNode.WidgetNode -> node
                }
            }
            current.copy(hiddenKeys = nextHidden, dockKeys = nextDock, nodes = nextNodes)
        }
    }

    fun unhideApp(componentKey: String) {
        updateLayout { current ->
            val nextHidden = current.hiddenKeys - componentKey
            val cols = current.settings.gridPreset.columns
            val rows = current.settings.gridPreset.rows
            val slot = findFirstFreeCell(current.nodes, current.pageCount, rows, cols)
            val nextNodes = current.nodes.toMutableList()
            var pages = current.pageCount
            if (slot != null) {
                nextNodes.add(HomeNode.AppShortcut(newId("a"), componentKey, slot.first, slot.second, slot.third))
            } else {
                nextNodes.add(HomeNode.AppShortcut(newId("a"), componentKey, pages, 0, 0))
                pages++
            }
            current.copy(hiddenKeys = nextHidden, nodes = nextNodes, pageCount = pages)
        }
    }

    fun pinToDock(componentKey: String, fullHint: String) {
        updateLayout { current ->
            val dock = current.dockKeys.toMutableList()
            if (componentKey in dock) return@updateLayout current
            if (dock.size >= 4) {
                val evicted = dock.removeAt(dock.lastIndex)
                val cols = current.settings.gridPreset.columns
                val rows = current.settings.gridPreset.rows
                val nodes = current.nodes.filterNot { it is HomeNode.AppShortcut && it.componentKey == componentKey }.toMutableList()
                val slot = findFirstFreeCell(nodes, current.pageCount, rows, cols)
                val (p, r, c) = slot ?: Triple(0, rows - 1, cols - 1)
                nodes.add(HomeNode.AppShortcut(newId("a"), evicted, p, r, c))
                dock.add(componentKey)
                showToast(fullHint)
                current.copy(dockKeys = dock, nodes = nodes)
            } else {
                dock.add(componentKey)
                val nodes = current.nodes.filterNot { it is HomeNode.AppShortcut && it.componentKey == componentKey }
                current.copy(dockKeys = dock, nodes = nodes)
            }
        }
    }

    fun unpinFromDock(componentKey: String) {
        updateLayout { current ->
            val dock = current.dockKeys.filterNot { it == componentKey }
            val cols = current.settings.gridPreset.columns
            val rows = current.settings.gridPreset.rows
            val slot = findFirstFreeCell(current.nodes, current.pageCount, rows, cols)
            val nodes = current.nodes.toMutableList()
            var pages = current.pageCount
            if (slot != null) {
                nodes.add(HomeNode.AppShortcut(newId("a"), componentKey, slot.first, slot.second, slot.third))
            } else {
                nodes.add(HomeNode.AppShortcut(newId("a"), componentKey, pages, 0, 0))
                pages++
            }
            current.copy(dockKeys = dock, nodes = nodes, pageCount = pages)
        }
    }

    fun createFolderWithApp(sourceApp: AppItem, defaultTitle: String) {
        updateLayout { current ->
            val sourceNode = current.nodes.firstOrNull {
                it is HomeNode.AppShortcut && it.componentKey == sourceApp.componentKey
            } as? HomeNode.AppShortcut
            val cols = current.settings.gridPreset.columns
            val rows = current.settings.gridPreset.rows
            val nodes = current.nodes.toMutableList()
            if (sourceNode != null) {
                nodes.remove(sourceNode)
                nodes.add(
                    HomeNode.FolderNode(
                        id = newId("f"),
                        title = defaultTitle,
                        componentKeys = listOf(sourceApp.componentKey),
                        page = sourceNode.page,
                        row = sourceNode.row,
                        col = sourceNode.col
                    )
                )
                current.copy(nodes = nodes)
            } else {
                val slot = findFirstFreeCell(nodes, current.pageCount, rows, cols) ?: Triple(0, 0, 0)
                nodes.add(
                    HomeNode.FolderNode(
                        id = newId("f"),
                        title = defaultTitle,
                        componentKeys = listOf(sourceApp.componentKey),
                        page = slot.first,
                        row = slot.second,
                        col = slot.third
                    )
                )
                current.copy(nodes = nodes, dockKeys = current.dockKeys.filterNot { it == sourceApp.componentKey })
            }
        }
    }

    fun moveAppIntoFolder(componentKey: String, folderId: String) {
        updateLayout { current ->
            val nodes = current.nodes.mapNotNull { node ->
                when (node) {
                    is HomeNode.AppShortcut -> if (node.componentKey == componentKey) null else node
                    is HomeNode.FolderNode -> {
                        if (node.id == folderId) {
                            if (componentKey in node.componentKeys) node
                            else node.copy(componentKeys = node.componentKeys + componentKey)
                        } else {
                            val filtered = node.componentKeys.filterNot { it == componentKey }
                            if (filtered.isEmpty()) null else node.copy(componentKeys = filtered)
                        }
                    }
                    is HomeNode.WidgetNode -> node
                }
            }
            current.copy(nodes = nodes, dockKeys = current.dockKeys.filterNot { it == componentKey })
        }
    }

    fun renameFolder(folderId: String, title: String) {
        val cleaned = title.trim().ifEmpty { "Folder" }
        updateLayout { current ->
            current.copy(
                nodes = current.nodes.map { node ->
                    if (node is HomeNode.FolderNode && node.id == folderId) node.copy(title = cleaned) else node
                }
            )
        }
    }

    fun removeAppFromFolder(folderId: String, componentKey: String) {
        updateLayout { current ->
            val cols = current.settings.gridPreset.columns
            val rows = current.settings.gridPreset.rows
            val nodes = current.nodes.mapNotNull { node ->
                if (node is HomeNode.FolderNode && node.id == folderId) {
                    val remaining = node.componentKeys.filterNot { it == componentKey }
                    if (remaining.isEmpty()) null else node.copy(componentKeys = remaining)
                } else {
                    node
                }
            }.toMutableList()
            val slot = findFirstFreeCell(nodes, current.pageCount, rows, cols)
            var pages = current.pageCount
            if (slot != null) {
                nodes.add(HomeNode.AppShortcut(newId("a"), componentKey, slot.first, slot.second, slot.third))
            } else {
                nodes.add(HomeNode.AppShortcut(newId("a"), componentKey, pages, 0, 0))
                pages++
            }
            current.copy(nodes = nodes, pageCount = pages)
        }
    }

    fun moveNodeToNextPage(nodeId: String) {
        updateLayout { current ->
            val cols = current.settings.gridPreset.columns
            val rows = current.settings.gridPreset.rows
            val target = current.nodes.firstOrNull { it.id == nodeId } ?: return@updateLayout current
            val nextPage = nodePage(target) + 1
            val occupied = occupiedCells(current.nodes.filterNot { it.id == nodeId }, nextPage)
            var destRow = 0
            var destCol = 0
            var found = false
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if ((r to c) !in occupied) {
                        destRow = r
                        destCol = c
                        found = true
                        break
                    }
                }
                if (found) break
            }
            val updatedNodes = current.nodes.map { n ->
                if (n.id != nodeId) n
                else when (n) {
                    is HomeNode.AppShortcut -> n.copy(page = nextPage, row = destRow, col = destCol)
                    is HomeNode.FolderNode -> n.copy(page = nextPage, row = destRow, col = destCol)
                    is HomeNode.WidgetNode -> n.copy(page = nextPage, row = destRow, col = destCol)
                }
            }
            current.copy(nodes = updatedNodes, pageCount = maxOf(current.pageCount, nextPage + 1))
        }
    }

    fun swapOrMoveNodeOnPage(nodeId: String, targetRow: Int, targetCol: Int) {
        updateLayout { current ->
            val src = current.nodes.firstOrNull { it.id == nodeId } ?: return@updateLayout current
            val page = nodePage(src)
            val cols = current.settings.gridPreset.columns
            val rows = current.settings.gridPreset.rows
            val clampedRow = targetRow.coerceIn(0, rows - 1)
            val clampedCol = targetCol.coerceIn(0, cols - 1)

            val other = current.nodes.firstOrNull {
                it.id != nodeId && nodePage(it) == page &&
                    when (it) {
                        is HomeNode.AppShortcut -> it.row == clampedRow && it.col == clampedCol
                        is HomeNode.FolderNode -> it.row == clampedRow && it.col == clampedCol
                        is HomeNode.WidgetNode -> false
                    }
            }

            // Merge two apps into a folder if dropped directly on another shortcut!
            if (src is HomeNode.AppShortcut && other is HomeNode.AppShortcut) {
                val nodes = current.nodes.filterNot { it.id == src.id || it.id == other.id }.toMutableList()
                nodes.add(
                    HomeNode.FolderNode(
                        id = newId("f"),
                        title = "Folder",
                        componentKeys = listOf(other.componentKey, src.componentKey),
                        page = page,
                        row = clampedRow,
                        col = clampedCol
                    )
                )
                return@updateLayout current.copy(nodes = nodes)
            }

            val srcPos = nodeRowCol(src)
            val nodes = current.nodes.map { n ->
                when {
                    n.id == src.id -> withRowCol(n, clampedRow, clampedCol)
                    other != null && n.id == other.id -> withRowCol(n, srcPos.first, srcPos.second)
                    else -> n
                }
            }
            current.copy(nodes = nodes)
        }
    }

    fun addEmptyPage() {
        updateLayout { current -> current.copy(pageCount = current.pageCount + 1) }
    }

    fun toggleTorch() {
        deviceRepo.toggleTorch()
    }

    fun setVolume(fraction: Float) {
        deviceRepo.setMusicVolume(fraction)
        deviceStatus = deviceStatus.copy(musicVolumeFraction = fraction.coerceIn(0f, 1f))
        pulseIsland("volume")
    }

    fun setBrightness(fraction: Float, activity: Activity?) {
        deviceRepo.setBrightness(fraction, activity)
        deviceStatus = deviceStatus.copy(brightnessFraction = fraction.coerceIn(0.05f, 1f))
    }

    fun cycleRingerMode(activity: Activity?) {
        deviceRepo.cycleRingerMode()
        refreshStatus(activity)
    }

    fun toggleAutoRotate(activity: Activity?) {
        deviceRepo.toggleAutoRotate()
        refreshStatus(activity)
    }

    fun pulseIsland(tag: String) {
        transientIslandEvent = tag
        mainHandler.removeCallbacks(clearIslandRunnable)
        mainHandler.postDelayed(clearIslandRunnable, 2200L)
    }

    fun showToast(msg: String) {
        toastMessage = msg
        mainHandler.removeCallbacks(clearToastRunnable)
        mainHandler.postDelayed(clearToastRunnable, 2300L)
    }

    fun handleBackPress(): Boolean {
        return when {
            folderTargetApp != null -> { folderTargetApp = null; true }
            contextMenuApp != null -> { contextMenuApp = null; true }
            isWidgetPickerOpen -> { isWidgetPickerOpen = false; true }
            isSettingsOpen -> { isSettingsOpen = false; true }
            isLockScreenOpen -> { isLockScreenOpen = false; true }
            isControlCenterOpen -> { isControlCenterOpen = false; true }
            isSpotlightOpen -> { isSpotlightOpen = false; true }
            openFolderId != null -> { openFolderId = null; true }
            isEditMode -> { isEditMode = false; true }
            else -> false
        }
    }

    fun onHomeIntent(goToHomePage: () -> Unit) {
        folderTargetApp = null
        contextMenuApp = null
        isWidgetPickerOpen = false
        isSettingsOpen = false
        isLockScreenOpen = false
        isControlCenterOpen = false
        isSpotlightOpen = false
        openFolderId = null
        isEditMode = false
        goToHomePage()
    }

    private val clearToastRunnable = Runnable { toastMessage = null }
    private val clearIslandRunnable = Runnable { transientIslandEvent = null }

    fun suggestedApps(limit: Int = 8): List<AppItem> {
        val visible = allApps.filter { it.componentKey !in layout.hiddenKeys }
        return visible
            .sortedWith(
                compareByDescending<AppItem> { layout.lastLaunchedAt[it.componentKey] ?: 0L }
                    .thenByDescending { layout.launchCounts[it.componentKey] ?: 0 }
                    .thenByDescending { it.iosIconKind != null }
            )
            .take(limit)
    }

    companion object {
        private fun newId(prefix: String): String = "$prefix-${UUID.randomUUID().toString().take(8)}"

        fun nodePage(node: HomeNode): Int = when (node) {
            is HomeNode.AppShortcut -> node.page
            is HomeNode.FolderNode -> node.page
            is HomeNode.WidgetNode -> node.page
        }

        private fun nodeRowCol(node: HomeNode): Pair<Int, Int> = when (node) {
            is HomeNode.AppShortcut -> node.row to node.col
            is HomeNode.FolderNode -> node.row to node.col
            is HomeNode.WidgetNode -> node.row to node.col
        }

        private fun withRowCol(node: HomeNode, row: Int, col: Int): HomeNode = when (node) {
            is HomeNode.AppShortcut -> node.copy(row = row, col = col)
            is HomeNode.FolderNode -> node.copy(row = row, col = col)
            is HomeNode.WidgetNode -> node.copy(row = row, col = col)
        }

        private fun occupiedCells(nodes: List<HomeNode>, page: Int): Set<Pair<Int, Int>> {
            val occupied = mutableSetOf<Pair<Int, Int>>()
            for (n in nodes) {
                if (nodePage(n) != page) continue
                when (n) {
                    is HomeNode.AppShortcut -> occupied.add(n.row to n.col)
                    is HomeNode.FolderNode -> occupied.add(n.row to n.col)
                    is HomeNode.WidgetNode -> {
                        for (dr in 0 until n.widgetType.spanY) {
                            for (dc in 0 until n.widgetType.spanX) {
                                occupied.add((n.row + dr) to (n.col + dc))
                            }
                        }
                    }
                }
            }
            return occupied
        }

        private fun findFirstFreeCell(nodes: List<HomeNode>, pageCount: Int, rows: Int, cols: Int): Triple<Int, Int, Int>? {
            for (p in 0 until pageCount) {
                val occ = occupiedCells(nodes, p)
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        if ((r to c) !in occ) return Triple(p, r, c)
                    }
                }
            }
            return null
        }

        private fun findFreeWidgetSlot(
            nodes: List<HomeNode>,
            startPage: Int,
            rows: Int,
            cols: Int,
            spanX: Int,
            spanY: Int
        ): Triple<Int, Int, Int>? {
            val effSpanX = spanX.coerceAtMost(cols)
            for (p in startPage..(startPage + 2)) {
                val occ = occupiedCells(nodes, p)
                for (r in 0..(rows - spanY).coerceAtLeast(0)) {
                    for (c in 0..(cols - effSpanX).coerceAtLeast(0)) {
                        var free = true
                        for (dr in 0 until spanY) {
                            for (dc in 0 until effSpanX) {
                                if ((r + dr to c + dc) in occ) {
                                    free = false
                                    break
                                }
                            }
                            if (!free) break
                        }
                        if (free) return Triple(p, r, c)
                    }
                }
            }
            return null
        }
    }
}
