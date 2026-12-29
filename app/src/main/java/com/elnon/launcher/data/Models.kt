package com.elnon.launcher.data

import android.graphics.Bitmap

enum class ThemeMode(val key: String) {
    AUTO("auto"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: AUTO
    }
}

enum class IconStyle(val key: String) {
    LIGHT("light"),
    DARK("dark"),
    TINTED("tinted");

    companion object {
        fun fromKey(key: String?): IconStyle = entries.firstOrNull { it.key == key } ?: LIGHT
    }
}

enum class GridPreset(val key: String, val columns: Int, val rows: Int) {
    COMPACT_4X5("4x5", 4, 5),
    IOS_4X6("4x6", 4, 6),
    DENSE_5X6("5x6", 5, 6);

    companion object {
        fun fromKey(key: String?): GridPreset = entries.firstOrNull { it.key == key } ?: IOS_4X6
    }
}

enum class LanguagePref(val key: String) {
    AUTO("auto"),
    AR("ar"),
    EN("en");

    companion object {
        fun fromKey(key: String?): LanguagePref = entries.firstOrNull { it.key == key } ?: AUTO
    }
}

enum class WallpaperId(val key: String, val isLightSurface: Boolean) {
    IOS18_AZURE("ios18_azure", false),
    IOS18_VIOLET("ios18_violet", false),
    IOS18_TITANIUM_DESERT("ios18_desert", false),
    IOS18_TEAL("ios18_teal", false),
    IOS18_LIGHT_PEARL("ios18_pearl", true),
    IOS18_MIDNIGHT("ios18_midnight", false),
    IOS18_SUNSET("ios18_sunset", false),
    SYSTEM("system", false);

    companion object {
        fun fromKey(key: String?): WallpaperId = entries.firstOrNull { it.key == key } ?: IOS18_AZURE
    }
}

enum class AppCategory(val key: String) {
    SUGGESTIONS("suggestions"),
    RECENT("recent"),
    SOCIAL("social"),
    UTILITIES("utilities"),
    PRODUCTIVITY("productivity"),
    ENTERTAINMENT("entertainment"),
    GAMES("games"),
    PHOTOGRAPHY("photography"),
    SHOPPING("shopping"),
    EDUCATION("education"),
    SYSTEM("system"),
    OTHER("other")
}

enum class WidgetType(val key: String, val spanX: Int, val spanY: Int) {
    CLOCK_DIGITAL("clock_digital", 2, 2),
    CLOCK_ANALOG("clock_analog", 2, 2),
    CALENDAR("calendar", 2, 2),
    BATTERY("battery", 2, 2),
    DEVICE_STATUS("device_status", 4, 2),
    QUICK_CONTROLS("quick_controls", 4, 2),
    SMART_GREETING("smart_greeting", 4, 2);

    companion object {
        fun fromKey(key: String?): WidgetType? = entries.firstOrNull { it.key == key }
    }
}

enum class IosIconKind {
    PHONE,
    MESSAGES,
    CAMERA,
    PHOTOS,
    SETTINGS,
    CLOCK,
    CALENDAR,
    CALCULATOR,
    NOTES,
    CONTACTS,
    BROWSER,
    APP_STORE,
    FILES,
    WEATHER,
    MUSIC,
    MAIL,
    MAPS,
    EL_NON_SETTINGS
}

data class AppItem(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val iosIconKind: IosIconKind?,
    val installedTimeMs: Long,
    val isSystemApp: Boolean,
    val rawBitmap: Bitmap? = null
) {
    val componentKey: String get() = "$packageName/$activityName"
}

sealed interface HomeNode {
    val id: String

    data class AppShortcut(
        override val id: String,
        val componentKey: String,
        val page: Int,
        val row: Int,
        val col: Int
    ) : HomeNode

    data class FolderNode(
        override val id: String,
        val title: String,
        val componentKeys: List<String>,
        val page: Int,
        val row: Int,
        val col: Int
    ) : HomeNode

    data class WidgetNode(
        override val id: String,
        val widgetType: WidgetType,
        val page: Int,
        val row: Int,
        val col: Int
    ) : HomeNode
}

data class LauncherSettings(
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val iconStyle: IconStyle = IconStyle.LIGHT,
    val tintColorHex: Long = 0xFF4DA3FF,
    val largeIcons: Boolean = false,
    val useIosSystemIcons: Boolean = true,
    val squircleMaskAll: Boolean = true,
    val gridPreset: GridPreset = GridPreset.IOS_4X6,
    val showLabels: Boolean = true,
    val showSearchPill: Boolean = true,
    val showDynamicIsland: Boolean = true,
    val enableOverlayIsland: Boolean = false,
    val wallpaperId: WallpaperId = WallpaperId.IOS18_AZURE,
    val languagePref: LanguagePref = LanguagePref.AUTO,
    val lowRamSmoothMode: Boolean = false,
    val showNotificationBadges: Boolean = true,
    val customWallpaperUri: String? = null
)

data class LauncherLayout(
    val nodes: List<HomeNode> = emptyList(),
    val dockKeys: List<String> = emptyList(),
    val pageCount: Int = 2,
    val hiddenKeys: Set<String> = emptySet(),
    val launchCounts: Map<String, Int> = emptyMap(),
    val lastLaunchedAt: Map<String, Long> = emptyMap(),
    val settings: LauncherSettings = LauncherSettings()
)

data class DeviceStatus(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val batteryTempC: Float = 0f,
    val usedRamMb: Long = 0L,
    val totalRamMb: Long = 1L,
    val usedStorageGb: Float = 0f,
    val totalStorageGb: Float = 1f,
    val isTorchOn: Boolean = false,
    val hasFlashlight: Boolean = false,
    val musicVolumeFraction: Float = 0.5f,
    val isMuted: Boolean = false,
    val isVibrate: Boolean = false,
    val brightnessFraction: Float = 0.6f,
    val autoRotateEnabled: Boolean = false,
    val isLowRamDevice: Boolean = false,
    val isDefaultHome: Boolean = false,
    val canDrawOverlays: Boolean = false,
    val canWriteSettings: Boolean = false,
    val notificationListenerEnabled: Boolean = false,
    val notificationListenerSupported: Boolean = true
)

data class SpotlightAction(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val subtitleEn: String,
    val subtitleAr: String,
    val keywords: List<String>
)

sealed interface SpotlightResult {
    data class MathAnswer(val expression: String, val formattedResult: String) : SpotlightResult
    data class AppResult(val app: AppItem) : SpotlightResult
    data class SettingResult(val action: SpotlightAction) : SpotlightResult
    data class FolderResult(val folder: HomeNode.FolderNode) : SpotlightResult
}
