package com.elnon.launcher.data

import android.app.Activity
import android.app.ActivityManager
import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import android.view.WindowManager
import com.elnon.launcher.service.NotificationBadgeService
import kotlin.math.roundToInt

class DeviceStatusRepository(private val context: Context) {

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager

    private val torchCameraId: String? by lazy {
        try {
            cameraManager?.cameraIdList?.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            }
        } catch (_: Exception) {
            null
        }
    }

    @Volatile
    private var torchOn: Boolean = false

    fun registerTorchCallback(onChanged: (Boolean) -> Unit): CameraManager.TorchCallback? {
        val cm = cameraManager ?: return null
        val targetId = torchCameraId ?: return null
        val cb = object : CameraManager.TorchCallback() {
            override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                if (cameraId == targetId) {
                    torchOn = enabled
                    onChanged(enabled)
                }
            }
        }
        return try {
            cm.registerTorchCallback(cb, null)
            cb
        } catch (_: Exception) {
            null
        }
    }

    fun unregisterTorchCallback(cb: CameraManager.TorchCallback?) {
        if (cb == null) return
        try {
            cameraManager?.unregisterTorchCallback(cb)
        } catch (_: Exception) {
        }
    }

    fun snapshot(activity: Activity?): DeviceStatus {
        val batteryIntent = try {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        } catch (_: Exception) {
            null
        }
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 100) ?: 100
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100)?.coerceAtLeast(1) ?: 100
        val batteryPercent = ((level * 100f) / scale).roundToInt().coerceIn(0, 100)
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0

        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)
        val totalRamMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val availRamMb = (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(0L)
        val usedRamMb = (totalRamMb - availRamMb).coerceAtLeast(0L)

        val (usedGb, totalGb) = readStorageGb()

        val maxVol = (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
        val curVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
        val ringerMode = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL

        val brightness = readBrightnessFraction(activity)
        val autoRotate = try {
            Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 1) == 1
        } catch (_: Exception) {
            false
        }

        val isLowRam = activityManager?.isLowRamDevice == true
        val canWrite = try {
            Settings.System.canWrite(context)
        } catch (_: Exception) {
            false
        }
        val canOverlay = try {
            Settings.canDrawOverlays(context)
        } catch (_: Exception) {
            false
        }

        val isNotifEnabled = isNotificationListenerEnabled()

        return DeviceStatus(
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            batteryTempC = tempTenths / 10f,
            usedRamMb = usedRamMb,
            totalRamMb = totalRamMb,
            usedStorageGb = usedGb,
            totalStorageGb = totalGb,
            isTorchOn = torchOn,
            hasFlashlight = torchCameraId != null,
            musicVolumeFraction = curVol.toFloat() / maxVol.toFloat(),
            isMuted = ringerMode == AudioManager.RINGER_MODE_SILENT,
            isVibrate = ringerMode == AudioManager.RINGER_MODE_VIBRATE,
            brightnessFraction = brightness,
            autoRotateEnabled = autoRotate,
            isLowRamDevice = isLowRam,
            isDefaultHome = isDefaultHomeLauncher(),
            canDrawOverlays = canOverlay,
            canWriteSettings = canWrite,
            notificationListenerEnabled = isNotifEnabled,
            // Android Go marks low-RAM devices where NotificationListenerService is typically disabled by OS
            notificationListenerSupported = !isLowRam || isNotifEnabled
        )
    }

    private fun readStorageGb(): Pair<Float, Float> {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val total = stat.totalBytes / (1024f * 1024f * 1024f)
            val avail = stat.availableBytes / (1024f * 1024f * 1024f)
            (total - avail).coerceAtLeast(0f) to total.coerceAtLeast(1f)
        } catch (_: Exception) {
            0f to 1f
        }
    }

    private fun readBrightnessFraction(activity: Activity?): Float {
        val windowVal = activity?.window?.attributes?.screenBrightness ?: -1f
        if (windowVal in 0f..1f) return windowVal
        return try {
            val sysVal = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 140)
            (sysVal / 255f).coerceIn(0.05f, 1f)
        } catch (_: Exception) {
            0.55f
        }
    }

    fun toggleTorch(): Boolean {
        val cm = cameraManager ?: return false
        val id = torchCameraId ?: return false
        val target = !torchOn
        return try {
            cm.setTorchMode(id, target)
            torchOn = target
            true
        } catch (_: Exception) {
            false
        }
    }

    fun setMusicVolume(fraction: Float) {
        val am = audioManager ?: return
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val target = (fraction.coerceIn(0f, 1f) * max).roundToInt()
        try {
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        } catch (_: Exception) {
        }
    }

    fun cycleRingerMode() {
        val am = audioManager ?: return
        try {
            val next = when (am.ringerMode) {
                AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
                AudioManager.RINGER_MODE_VIBRATE -> AudioManager.RINGER_MODE_SILENT
                else -> AudioManager.RINGER_MODE_NORMAL
            }
            am.ringerMode = next
        } catch (_: Exception) {
        }
    }

    fun setBrightness(fraction: Float, activity: Activity?) {
        val clamped = fraction.coerceIn(0.05f, 1f)
        val wroteSystem = try {
            if (Settings.System.canWrite(context)) {
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                )
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS,
                    (clamped * 255f).roundToInt().coerceIn(5, 255)
                )
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
        if (!wroteSystem && activity != null) {
            val lp = activity.window.attributes
            lp.screenBrightness = clamped
            activity.window.attributes = lp
        } else if (wroteSystem && activity != null) {
            val lp = activity.window.attributes
            lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            activity.window.attributes = lp
        }
    }

    fun toggleAutoRotate(): Boolean {
        return try {
            if (!Settings.System.canWrite(context)) {
                requestWriteSettingsPermission()
                return false
            }
            val current = Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 1)
            val next = if (current == 1) 0 else 1
            Settings.System.putInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, next)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun isDefaultHomeLauncher(): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolve = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            resolve?.activityInfo?.packageName == context.packageName
        } catch (_: Exception) {
            false
        }
    }

    fun isNotificationListenerEnabled(): Boolean {
        return try {
            val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners") ?: ""
            val expected = ComponentName(context, NotificationBadgeService::class.java).flattenToString()
            flat.contains(expected) || flat.contains(context.packageName)
        } catch (_: Exception) {
            false
        }
    }

    fun requestDefaultHome(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = activity.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                try {
                    @Suppress("DEPRECATION")
                    activity.startActivityForResult(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME), REQ_HOME_ROLE)
                    return
                } catch (_: Exception) {
                }
            }
        }
        try {
            activity.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        } catch (_: Exception) {
            openSystemSettings(Settings.ACTION_SETTINGS)
        }
    }

    fun requestOverlayPermission() {
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
            openSystemSettings(Settings.ACTION_SETTINGS)
        }
    }

    fun requestWriteSettingsPermission() {
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
            openSystemSettings(Settings.ACTION_SETTINGS)
        }
    }

    fun requestNotificationListenerSettings() {
        try {
            context.startActivity(
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Exception) {
            openSystemSettings(Settings.ACTION_SETTINGS)
        }
    }

    fun openSystemSettings(action: String) {
        try {
            context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) {
            }
        }
    }

    fun openWifiPanel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                context.startActivity(Intent(Settings.Panel.ACTION_WIFI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            } catch (_: Exception) {
            }
        }
        openSystemSettings(Settings.ACTION_WIFI_SETTINGS)
    }

    fun openInternetPanel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                context.startActivity(Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            } catch (_: Exception) {
            }
        }
        openSystemSettings(Settings.ACTION_DATA_ROAMING_SETTINGS)
    }

    fun openBluetoothSettings() = openSystemSettings(Settings.ACTION_BLUETOOTH_SETTINGS)
    fun openAirplaneSettings() = openSystemSettings(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
    fun openBatterySaverSettings() = openSystemSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS)
    fun openDndSettings() = openSystemSettings(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
    fun openDisplaySettings() = openSystemSettings(Settings.ACTION_DISPLAY_SETTINGS)

    fun openCamera() {
        try {
            val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) {
            }
        }
    }

    fun openAlarms() {
        try {
            context.startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
        }
    }

    fun openCalculator(apps: List<AppItem>, appRepo: AppRepository) {
        val calc = apps.firstOrNull { it.iosIconKind == IosIconKind.CALCULATOR }
        if (calc != null) appRepo.launchApp(calc)
    }

    fun expandSystemNotificationShade() {
        try {
            @Suppress("WrongConstant")
            val sbService = context.getSystemService("statusbar") ?: return
            val sbManager = Class.forName("android.app.StatusBarManager")
            sbManager.getMethod("expandNotificationsPanel").invoke(sbService)
        } catch (_: Exception) {
        }
    }

    companion object {
        const val REQ_HOME_ROLE = 4102
    }
}
