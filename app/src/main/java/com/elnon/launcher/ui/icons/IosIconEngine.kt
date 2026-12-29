package com.elnon.launcher.ui.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.elnon.launcher.data.IconStyle

/**
 * Produces uniform iOS-style rounded squircle icon bitmaps cached in a memory-safe LRU cache.
 * Supports Light, Dark (deep charcoal backing), and Tinted (iOS 18 monochrome tint) modes.
 */
class IosIconEngine(isLowRamDevice: Boolean) {

    private val maxCacheEntries = if (isLowRamDevice) 96 else 180
    private val cache = LruCache<String, ImageBitmap>(maxCacheEntries)

    fun clear() {
        cache.evictAll()
    }

    fun getMaskedIcon(
        cacheKey: String,
        source: Bitmap,
        iconStyle: IconStyle,
        tintColor: Int,
        squircleMask: Boolean,
        outputPx: Int = 144
    ): ImageBitmap {
        val key = "$cacheKey|${iconStyle.key}|$tintColor|$squircleMask|$outputPx"
        cache.get(key)?.let { return it }

        val processed = renderMasked(source, iconStyle, tintColor, squircleMask, outputPx).asImageBitmap()
        cache.put(key, processed)
        return processed
    }

    private fun renderMasked(
        source: Bitmap,
        iconStyle: IconStyle,
        tintColor: Int,
        squircleMask: Boolean,
        size: Int
    ): Bitmap {
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)

        val clipPath = if (squircleMask) {
            createSquirclePath(size.toFloat(), size.toFloat(), size * 0.235f)
        } else {
            Path().apply { addRect(0f, 0f, size.toFloat(), size.toFloat(), Path.Direction.CW) }
        }

        val srcRect = Rect(0, 0, source.width, source.height)
        val dstRect = RectF(0f, 0f, size.toFloat(), size.toFloat())

        // Base squircle background so transparent / round icons look like full iOS tiles
        val bgColor = when (iconStyle) {
            IconStyle.DARK -> Color.parseColor("#FF1A1C20")
            IconStyle.TINTED -> Color.parseColor("#FF15161A")
            IconStyle.LIGHT -> sampleSoftBackground(source)
        }

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor }
        canvas.save()
        canvas.clipPath(clipPath)
        canvas.drawRect(dstRect, bgPaint)

        // Slight inner margin if source has transparent outer corners
        val needsInset = hasTransparentEdge(source)
        val inset = when {
            needsInset -> size * 0.10f
            squircleMask -> -size * 0.03f
            else -> 0f
        }
        val iconDst = RectF(inset, inset, size - inset, size - inset)

        val drawPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        when (iconStyle) {
            IconStyle.LIGHT -> {
                // Keep original vibrant colors
            }
            IconStyle.DARK -> {
                val cm = ColorMatrix().apply { setSaturation(0.92f) }
                // Gentle dark contrast lift
                val dim = ColorMatrix(
                    floatArrayOf(
                        0.90f, 0f, 0f, 0f, -6f,
                        0f, 0.90f, 0f, 0f, -6f,
                        0f, 0f, 0.90f, 0f, -6f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                cm.postConcat(dim)
                drawPaint.colorFilter = ColorMatrixColorFilter(cm)
            }
            IconStyle.TINTED -> {
                val r = Color.red(tintColor) / 255f
                val g = Color.green(tintColor) / 255f
                val b = Color.blue(tintColor) / 255f
                val cm = ColorMatrix(
                    floatArrayOf(
                        0.299f * r, 0.587f * r, 0.114f * r, 0f, 20f * r,
                        0.299f * g, 0.587f * g, 0.114f * g, 0f, 20f * g,
                        0.299f * b, 0.587f * b, 0.114f * b, 0f, 20f * b,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                drawPaint.colorFilter = ColorMatrixColorFilter(cm)
                if (needsInset) {
                    drawPaint.colorFilter = PorterDuffColorFilter(tintColor, PorterDuff.Mode.SRC_IN)
                }
            }
        }

        canvas.drawBitmap(source, srcRect, iconDst, drawPaint)

        // Subtle glass rim around iOS squircle
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (size * 0.015f).coerceAtLeast(1f)
            color = when (iconStyle) {
                IconStyle.LIGHT -> Color.argb(40, 255, 255, 255)
                IconStyle.DARK -> Color.argb(55, 255, 255, 255)
                IconStyle.TINTED -> Color.argb(95, Color.red(tintColor), Color.green(tintColor), Color.blue(tintColor))
            }
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
        }
        canvas.drawPath(clipPath, borderPaint)
        canvas.restore()
        return out
    }

    private fun hasTransparentEdge(bmp: Bitmap): Boolean {
        return try {
            val w = bmp.width
            val h = bmp.height
            if (w < 8 || h < 8) return false
            val corners = intArrayOf(
                bmp.getPixel(2, 2),
                bmp.getPixel(w - 3, 2),
                bmp.getPixel(2, h - 3),
                bmp.getPixel(w - 3, h - 3)
            )
            val mids = intArrayOf(
                bmp.getPixel(w / 2, 2),
                bmp.getPixel(w / 2, h - 3),
                bmp.getPixel(2, h / 2),
                bmp.getPixel(w - 3, h / 2)
            )
            corners.count { Color.alpha(it) < 200 } >= 3 || mids.count { Color.alpha(it) < 180 } >= 2
        } catch (_: Exception) {
            false
        }
    }

    private fun sampleSoftBackground(bmp: Bitmap): Int {
        return try {
            val c = bmp.getPixel(bmp.width / 2, bmp.height / 6)
            if (Color.alpha(c) > 220) {
                val r = (Color.red(c) * 0.15f + 245 * 0.85f).toInt()
                val g = (Color.green(c) * 0.15f + 245 * 0.85f).toInt()
                val b = (Color.blue(c) * 0.15f + 248 * 0.85f).toInt()
                Color.rgb(r, g, b)
            } else {
                Color.WHITE
            }
        } catch (_: Exception) {
            Color.WHITE
        }
    }

    companion object {
        fun createSquirclePath(w: Float, h: Float, radius: Float): Path {
            val r = radius.coerceAtMost(minOf(w, h) / 2f)
            val k = r * 1.18f // continuous-curvature feel close to iOS icon mask
            return Path().apply {
                moveTo(k, 0f)
                lineTo(w - k, 0f)
                cubicTo(w - r * 0.22f, 0f, w, r * 0.22f, w, k)
                lineTo(w, h - k)
                cubicTo(w, h - r * 0.22f, w - r * 0.22f, h, w - k, h)
                lineTo(k, h)
                cubicTo(r * 0.22f, h, 0f, h - r * 0.22f, 0f, h - k)
                lineTo(0f, k)
                cubicTo(0f, r * 0.22f, r * 0.22f, 0f, k, 0f)
                close()
            }
        }
    }
}
