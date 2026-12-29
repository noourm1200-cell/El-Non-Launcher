package com.elnon.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Process
import android.os.UserHandle
import android.provider.Settings
import java.net.URLEncoder

class AppRepository(private val context: Context, isLowRamDevice: Boolean) {

    private val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
    private val pm = context.packageManager
    private val iconRenderPx = if (isLowRamDevice) 128 else 160

    fun loadInstalledApps(): List<AppItem> {
        val items = mutableListOf<AppItem>()
        val seen = mutableSetOf<String>()

        val activities: List<LauncherActivityInfo> = try {
            launcherApps?.getActivityList(null, Process.myUserHandle()).orEmpty()
        } catch (_: Exception) {
            emptyList()
        }

        if (activities.isNotEmpty()) {
            for (info in activities) {
                val pkg = info.applicationInfo.packageName
                val cls = info.name
                val key = "$pkg/$cls"
                if (!seen.add(key)) continue
                // Skip showing duplicate El Non launcher icon inside its own grid; we expose El Non Settings directly instead
                if (pkg == context.packageName) continue

                val appInfo = info.applicationInfo
                val label = info.label?.toString()?.takeIf { it.isNotBlank() } ?: pkg
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val rawBitmap = try {
                    drawableToBitmap(info.getBadgedIcon(0), iconRenderPx)
                } catch (_: Exception) {
                    null
                }

                items.add(
                    AppItem(
                        packageName = pkg,
                        activityName = cls,
                        label = label,
                        category = AppCategorizer.categorize(pkg, label, appInfo.category, isSystem),
                        iosIconKind = AppCategorizer.detectIosIconKind(pkg, label),
                        installedTimeMs = info.firstInstallTime,
                        isSystemApp = isSystem,
                        rawBitmap = rawBitmap
                    )
                )
            }
        } else {
            // Safe fallback using PackageManager.queryIntentActivities
            val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = pm.queryIntentActivities(mainIntent, 0)
            for (ri in resolved) {
                val pkg = ri.activityInfo.packageName
                val cls = ri.activityInfo.name
                val key = "$pkg/$cls"
                if (!seen.add(key) || pkg == context.packageName) continue
                val appInfo = ri.activityInfo.applicationInfo
                val label = ri.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val installTime = try {
                    pm.getPackageInfo(pkg, 0).firstInstallTime
                } catch (_: Exception) {
                    0L
                }
                val rawBitmap = try {
                    drawableToBitmap(ri.loadIcon(pm), iconRenderPx)
                } catch (_: Exception) {
                    null
                }

                items.add(
                    AppItem(
                        packageName = pkg,
                        activityName = cls,
                        label = label,
                        category = AppCategorizer.categorize(pkg, label, appInfo.category, isSystem),
                        iosIconKind = AppCategorizer.detectIosIconKind(pkg, label),
                        installedTimeMs = installTime,
                        isSystemApp = isSystem,
                        rawBitmap = rawBitmap
                    )
                )
            }
        }

        // Virtual El Non Settings entry so users can always find it in Home / Spotlight / App Library
        items.add(createElNonSettingsItem())

        return items.sortedBy { it.label.lowercase() }
    }

    fun createElNonSettingsItem(): AppItem = AppItem(
        packageName = context.packageName,
        activityName = VIRTUAL_SETTINGS_ACTIVITY,
        label = "El Non",
        category = AppCategory.UTILITIES,
        iosIconKind = IosIconKind.EL_NON_SETTINGS,
        installedTimeMs = Long.MAX_VALUE,
        isSystemApp = false,
        rawBitmap = null
    )

    fun launchApp(app: AppItem): Boolean {
        if (app.activityName == VIRTUAL_SETTINGS_ACTIVITY) return false
        return try {
            val component = ComponentName(app.packageName, app.activityName)
            if (launcherApps != null) {
                launcherApps.startMainActivity(component, Process.myUserHandle(), null, null)
            } else {
                val intent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    this.component = component
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                }
                context.startActivity(intent)
            }
            true
        } catch (_: Exception) {
            try {
                val fallback = pm.getLaunchIntentForPackage(app.packageName)
                if (fallback != null) {
                    fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(fallback)
                    true
                } else {
                    false
                }
            } catch (_: Exception) {
                false
            }
        }
    }

    fun openAppInfo(packageName: String) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun uninstallApp(packageName: String) {
        if (packageName == context.packageName) return
        try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun openWebSearch(query: String) {
        try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=$encoded")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun registerPackageCallback(onChanged: () -> Unit): LauncherApps.Callback? {
        val la = launcherApps ?: return null
        val cb = object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String?, user: UserHandle?) = onChanged()
            override fun onPackageAdded(packageName: String?, user: UserHandle?) = onChanged()
            override fun onPackageChanged(packageName: String?, user: UserHandle?) = onChanged()
            override fun onPackagesAvailable(packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean) = onChanged()
            override fun onPackagesUnavailable(packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean) = onChanged()
        }
        return try {
            la.registerCallback(cb)
            cb
        } catch (_: Exception) {
            null
        }
    }

    fun unregisterPackageCallback(callback: LauncherApps.Callback?) {
        if (callback == null) return
        try {
            launcherApps?.unregisterCallback(callback)
        } catch (_: Exception) {
        }
    }

    private fun drawableToBitmap(drawable: Drawable, targetPx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null &&
            drawable.bitmap.width <= targetPx * 2 && drawable.bitmap.height <= targetPx * 2
        ) {
            return drawable.bitmap
        }
        val bitmap = Bitmap.createBitmap(targetPx, targetPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        if (drawable is AdaptiveIconDrawable) {
            drawable.setBounds(0, 0, targetPx, targetPx)
            drawable.draw(canvas)
        } else {
            drawable.setBounds(0, 0, targetPx, targetPx)
            drawable.draw(canvas)
        }
        return bitmap
    }

    companion object {
        const val VIRTUAL_SETTINGS_ACTIVITY = "com.elnon.launcher.VIRTUAL_SETTINGS"
    }
}
