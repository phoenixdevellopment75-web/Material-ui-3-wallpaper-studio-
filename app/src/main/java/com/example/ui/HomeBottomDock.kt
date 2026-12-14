package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.palette.ColorPalette
import kotlinx.coroutines.launch

/**
 * Material 3 Expressive Shape Command Dock for the Home Page.
 * Supports:
 * - DETACHED_CAPSULE: Elevated floating pill above navigation bar.
 * - ATTACHED_BAR: Docked flush against bottom edge with integrated export flank.
 * Features shape-morphing spring feedback on primary shuffle & studio toggles,
 * plus conditional Seed Undo pill when history is available.
 */
@Composable
fun HomeBottomDock(
    patternIcon: ImageVector,
    patternName: String,
    palette: ColorPalette,
    dockMode: BottomDockMode,
    isStudioMode: Boolean,
    canUndoSeed: Boolean = false,
    onOpenStyleSheet: () -> Unit,
    onToggleStudio: () -> Unit,
    onGenerate: () -> Unit,
    onUndoSeed: () -> Unit = {},
    onOpenPaletteSheet: () -> Unit,
    onSaveStylePreset: () -> Unit,
    onOpenSavedDesigns: () -> Unit = onSaveStylePreset,
    onExportWallpaper: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val motionPhysics = LocalMotionPhysics.current
    val generateBounce = remember { Animatable(1f) }
    val generateInteraction = remember { MutableInteractionSource() }
    val isGeneratePressed by generateInteraction.collectIsPressedAsState()

    val generateCorner by animateDpAsState(
        targetValue = if (isGeneratePressed) 16.dp else 27.dp,
        animationSpec = motionPhysics.dpSpring,
        label = "generate_shape_morph"
    )
    val studioCorner by animateDpAsState(
        targetValue = if (isStudioMode) 16.dp else 24.dp,
        animationSpec = motionPhysics.dpSpring,
        label = "studio_shape_morph"
    )

    val containerShape = if (dockMode == BottomDockMode.ATTACHED_BAR) {
        RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
    } else {
        RoundedCornerShape(34.dp)
    }

    val containerModifier = if (dockMode == BottomDockMode.ATTACHED_BAR) {
        modifier
            .fillMaxWidth()
            .wrapContentHeight()
    } else {
        modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .height(68.dp)
    }

    Surface(
        shape = containerShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 8.dp,
        shadowElevation = 6.dp,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        ),
        modifier = containerModifier
            .clip(containerShape)
            .testTag("home_bottom_dock")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (dockMode == BottomDockMode.ATTACHED_BAR) {
                        Modifier
                            .navigationBarsPadding()
                            .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 12.dp)
                    } else {
                        Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    }
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Style Pill (Horizontal Pill with Tune glyph)
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier
                    .height(48.dp)
                    .clip(CircleShape)
                    .clickable { onOpenStyleSheet() }
                    .testTag("home_dock_style_pill")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Style Tuning",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = patternName.split(" ").firstOrNull() ?: "Style",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 2. Studio Toggle Pill (Morphing Circle -> Squircle)
            Surface(
                shape = RoundedCornerShape(studioCorner),
                color = if (isStudioMode) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(studioCorner))
                    .clickable { onToggleStudio() }
                    .testTag("home_dock_studio_pill")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = if (isStudioMode) Icons.Default.Brush else Icons.Default.Architecture,
                        contentDescription = "Toggle Studio Mode",
                        tint = if (isStudioMode) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Optional Undo Seed Pill
            AnimatedVisibility(
                visible = canUndoSeed && !isStudioMode,
                enter = fadeIn() + expandHorizontally(),
                exit = fadeOut() + shrinkHorizontally()
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable { onUndoSeed() }
                        .testTag("home_dock_undo_seed_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Undo,
                            contentDescription = "Previous Seed",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            // 3. Prominent Center Expressive Morphing Generate Button
            Surface(
                shape = RoundedCornerShape(generateCorner),
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .size(54.dp)
                    .scale(generateBounce.value)
                    .clip(RoundedCornerShape(generateCorner))
                    .clickable(
                        interactionSource = generateInteraction,
                        indication = null
                    ) {
                        scope.launch {
                            generateBounce.animateTo(0.88f, animationSpec = motionPhysics.floatSpring)
                            generateBounce.animateTo(1.0f, animationSpec = motionPhysics.floatSpring)
                        }
                        onGenerate()
                    }
                    .testTag("home_dock_generate_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.Casino,
                        contentDescription = "Generate Wallpaper",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }

            // 4. Palette Asymmetric Tri-Dot Pill
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onOpenPaletteSheet() }
                    .testTag("home_dock_palette_pill")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val previewColors = palette.colors.take(3).ifEmpty {
                        listOf(Color(0xFF263238), Color(0xFF607D8B), Color(0xFFB0BEC5))
                    }
                    previewColors.forEach { col ->
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(col)
                        )
                    }
                }
            }

            // 5. Saved Styles / Presets Squircle Badge
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenSavedDesigns() }
                    .testTag("home_dock_save_preset_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "Saved Styles & Canvas Presets",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // 6. Flank Export button (When in Attached Bar mode)
            if (dockMode == BottomDockMode.ATTACHED_BAR) {
                IconButton(
                    onClick = onExportWallpaper,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("home_dock_attached_export_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Export Wallpaper",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
