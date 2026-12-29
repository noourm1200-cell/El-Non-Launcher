package com.elnon.launcher.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class LayoutStore(context: Context, private val isLowRamDevice: Boolean) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): LauncherLayout? {
        val raw = prefs.getString(KEY_LAYOUT, null) ?: return null
        return try {
            val root = JSONObject(raw)
            val nodes = mutableListOf<HomeNode>()
            val nodesArr = root.optJSONArray("nodes") ?: JSONArray()
            for (i in 0 until nodesArr.length()) {
                val obj = nodesArr.getJSONObject(i)
                when (obj.optString("type")) {
                    "app" -> nodes.add(
                        HomeNode.AppShortcut(
                            id = obj.getString("id"),
                            componentKey = obj.getString("componentKey"),
                            page = obj.optInt("page", 0),
                            row = obj.optInt("row", 0),
                            col = obj.optInt("col", 0)
                        )
                    )
                    "folder" -> {
                        val list = mutableListOf<String>()
                        val keysArr = obj.optJSONArray("keys") ?: JSONArray()
                        for (j in 0 until keysArr.length()) {
                            list.add(keysArr.getString(j))
                        }
                        nodes.add(
                            HomeNode.FolderNode(
                                id = obj.getString("id"),
                                title = obj.optString("title", "Folder"),
                                componentKeys = list,
                                page = obj.optInt("page", 0),
                                row = obj.optInt("row", 0),
                                col = obj.optInt("col", 0)
                            )
                        )
                    }
                    "widget" -> {
                        val wType = WidgetType.fromKey(obj.optString("widgetType"))
                        if (wType != null) {
                            nodes.add(
                                HomeNode.WidgetNode(
                                    id = obj.getString("id"),
                                    widgetType = wType,
                                    page = obj.optInt("page", 0),
                                    row = obj.optInt("row", 0),
                                    col = obj.optInt("col", 0)
                                )
                            )
                        }
                    }
                }
            }

            val dock = mutableListOf<String>()
            val dockArr = root.optJSONArray("dock") ?: JSONArray()
            for (i in 0 until dockArr.length()) {
                dock.add(dockArr.getString(i))
            }

            val hidden = mutableSetOf<String>()
            val hiddenArr = root.optJSONArray("hidden") ?: JSONArray()
            for (i in 0 until hiddenArr.length()) {
                hidden.add(hiddenArr.getString(i))
            }

            val launchCounts = mutableMapOf<String, Int>()
            root.optJSONObject("launchCounts")?.let { countsObj ->
                val iter = countsObj.keys()
                while (iter.hasNext()) {
                    val k = iter.next()
                    launchCounts[k] = countsObj.optInt(k, 0)
                }
            }

            val lastLaunchedAt = mutableMapOf<String, Long>()
            root.optJSONObject("lastLaunchedAt")?.let { lastObj ->
                val iter = lastObj.keys()
                while (iter.hasNext()) {
                    val k = iter.next()
                    lastLaunchedAt[k] = lastObj.optLong(k, 0L)
                }
            }

            val sObj = root.optJSONObject("settings") ?: JSONObject()
            val settings = LauncherSettings(
                themeMode = ThemeMode.fromKey(sObj.optString("themeMode")),
                iconStyle = IconStyle.fromKey(sObj.optString("iconStyle")),
                tintColorHex = sObj.optLong("tintColorHex", 0xFF4DA3FF),
                largeIcons = sObj.optBoolean("largeIcons", false),
                useIosSystemIcons = sObj.optBoolean("useIosSystemIcons", true),
                squircleMaskAll = sObj.optBoolean("squircleMaskAll", true),
                gridPreset = GridPreset.fromKey(sObj.optString("gridPreset")),
                showLabels = sObj.optBoolean("showLabels", true),
                showSearchPill = sObj.optBoolean("showSearchPill", true),
                showDynamicIsland = sObj.optBoolean("showDynamicIsland", true),
                enableOverlayIsland = sObj.optBoolean("enableOverlayIsland", false),
                wallpaperId = WallpaperId.fromKey(sObj.optString("wallpaperId")),
                languagePref = LanguagePref.fromKey(sObj.optString("languagePref")),
                lowRamSmoothMode = sObj.optBoolean("lowRamSmoothMode", isLowRamDevice),
                showNotificationBadges = sObj.optBoolean("showNotificationBadges", true),
                customWallpaperUri = sObj.optString("customWallpaperUri", "").ifBlank { null }
            )

            LauncherLayout(
                nodes = nodes,
                dockKeys = dock,
                pageCount = root.optInt("pageCount", 2).coerceAtLeast(1),
                hiddenKeys = hidden,
                launchCounts = launchCounts,
                lastLaunchedAt = lastLaunchedAt,
                settings = settings
            )
        } catch (_: Exception) {
            null
        }
    }

    fun save(layout: LauncherLayout) {
        val root = JSONObject()
        val nodesArr = JSONArray()
        for (node in layout.nodes) {
            val obj = JSONObject()
            obj.put("id", node.id)
            when (node) {
                is HomeNode.AppShortcut -> {
                    obj.put("type", "app")
                    obj.put("componentKey", node.componentKey)
                    obj.put("page", node.page)
                    obj.put("row", node.row)
                    obj.put("col", node.col)
                }
                is HomeNode.FolderNode -> {
                    obj.put("type", "folder")
                    obj.put("title", node.title)
                    obj.put("page", node.page)
                    obj.put("row", node.row)
                    obj.put("col", node.col)
                    val arr = JSONArray()
                    node.componentKeys.forEach { arr.put(it) }
                    obj.put("keys", arr)
                }
                is HomeNode.WidgetNode -> {
                    obj.put("type", "widget")
                    obj.put("widgetType", node.widgetType.key)
                    obj.put("page", node.page)
                    obj.put("row", node.row)
                    obj.put("col", node.col)
                }
            }
            nodesArr.put(obj)
        }
        root.put("nodes", nodesArr)

        val dockArr = JSONArray()
        layout.dockKeys.forEach { dockArr.put(it) }
        root.put("dock", dockArr)

        root.put("pageCount", layout.pageCount)

        val hiddenArr = JSONArray()
        layout.hiddenKeys.forEach { hiddenArr.put(it) }
        root.put("hidden", hiddenArr)

        val countsObj = JSONObject()
        layout.launchCounts.forEach { (k, v) -> countsObj.put(k, v) }
        root.put("launchCounts", countsObj)

        val lastObj = JSONObject()
        layout.lastLaunchedAt.forEach { (k, v) -> lastObj.put(k, v) }
        root.put("lastLaunchedAt", lastObj)

        val s = layout.settings
        val sObj = JSONObject()
        sObj.put("themeMode", s.themeMode.key)
        sObj.put("iconStyle", s.iconStyle.key)
        sObj.put("tintColorHex", s.tintColorHex)
        sObj.put("largeIcons", s.largeIcons)
        sObj.put("useIosSystemIcons", s.useIosSystemIcons)
        sObj.put("squircleMaskAll", s.squircleMaskAll)
        sObj.put("gridPreset", s.gridPreset.key)
        sObj.put("showLabels", s.showLabels)
        sObj.put("showSearchPill", s.showSearchPill)
        sObj.put("showDynamicIsland", s.showDynamicIsland)
        sObj.put("enableOverlayIsland", s.enableOverlayIsland)
        sObj.put("wallpaperId", s.wallpaperId.key)
        sObj.put("languagePref", s.languagePref.key)
        sObj.put("lowRamSmoothMode", s.lowRamSmoothMode)
        sObj.put("showNotificationBadges", s.showNotificationBadges)
        sObj.put("customWallpaperUri", s.customWallpaperUri ?: "")
        root.put("settings", sObj)

        prefs.edit().putString(KEY_LAYOUT, root.toString()).apply()
    }

    fun clear() {
        prefs.edit().remove(KEY_LAYOUT).apply()
    }

    companion object {
        private const val PREFS_NAME = "el_non_launcher_store"
        private const val KEY_LAYOUT = "layout_v1"
    }
}
