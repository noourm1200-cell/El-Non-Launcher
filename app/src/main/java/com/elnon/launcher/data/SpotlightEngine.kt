package com.elnon.launcher.data

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

object SpotlightEngine {

    val quickActions: List<SpotlightAction> = listOf(
        SpotlightAction(
            id = "open_settings",
            titleEn = "El Non Settings",
            titleAr = "إعدادات El Non",
            subtitleEn = "Customize iOS 18 look & Redmi A5 options",
            subtitleAr = "تخصيص شكل iOS 18 وإعدادات Redmi A5",
            keywords = listOf("el non", "theme", "launcher", "ios", "إعدادات", "ثيم", "لانشر")
        ),
        SpotlightAction(
            id = "open_wallpapers",
            titleEn = "Wallpapers",
            titleAr = "الخلفيات",
            subtitleEn = "Switch iOS 18 wallpaper",
            subtitleAr = "تغيير خلفية iOS 18",
            keywords = listOf("wallpaper", "background", "خلفيات", "خلفية")
        ),
        SpotlightAction(
            id = "open_control_center",
            titleEn = "Control Center",
            titleAr = "مركز التحكم",
            subtitleEn = "Torch, brightness, volume & quick toggles",
            subtitleAr = "الكشاف والسطوع والصوت والأزرار السريعة",
            keywords = listOf("control", "center", "wifi", "flashlight", "torch", "تحكم", "كشاف", "واي فاي")
        ),
        SpotlightAction(
            id = "open_lock_preview",
            titleEn = "Lock Screen Preview",
            titleAr = "شاشة القفل (iOS 18)",
            subtitleEn = "Open iOS 18 lock screen style",
            subtitleAr = "فتح واجهة شاشة قفل الآيفون",
            keywords = listOf("lock", "screen", "قفل", "شاشة")
        ),
        SpotlightAction(
            id = "open_default_launcher",
            titleEn = "Set as Default Launcher",
            titleAr = "تعيين كلانشر افتراضي",
            subtitleEn = "Make El Non your Home app",
            subtitleAr = "اجعل El Non الشاشة الرئيسية",
            keywords = listOf("default", "home", "launcher", "افتراضي", "رئيسية")
        ),
        SpotlightAction(
            id = "toggle_dark_mode",
            titleEn = "Toggle Dark / Light Mode",
            titleAr = "تبديل الوضع الليلي / الفاتح",
            subtitleEn = "Switch iOS 18 appearance",
            subtitleAr = "تغيير مظهر الواجهة",
            keywords = listOf("dark", "light", "mode", "ليلي", "فاتح", "داكن")
        )
    )

    fun search(
        query: String,
        apps: List<AppItem>,
        folders: List<HomeNode.FolderNode>,
        hiddenKeys: Set<String>
    ): List<SpotlightResult> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()

        val results = mutableListOf<SpotlightResult>()

        evaluateMath(trimmed)?.let { formatted ->
            results.add(SpotlightResult.MathAnswer(trimmed, formatted))
        }

        val normalized = trimmed.lowercase()

        val matchedApps = apps
            .filter { it.componentKey !in hiddenKeys }
            .mapNotNull { app ->
                val score = scoreMatch(normalized, app.label.lowercase(), app.packageName.lowercase())
                if (score > 0) app to score else null
            }
            .sortedWith(compareByDescending<Pair<AppItem, Int>> { it.second }.thenBy { it.first.label.lowercase() })
            .take(12)
            .map { SpotlightResult.AppResult(it.first) }

        results.addAll(matchedApps)

        val matchedFolders = folders
            .filter { it.title.lowercase().contains(normalized) }
            .take(4)
            .map { SpotlightResult.FolderResult(it) }
        results.addAll(matchedFolders)

        val matchedActions = quickActions
            .filter { action ->
                action.titleEn.lowercase().contains(normalized) ||
                    action.titleAr.lowercase().contains(normalized) ||
                    action.keywords.any { it.contains(normalized) }
            }
            .take(4)
            .map { SpotlightResult.SettingResult(it) }
        results.addAll(matchedActions)

        return results
    }

    internal fun scoreMatch(query: String, label: String, pkg: String): Int {
        if (query.isEmpty()) return 0
        return when {
            label == query -> 100
            label.startsWith(query) -> 85
            label.split(' ', '-', '_').any { it.startsWith(query) } -> 70
            label.contains(query) -> 55
            isSubsequence(query, label) -> 30
            pkg.contains(query) -> 20
            else -> 0
        }
    }

    private fun isSubsequence(needle: String, haystack: String): Boolean {
        if (needle.length < 2) return false
        var ni = 0
        for (ch in haystack) {
            if (ch == needle[ni]) {
                ni++
                if (ni == needle.length) return true
            }
        }
        return false
    }

    /**
     * Lightweight safe recursive-descent arithmetic evaluator (+, -, *, /, %, parentheses).
     * Requires at least one operator so plain numbers like "2026" don't show a redundant answer.
     */
    fun evaluateMath(input: String): String? {
        val sanitized = input
            .replace('×', '*')
            .replace('÷', '/')
            .replace('−', '-')
            .replace(" ", "")
        if (sanitized.length < 3) return null
        if (!sanitized.any { it == '+' || it == '-' || it == '*' || it == '/' || it == '%' }) return null
        if (!sanitized.all { it.isDigit() || it in ".+-*/%()" }) return null
        // Reject leading unary-only numbers like "-5" with no binary operator
        if (sanitized.startsWith("-") && sanitized.drop(1).none { it in "+-*/%" }) return null

        return try {
            val parser = MathParser(sanitized)
            val value = parser.parseExpression()
            if (!parser.isAtEnd() || value.isNaN() || value.isInfinite()) return null
            if (abs(value - value.toLong()) < 1e-9 && abs(value) < 1e15) {
                DecimalFormat("#,###", DecimalFormatSymbols(Locale.US)).format(value.toLong())
            } else {
                DecimalFormat("#,###.######", DecimalFormatSymbols(Locale.US)).format(value)
            }
        } catch (_: Exception) {
            null
        }
    }

    private class MathParser(private val s: String) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= s.length

        private fun peek(): Char = if (pos < s.length) s[pos] else '\u0000'

        private fun consume(): Char = s[pos++]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (peek() == '+' || peek() == '-') {
                val op = consume()
                val right = parseTerm()
                left = if (op == '+') left + right else left - right
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parseFactor()
            while (peek() == '*' || peek() == '/' || peek() == '%') {
                val op = consume()
                val right = parseFactor()
                left = when (op) {
                    '*' -> left * right
                    '/' -> if (abs(right) < 1e-12) throw ArithmeticException("div0") else left / right
                    else -> if (abs(right) < 1e-12) throw ArithmeticException("mod0") else left % right
                }
            }
            return left
        }

        private fun parseFactor(): Double {
            if (peek() == '+') {
                consume()
                return parseFactor()
            }
            if (peek() == '-') {
                consume()
                return -parseFactor()
            }
            if (peek() == '(') {
                consume()
                val inner = parseExpression()
                if (peek() != ')') throw IllegalArgumentException("unclosed")
                consume()
                return inner
            }
            val start = pos
            var dotSeen = false
            while (peek().isDigit() || peek() == '.') {
                if (peek() == '.') {
                    if (dotSeen) throw IllegalArgumentException("bad number")
                    dotSeen = true
                }
                consume()
            }
            if (start == pos) throw IllegalArgumentException("expected number")
            return s.substring(start, pos).toDouble()
        }
    }
}
