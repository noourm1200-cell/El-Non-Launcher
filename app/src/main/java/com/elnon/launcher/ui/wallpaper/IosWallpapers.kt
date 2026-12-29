package com.elnon.launcher.ui.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.net.Uri
import com.elnon.launcher.data.WallpaperId

/**
 * Generates crisp procedural iOS 18 ribbon/orb wallpapers into a single cached Bitmap
 * so home screen scrolling stays silky at 120Hz on Redmi A5 with minimal RAM use.
 */
object IosWallpapers {

    private var cachedKey: String? = null
    private var cachedBitmap: Bitmap? = null

    fun renderWallpaper(
        context: Context,
        id: WallpaperId,
        customUri: String?,
        width: Int = 720,
        height: Int = 1640
    ): Bitmap? {
        if (id == WallpaperId.SYSTEM) return null
        val key = "${id.key}|$customUri|$width|$height"
        if (cachedKey == key && cachedBitmap != null) return cachedBitmap

        if (!customUri.isNullOrBlank()) {
            loadCustomBitmap(context, customUri, width, height)?.let { custom ->
                cachedKey = key
                cachedBitmap = custom
                return custom
            }
        }

        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val w = width.toFloat()
        val h = height.toFloat()

        data class Spec(val bgTop: Int, val bgBot: Int, val orb1: Int, val orb2: Int, val orb3: Int, val ribbon: Int)

        val spec = when (id) {
            WallpaperId.IOS18_AZURE -> Spec(
                0xFF040D1E.toInt(), 0xFF0A2A5E.toInt(),
                0xFF00C2FF.toInt(), 0xFF3E63DD.toInt(), 0xFFFF5CA8.toInt(), 0x664DA3FF
            )
            WallpaperId.IOS18_VIOLET -> Spec(
                0xFF0B061A.toInt(), 0xFF1F1147.toInt(),
                0xFFA855F7.toInt(), 0xFFEC4899.toInt(), 0xFF38BDF8.toInt(), 0x669B72FF
            )
            WallpaperId.IOS18_TITANIUM_DESERT -> Spec(
                0xFF120C08.toInt(), 0xFF3A2416.toInt(),
                0xFFD49A6A.toInt(), 0xFFA66B3E.toInt(), 0xFFE8C69F.toInt(), 0x55E2B88D
            )
            WallpaperId.IOS18_TEAL -> Spec(
                0xFF041418.toInt(), 0xFF0B3B3F.toInt(),
                0xFF2DD4BF.toInt(), 0xFF0EA5E9.toInt(), 0xFF34D399.toInt(), 0x554DE8CE
            )
            WallpaperId.IOS18_LIGHT_PEARL -> Spec(
                0xFFF5F7FB.toInt(), 0xFFE2E8F4.toInt(),
                0xFF93C5FD.toInt(), 0xFFF9A8D4.toInt(), 0xFFA5F3FC.toInt(), 0x77FFFFFF
            )
            WallpaperId.IOS18_MIDNIGHT -> Spec(
                0xFF020308.toInt(), 0xFF0B1120.toInt(),
                0xFF1E3A8A.toInt(), 0xFF312E81.toInt(), 0xFF0F766E.toInt(), 0x443B82F6
            )
            WallpaperId.IOS18_SUNSET -> Spec(
                0xFF1C0A18.toInt(), 0xFF4A182B.toInt(),
                0xFFFF7A18.toInt(), 0xFFFF375F.toInt(), 0xFFFACC15.toInt(), 0x55FF8F5A
            )
            WallpaperId.SYSTEM -> return null
        }

        val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w * 0.3f, h, spec.bgTop, spec.bgBot, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, h, basePaint)

        // Signature layered iOS 18 glowing color pools
        drawOrb(canvas, w * 0.18f, h * 0.24f, w * 0.95f, spec.orb1, 0.85f)
        drawOrb(canvas, w * 0.88f, h * 0.42f, w * 1.05f, spec.orb2, 0.80f)
        drawOrb(canvas, w * 0.35f, h * 0.78f, w * 1.10f, spec.orb3, 0.65f)

        // Sweeping frosted glass ribbon arcs
        val ribbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = w * 0.24f
            color = spec.ribbon
            shader = LinearGradient(0f, h * 0.15f, w, h * 0.85f, withAlpha(spec.orb1, 130), withAlpha(spec.orb2, 40), Shader.TileMode.CLAMP)
        }
        canvas.drawArc(-w * 0.55f, h * 0.08f, w * 1.35f, h * 0.74f, 195f, 145f, false, ribbonPaint)

        val ribbonPaint2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = w * 0.16f
            shader = LinearGradient(w, h * 0.28f, 0f, h * 0.95f, withAlpha(spec.orb3, 120), withAlpha(Color.WHITE, 25), Shader.TileMode.CLAMP)
        }
        canvas.drawArc(-w * 0.35f, h * 0.36f, w * 1.55f, h * 1.02f, 15f, 155f, false, ribbonPaint2)

        // Subtle vignette for crisp white icon label readability (skip on Light Pearl)
        if (!id.isLightSurface) {
            val vignette = Paint().apply {
                shader = LinearGradient(0f, 0f, 0f, h, Color.argb(60, 0, 0, 0), Color.argb(105, 0, 0, 0), Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, w, h, vignette)
        }

        cachedKey = key
        cachedBitmap = bmp
        return bmp
    }

    fun applyToSystemWallpaper(context: Context, id: WallpaperId, customUri: String?): Boolean {
        return try {
            val bmp = renderWallpaper(context, id, customUri, 720, 1640) ?: return false
            val wm = WallpaperManager.getInstance(context)
            wm.setBitmap(bmp)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun loadCustomBitmap(context: Context, uriString: String, reqW: Int, reqH: Int): Bitmap? {
        return try {
            val uri = Uri.parse(uriString)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (bounds.outWidth / sample > reqW * 2 && bounds.outHeight / sample > reqH * 2) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        } catch (_: Exception) {
            null
        }
    }

    private fun drawOrb(canvas: Canvas, cx: Float, cy: Float, radius: Float, color: Int, alpha: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, radius,
                withAlpha(color, (alpha * 255).toInt()),
                withAlpha(color, 0),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius, paint)
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }
}
