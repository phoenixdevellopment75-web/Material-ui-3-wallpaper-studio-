package com.example.ui

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.engine.AspectRatioPreset
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ceil

/**
 * Optimized Wallpaper Viewport.
 *
 * Edge-to-edge canvas with hardware-accelerated drawWithCache rendering:
 * - Occupies the absolute full physical screen dimensions (Modifier.fillMaxSize())
 * - Smooth 60/120 FPS pinch & pan via GraphicsLayer + double-tap spring reset
 * - Official Material 3 Expressive LoadingIndicator when synthesizing
 * - Live Pixel Material You Home & Lockscreen Mockup preview overlay
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WallpaperViewport(
    bitmap: Bitmap?,
    isGenerating: Boolean,
    aspectRatioPreset: AspectRatioPreset,
    isFullscreen: Boolean,
    showLauncherMockup: Boolean,
    paletteColors: List<Color> = emptyList(),
    onFullscreenTap: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val motionPhysics = LocalMotionPhysics.current
    val scaleAnim = remember { Animatable(1f) }
    val offsetAnim = remember { Animatable(Offset.Zero, Offset.VectorConverter) }

    val transformState = rememberTransformableState { zoomChange, offsetChange, _ ->
        scope.launch {
            val nextScale = (scaleAnim.value * zoomChange).coerceIn(0.85f, 4.0f)
            scaleAnim.snapTo(nextScale)
            offsetAnim.snapTo(offsetAnim.value + offsetChange)
        }
    }

    val resetTransform: () -> Unit = {
        scope.launch {
            launch { scaleAnim.animateTo(1f, animationSpec = motionPhysics.floatSpring) }
            launch { offsetAnim.animateTo(Offset.Zero, animationSpec = motionPhysics.floatSpring.let {
                androidx.compose.animation.core.spring(dampingRatio = 0.72f, stiffness = 360f)
            }) }
        }
    }

    // Cache ImageBitmap conversion
    val imageBitmap = remember(bitmap) {
        bitmap?.asImageBitmap()
    }

    val fallbackBgColor = paletteColors.firstOrNull() ?: MaterialTheme.colorScheme.surfaceContainerLowest
    val isZoomedOrPanned = abs(scaleAnim.value - 1f) > 0.03f || offsetAnim.value.getDistance() > 12f

    Box(
        modifier = modifier
            .testTag("wallpaper_viewport_root")
            .fillMaxSize()
            .background(fallbackBgColor)
            .transformable(state = transformState)
            .pointerInput(isFullscreen, onFullscreenTap) {
                detectTapGestures(
                    onDoubleTap = { resetTransform() },
                    onTap = {
                        if (isFullscreen) {
                            onFullscreenTap?.invoke()
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // High performance edge-to-edge canvas using drawWithCache
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .testTag("wallpaper_canvas_draw_surface")
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                    translationX = offsetAnim.value.x
                    translationY = offsetAnim.value.y
                }
                .drawWithCache {
                    val canvasWidth = ceil(size.width).toInt().coerceAtLeast(1)
                    val canvasHeight = ceil(size.height).toInt().coerceAtLeast(1)
                    onDrawBehind {
                        drawRect(
                            color = fallbackBgColor,
                            size = size
                        )
                        if (imageBitmap != null && canvasWidth > 0 && canvasHeight > 0) {
                            drawImage(
                                image = imageBitmap,
                                dstOffset = IntOffset.Zero,
                                dstSize = IntSize(canvasWidth, canvasHeight),
                                filterQuality = FilterQuality.High
                            )
                        }
                    }
                }
        )

        // Subtle reset zoom pill when user pinches or pans
        AnimatedVisibility(
            visible = isZoomedOrPanned && !isFullscreen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(top = 74.dp, start = 16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                tonalElevation = 4.dp,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { resetTransform() }
                    .testTag("reset_zoom_pill")
            ) {
                Text(
                    text = String.format("%.1fx · Reset", scaleAnim.value),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Subtle Material 3 Expressive LoadingIndicator in status bar safe area
        AnimatedVisibility(
            visible = isGenerating,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 74.dp, end = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f)),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator(
                    modifier = Modifier.size(26.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Pixel Material You Home & Lockscreen Mockup Overlay
        AnimatedVisibility(
            visible = showLauncherMockup,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            LauncherMockupOverlay(paletteColors = paletteColors)
        }
    }
}
