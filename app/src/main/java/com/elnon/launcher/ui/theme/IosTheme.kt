package com.elnon.launcher.ui.theme

import android.content.res.Configuration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.elnon.launcher.data.LanguagePref
import com.elnon.launcher.data.ThemeMode

@Immutable
data class IosPalette(
    val isDark: Boolean,
    val settingsBackground: Color,
    val settingsCard: Color,
    val settingsDivider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textOnWallpaper: Color,
    val textOnWallpaperMuted: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val glassHighlight: Color,
    val dockSurface: Color,
    val accentBlue: Color = Color(0xFF0A84FF),
    val accentGreen: Color = Color(0xFF34C759),
    val accentOrange: Color = Color(0xFFFF9F0A),
    val accentRed: Color = Color(0xFFFF453A),
    val accentPurple: Color = Color(0xFFBF5AF2),
    val accentTeal: Color = Color(0xFF32ADE6),
    val accentPink: Color = Color(0xFFFF375F)
)

private val DarkIosPalette = IosPalette(
    isDark = true,
    settingsBackground = Color(0xFF000000),
    settingsCard = Color(0xFF1C1C1E),
    settingsDivider = Color(0xFF38383A),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF98989D),
    textOnWallpaper = Color(0xFFFFFFFF),
    textOnWallpaperMuted = Color(0xD8EBEBF5),
    glassSurface = Color(0x8A1D1F28),
    glassBorder = Color(0x36FFFFFF),
    glassHighlight = Color(0x1EFFFFFF),
    dockSurface = Color(0x66242632)
)

private val LightIosPalette = IosPalette(
    isDark = false,
    settingsBackground = Color(0xFFF2F2F7),
    settingsCard = Color(0xFFFFFFFF),
    settingsDivider = Color(0xFFC6C6C8),
    textPrimary = Color(0xFF000000),
    textSecondary = Color(0xFF6C6C70),
    textOnWallpaper = Color(0xFFFFFFFF),
    textOnWallpaperMuted = Color(0xE0F5F5FA),
    glassSurface = Color(0xB8F5F6FA),
    glassBorder = Color(0x99FFFFFF),
    glassHighlight = Color(0x45FFFFFF),
    dockSurface = Color(0x68FFFFFF)
)

val LocalIosPalette = staticCompositionLocalOf { DarkIosPalette }
val LocalIsArabic = staticCompositionLocalOf { false }

@Composable
fun ElNonTheme(
    themeMode: ThemeMode,
    languagePref: LanguagePref,
    wallpaperIsLight: Boolean,
    content: @Composable () -> Unit
) {
    val config = LocalConfiguration.current
    val systemDark = (config.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    val isDark = when (themeMode) {
        ThemeMode.AUTO -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val isArabic = when (languagePref) {
        LanguagePref.AR -> true
        LanguagePref.EN -> false
        LanguagePref.AUTO -> {
            val locale = config.locales.get(0)
            locale?.language == "ar"
        }
    }

    val basePalette = if (isDark) DarkIosPalette else LightIosPalette
    val effectivePalette = if (wallpaperIsLight) {
        basePalette.copy(
            textOnWallpaper = Color(0xFF111318),
            textOnWallpaperMuted = Color(0xCC1E2028)
        )
    } else {
        basePalette
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = effectivePalette.accentBlue,
            background = effectivePalette.settingsBackground,
            surface = effectivePalette.settingsCard,
            onBackground = effectivePalette.textPrimary,
            onSurface = effectivePalette.textPrimary
        )
    } else {
        lightColorScheme(
            primary = effectivePalette.accentBlue,
            background = effectivePalette.settingsBackground,
            surface = effectivePalette.settingsCard,
            onBackground = effectivePalette.textPrimary,
            onSurface = effectivePalette.textPrimary
        )
    }

    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalIosPalette provides effectivePalette,
        LocalIsArabic provides isArabic,
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
