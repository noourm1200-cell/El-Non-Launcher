package com.elnon.launcher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elnon.launcher.data.AppItem
import com.elnon.launcher.data.IconStyle
import com.elnon.launcher.data.LauncherSettings
import com.elnon.launcher.ui.icons.Glyph
import com.elnon.launcher.ui.icons.IosGlyph
import com.elnon.launcher.ui.icons.IosIconEngine
import com.elnon.launcher.ui.icons.IosSystemIcon
import com.elnon.launcher.ui.theme.LocalIosPalette

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconTile(
    app: AppItem,
    settings: LauncherSettings,
    iconEngine: IosIconEngine,
    iconSize: Dp = 60.dp,
    showLabel: Boolean = settings.showLabels && !settings.largeIcons,
    badgeCount: Int = 0,
    isEditMode: Boolean = false,
    jiggleSeed: Int = 0,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onRemoveClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalIosPalette.current
    val effectiveSize = if (settings.largeIcons) iconSize + 8.dp else iconSize

    val rotation = if (isEditMode && !settings.lowRamSmoothMode) {
        val transition = rememberInfiniteTransition(label = "jiggle_$jiggleSeed")
        val angle by transition.animateFloat(
            initialValue = -1.8f,
            targetValue = 1.8f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 140 + (jiggleSeed % 5) * 18, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "angle"
        )
        if (jiggleSeed % 2 == 0) angle else -angle
    } else {
        0f
    }

    Column(
        modifier = modifier
            .graphicsLayer { rotationZ = rotation }
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Box(contentAlignment = Alignment.Center) {
            AppIconArtwork(
                app = app,
                settings = settings,
                iconEngine = iconEngine,
                size = effectiveSize,
                useShadow = !settings.lowRamSmoothMode
            )

            // Notification red dot badge (iOS 18 style)
            if (!isEditMode && badgeCount > 0 && settings.showNotificationBadges) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 5.dp, y = (-5).dp)
                        .size(if (badgeCount > 9) 22.dp else 19.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF3B30)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            // Jiggle mode minus badge
            if (isEditMode && onRemoveClick != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xDCEBEBF5))
                        .clickable { onRemoveClick() },
                    contentAlignment = Alignment.Center
                ) {
                    IosGlyph(Glyph.MINUS, Color(0xFF1C1C1E), size = 13.dp)
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = app.label,
                color = palette.textOnWallpaper,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .widthIn(max = effectiveSize + 18.dp)
                    .padding(horizontal = 2.dp)
            )
        }
    }
}

@Composable
fun AppIconArtwork(
    app: AppItem,
    settings: LauncherSettings,
    iconEngine: IosIconEngine,
    size: Dp,
    useShadow: Boolean = false
) {
    val tintColor = Color(settings.tintColorHex)
    val shape = RoundedCornerShape(size * 0.235f)
    val shadowMod = if (useShadow) {
        Modifier.shadow(elevation = 4.dp, shape = shape, clip = false)
    } else {
        Modifier
    }

    val iosKind = app.iosIconKind
    if (settings.useIosSystemIcons && iosKind != null) {
        IosSystemIcon(
            kind = iosKind,
            iconStyle = settings.iconStyle,
            tintColor = tintColor,
            size = size,
            modifier = shadowMod.size(size)
        )
    } else if (app.rawBitmap != null) {
        val masked = remember(
            app.componentKey,
            settings.iconStyle,
            settings.tintColorHex,
            settings.squircleMaskAll,
            settings.lowRamSmoothMode
        ) {
            iconEngine.getMaskedIcon(
                cacheKey = app.componentKey,
                source = app.rawBitmap,
                iconStyle = settings.iconStyle,
                tintColor = tintColor.toArgb(),
                squircleMask = settings.squircleMaskAll,
                outputPx = if (settings.lowRamSmoothMode) 112 else 144
            )
        }
        Image(
            bitmap = masked,
            contentDescription = app.label,
            modifier = shadowMod
                .size(size)
                .clip(shape)
        )
    } else {
        // Fallback monogram squircle
        val bg = when (settings.iconStyle) {
            IconStyle.DARK, IconStyle.TINTED -> Color(0xFF1E2026)
            IconStyle.LIGHT -> Color(0xFF0A84FF)
        }
        Box(
            modifier = shadowMod
                .size(size)
                .clip(shape)
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = app.label.take(1).uppercase(),
                color = if (settings.iconStyle == IconStyle.TINTED) tintColor else Color.White,
                fontSize = (size.value * 0.42f).sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
