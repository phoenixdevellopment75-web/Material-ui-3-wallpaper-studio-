package com.example.ui

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.AspectRatioPreset
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WallpaperCanvasPreview(
    bitmap: Bitmap?,
    isGenerating: Boolean,
    aspectRatioPreset: AspectRatioPreset,
    isFullscreen: Boolean,
    showLauncherMockup: Boolean,
    paletteColors: List<Color> = emptyList(),
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    val transformState = rememberTransformableState { zoomChange, offsetChange, _ ->
        scale = (scale * zoomChange).coerceIn(0.8f, 3.5f)
        offset += offsetChange
    }

    Box(
        modifier = modifier
            .testTag("wallpaper_preview_container")
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .transformable(state = transformState),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Procedural Wallpaper Output",
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    ),
                contentScale = ContentScale.Crop
            )
        }

            // Real-time calculation M3 shape morph loader overlay
            AnimatedVisibility(
                visible = isGenerating,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Box(
                    modifier = Modifier
                        .padding(16.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    M3ShapeMorphLoader(
                        size = 26.dp,
                        paletteColors = paletteColors,
                        primaryColor = MaterialTheme.colorScheme.primary,
                        secondaryColor = MaterialTheme.colorScheme.tertiary,
                        showGlow = false
                    )
                }
            }

            if (bitmap == null && isGenerating) {
                M3ShapeMorphLoader(
                    size = 64.dp,
                    paletteColors = paletteColors,
                    primaryColor = MaterialTheme.colorScheme.primary,
                    secondaryColor = MaterialTheme.colorScheme.tertiary
                )
            }

            // Mock Android Launcher Overlay (Clock, widgets, search pill, dock apps)
            AnimatedVisibility(
                visible = showLauncherMockup,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                LauncherMockupOverlay()
            }
        }
}

@Composable
fun LauncherMockupOverlay(
    paletteColors: List<Color> = emptyList()
) {
    val currentTime = remember {
        SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())
    }
    val currentHour = remember {
        SimpleDateFormat("HH", Locale.getDefault()).format(Date())
    }
    val currentMin = remember {
        SimpleDateFormat("mm", Locale.getDefault()).format(Date())
    }
    val currentDate = remember {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
    }

    val containerTint = paletteColors.getOrNull(1)?.copy(alpha = 0.78f)
        ?: MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.86f)
    val iconTint = paletteColors.lastOrNull()
        ?: MaterialTheme.colorScheme.onPrimaryContainer
    val pillBg = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f)
    val pillFg = MaterialTheme.colorScheme.onSurface

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 32.dp)
            .testTag("launcher_mockup_overlay")
    ) {
        // Material You Pixel-Style Stacked Lockscreen / Home Clock + At-A-Glance Pill
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 72.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = pillBg,
                tonalElevation = 4.dp
            ) {
                Text(
                    text = currentDate,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = pillFg,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = currentHour,
                    fontSize = 72.sp,
                    lineHeight = 68.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.94f),
                    letterSpacing = (-2).sp
                )
                Text(
                    text = currentMin,
                    fontSize = 72.sp,
                    lineHeight = 68.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.88f),
                    letterSpacing = (-2).sp
                )
            }
        }

        // Bottom Material You Search Pill & Themed App Icons
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .height(48.dp),
                shape = CircleShape,
                color = pillBg,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = pillFg,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Search apps & web",
                            style = MaterialTheme.typography.bodyMedium,
                            color = pillFg.copy(alpha = 0.72f)
                        )
                    }
                    Text(
                        text = currentTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = pillFg.copy(alpha = 0.6f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(0.94f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MockAppIcon(Icons.Default.Phone, containerTint, iconTint)
                MockAppIcon(Icons.Default.Chat, containerTint, iconTint)
                MockAppIcon(Icons.Default.Language, containerTint, iconTint)
                MockAppIcon(Icons.Default.CameraAlt, containerTint, iconTint)
                MockAppIcon(Icons.Default.Settings, containerTint, iconTint)
            }
        }
    }
}

@Composable
private fun MockAppIcon(icon: ImageVector, containerColor: Color, iconTint: Color) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
    }
}
