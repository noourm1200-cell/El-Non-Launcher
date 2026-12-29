package com.elnon.launcher

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import com.elnon.launcher.data.WallpaperId
import com.elnon.launcher.ui.screens.LauncherRootScreen
import com.elnon.launcher.ui.state.LauncherController
import com.elnon.launcher.ui.theme.ElNonTheme

class MainActivity : ComponentActivity() {

    private lateinit var controller: LauncherController
    private var homeResetCallback: (() -> Unit)? = null

    private val pickWallpaperLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            controller.updateSettings(this) { s ->
                s.copy(customWallpaperUri = uri.toString())
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        controller = LauncherController(this)
        controller.start(this)

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (!controller.handleBackPress()) {
                        // Home launcher stays on Home Screen instead of closing to an empty screen
                        homeResetCallback?.invoke()
                    }
                }
            }
        )

        setContent {
            val settings = controller.layout.settings
            LaunchedEffect(settings.wallpaperId, settings.customWallpaperUri) {
                if (settings.wallpaperId == WallpaperId.SYSTEM && settings.customWallpaperUri == null) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
                }
            }

            ElNonTheme(
                themeMode = settings.themeMode,
                languagePref = settings.languagePref,
                wallpaperIsLight = settings.wallpaperId.isLightSurface && settings.customWallpaperUri == null
            ) {
                LauncherRootScreen(
                    controller = controller,
                    activity = this,
                    onPickGalleryWallpaper = {
                        try {
                            pickWallpaperLauncher.launch(arrayOf("image/*"))
                        } catch (_: Exception) {
                        }
                    },
                    registerHomeReset = { cb -> homeResetCallback = cb }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        controller.refreshStatus(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            controller.onHomeIntent { homeResetCallback?.invoke() }
        }
    }

    override fun onDestroy() {
        controller.destroy()
        super.onDestroy()
    }
}
