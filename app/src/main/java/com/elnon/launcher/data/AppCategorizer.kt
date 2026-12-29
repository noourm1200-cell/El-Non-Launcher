package com.elnon.launcher.data

import android.content.pm.ApplicationInfo

object AppCategorizer {

    private val socialTokens = listOf(
        "whatsapp", "telegram", "instagram", "facebook", "messenger", "orca",
        "tiktok", "musically", "snapchat", "twitter", "x.com", "threads",
        "discord", "viber", "imo", "signal", "linkedin", "reddit", "pinterest",
        "wechat", "line", "skype", "wechat", "واتساب", "فيسبوك", "انستجرام", "تليجرام", "تيك توك"
    )

    private val entertainmentTokens = listOf(
        "youtube", "netflix", "spotify", "anghami", "shahid", "watchit", "disney",
        "prime", "twitch", "soundcloud", "music", "video", "vlc", "mxplayer",
        "radio", "podcast", "deezer", "tidal", "movie", "tv", "يوتيوب", "موسيقى", "فيديو", "راديو"
    )

    private val gamesTokens = listOf(
        "game", "pubg", "freefire", "cod", "roblox", "minecraft", "clash",
        "brawl", "fifa", "pes", "efootball", "subway", "candy", "ludo", "chess",
        "gaming", "play.games", "ألعاب", "لعبة"
    )

    private val photoTokens = listOf(
        "camera", "photo", "gallery", "snapseed", "lightroom", "picsart", "capcut",
        "inshot", "canva", "vsco", "remini", "editor", "miui.gallery", "miui.camera",
        "كاميرا", "صور", "معرض"
    )

    private val productivityTokens = listOf(
        "gmail", "mail", "outlook", "calendar", "notes", "keep", "docs", "sheets",
        "slides", "drive", "notion", "office", "word", "excel", "pdf", "zoom",
        "meet", "teams", "slack", "tasks", "todo", "translate", "ملاحظات", "بريد", "تقويم"
    )

    private val shoppingTokens = listOf(
        "amazon", "noon", "jumia", "aliexpress", "shein", "temu", "talabat",
        "uber", "careem", "indrive", "instapay", "fawry", "vodafone", "orange",
        "etisalat", "bank", "wallet", "pay", "shop", "store", "market", "طلب", "متجر", "بنك"
    )

    private val utilityTokens = listOf(
        "calculator", "clock", "alarm", "deskclock", "files", "filemanager",
        "compass", "recorder", "weather", "flashlight", "torch", "scanner",
        "contacts", "dialer", "phone", "telecom", "mms", "messaging", "messages",
        "chrome", "browser", "firefox", "opera", "brave", "maps", "earth",
        "settings", "security", "cleaner", "shareme", "nearby", "حاسبة", "ساعة",
        "ملفات", "طقس", "هاتف", "رسائل", "جهات الاتصال", "إعدادات", "خرائط"
    )

    private val educationTokens = listOf(
        "duolingo", "coursera", "udemy", "khan", "quiz", "quran", "athkar",
        "prayer", "muslim", "bible", "dictionary", "book", "kindle", "قرآن", "أذكار", "تعليم"
    )

    fun categorize(
        packageName: String,
        label: String,
        androidCategory: Int,
        isSystemApp: Boolean
    ): AppCategory {
        val pkg = packageName.lowercase()
        val lbl = label.lowercase()

        // High-confidence package / label rules first (works great for WhatsApp/Instagram/etc. on Android Go)
        if (matchesAny(pkg, lbl, socialTokens)) return AppCategory.SOCIAL
        if (matchesAny(pkg, lbl, gamesTokens)) return AppCategory.GAMES
        if (matchesAny(pkg, lbl, entertainmentTokens)) return AppCategory.ENTERTAINMENT
        if (matchesAny(pkg, lbl, photoTokens)) return AppCategory.PHOTOGRAPHY
        if (matchesAny(pkg, lbl, shoppingTokens)) return AppCategory.SHOPPING
        if (matchesAny(pkg, lbl, educationTokens)) return AppCategory.EDUCATION
        if (matchesAny(pkg, lbl, productivityTokens)) return AppCategory.PRODUCTIVITY
        if (matchesAny(pkg, lbl, utilityTokens)) return AppCategory.UTILITIES

        // Fall back to Android's native ApplicationInfo.category metadata
        return when (androidCategory) {
            ApplicationInfo.CATEGORY_GAME -> AppCategory.GAMES
            ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.SOCIAL
            ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO -> AppCategory.ENTERTAINMENT
            ApplicationInfo.CATEGORY_IMAGE -> AppCategory.PHOTOGRAPHY
            ApplicationInfo.CATEGORY_PRODUCTIVITY, ApplicationInfo.CATEGORY_NEWS -> AppCategory.PRODUCTIVITY
            ApplicationInfo.CATEGORY_MAPS -> AppCategory.UTILITIES
            else -> if (isSystemApp) AppCategory.SYSTEM else AppCategory.OTHER
        }
    }

    fun detectIosIconKind(packageName: String, label: String): IosIconKind? {
        val pkg = packageName.lowercase()
        val lbl = label.lowercase().trim()

        return when {
            pkg == "com.elnon.launcher" || pkg == "com.elnon.launcher.debug" -> IosIconKind.EL_NON_SETTINGS
            pkg.contains("dialer") || pkg.contains("incallui") || pkg.contains("telecom") ||
                pkg.endsWith(".phone") || lbl == "phone" || lbl == "الهاتف" -> IosIconKind.PHONE
            pkg.contains("messaging") || pkg.contains("mms") || pkg.contains("sms") ||
                lbl == "messages" || lbl == "الرسائل" -> IosIconKind.MESSAGES
            pkg.contains("camera") || lbl == "camera" || lbl == "الكاميرا" -> IosIconKind.CAMERA
            pkg.contains("photos") || pkg.contains("gallery") || pkg.contains("album") ||
                lbl == "photos" || lbl == "gallery" || lbl == "الصور" || lbl == "المعرض" -> IosIconKind.PHOTOS
            pkg == "com.android.settings" || lbl == "settings" || lbl == "الإعدادات" -> IosIconKind.SETTINGS
            pkg.contains("deskclock") || pkg.endsWith(".clock") || lbl == "clock" || lbl == "الساعة" -> IosIconKind.CLOCK
            pkg.contains("calendar") || lbl == "calendar" || lbl == "التقويم" -> IosIconKind.CALENDAR
            pkg.contains("calculator") || lbl == "calculator" || lbl == "الآلة الحاسبة" || lbl == "الحاسبة" -> IosIconKind.CALCULATOR
            pkg.contains("notes") || pkg.contains("keep") || pkg.contains("memo") ||
                lbl == "notes" || lbl == "الملاحظات" -> IosIconKind.NOTES
            pkg.contains("contacts") || lbl == "contacts" || lbl == "جهات الاتصال" -> IosIconKind.CONTACTS
            pkg.contains("chrome") || pkg.contains("browser") || pkg.contains("firefox") ||
                pkg.contains("opera") || pkg.contains("brave") || lbl == "chrome" || lbl == "المتصفح" -> IosIconKind.BROWSER
            pkg == "com.android.vending" || lbl == "play store" || lbl == "متجر play" -> IosIconKind.APP_STORE
            pkg.contains("documentsui") || pkg.contains("filemanager") || pkg.contains("files") ||
                lbl == "files" || lbl == "الملفات" -> IosIconKind.FILES
            pkg.contains("weather") || lbl == "weather" || lbl == "الطقس" -> IosIconKind.WEATHER
            pkg.contains("music") || pkg.contains("audioplayer") || pkg.contains("spotify") ||
                lbl == "music" || lbl == "yt music" || lbl == "الموسيقى" -> IosIconKind.MUSIC
            pkg.contains("gmail") || pkg.contains("email") || pkg.contains("mail") ||
                lbl == "gmail" || lbl == "البريد" -> IosIconKind.MAIL
            pkg.contains("maps") || lbl == "maps" || lbl == "الخرائط" -> IosIconKind.MAPS
            else -> null
        }
    }

    private fun matchesAny(pkg: String, lbl: String, tokens: List<String>): Boolean {
        return tokens.any { token -> pkg.contains(token) || lbl.contains(token) }
    }
}
