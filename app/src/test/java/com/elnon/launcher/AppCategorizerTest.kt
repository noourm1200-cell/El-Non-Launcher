package com.elnon.launcher

import android.content.pm.ApplicationInfo
import com.elnon.launcher.data.AppCategorizer
import com.elnon.launcher.data.AppCategory
import com.elnon.launcher.data.IosIconKind
import org.junit.Assert.assertEquals
import org.junit.Test

class AppCategorizerTest {

    @Test
    fun categorize_detectsPopularApps() {
        assertEquals(
            AppCategory.SOCIAL,
            AppCategorizer.categorize("com.whatsapp", "WhatsApp", ApplicationInfo.CATEGORY_UNDEFINED, false)
        )
        assertEquals(
            AppCategory.SOCIAL,
            AppCategorizer.categorize("com.example.chat", "تليجرام", ApplicationInfo.CATEGORY_UNDEFINED, false)
        )
        assertEquals(
            AppCategory.ENTERTAINMENT,
            AppCategorizer.categorize("com.google.android.youtube", "YouTube", ApplicationInfo.CATEGORY_VIDEO, false)
        )
        assertEquals(
            AppCategory.UTILITIES,
            AppCategorizer.categorize("com.miui.calculator", "Calculator", ApplicationInfo.CATEGORY_UNDEFINED, true)
        )
        assertEquals(
            AppCategory.GAMES,
            AppCategorizer.categorize("com.tencent.ig", "PUBG MOBILE", ApplicationInfo.CATEGORY_GAME, false)
        )
    }

    @Test
    fun detectIosIconKind_mapsSystemApps() {
        assertEquals(IosIconKind.PHONE, AppCategorizer.detectIosIconKind("com.google.android.dialer", "Phone"))
        assertEquals(IosIconKind.MESSAGES, AppCategorizer.detectIosIconKind("com.google.android.apps.messaging", "Messages"))
        assertEquals(IosIconKind.CAMERA, AppCategorizer.detectIosIconKind("com.android.camera", "الكاميرا"))
        assertEquals(IosIconKind.CALENDAR, AppCategorizer.detectIosIconKind("com.google.android.calendar", "Calendar"))
        assertEquals(IosIconKind.SETTINGS, AppCategorizer.detectIosIconKind("com.android.settings", "Settings"))
    }
}
