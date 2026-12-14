package com.example.ui

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SheetState
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.AspectRatioPreset
import com.example.engine.PatternCategory
import com.example.engine.ProceduralRenderer
import com.example.engine.WallpaperParams
import com.example.engine.WallpaperPatternType
import com.example.palette.ColorPalette
import com.example.palette.PaletteEngine

/**
 * Compact, content-wrapping bottom sheet wrapper for Generator Style & Tuning.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneratorStyleBottomSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .testTag("generator_style_bottom_sheet"),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 6.dp,
        scrimColor = Color.Black.copy(alpha = 0.4f),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.outlineVariant
            )
        },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
                .wrapContentHeight()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Generator Style & Tuning",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Browse 18 engines & tune parameters live",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            content()
        }
    }
}

/**
 * Material 3 Expressive Style & Tuning Sheet with live visual engine cards,
 * category filters, subtype variations, parametric sliders, and tone controls.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneratorStyleSheet(
    params: WallpaperParams,
    hapticStrength: HapticStrength,
    onParamsChange: ((WallpaperParams) -> WallpaperParams) -> Unit,
    onPatternSelect: (WallpaperPatternType) -> Unit,
    onAspectRatioChange: (AspectRatioPreset) -> Unit,
    onResetTuning: () -> Unit = {},
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf(PatternCategory.ALL) }
    val tabTitles = listOf("Pattern", "Tuning", "Geometry")

    GeneratorStyleBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = {
                            if (hapticStrength != HapticStrength.OFF) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            selectedTab = index
                        },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (selectedTab) {
                    0 -> { // Visual Style Gallery & Subtypes
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PatternCategory.entries.forEach { category ->
                                val isCatSelected = category == selectedCategory
                                FilterChip(
                                    selected = isCatSelected,
                                    onClick = {
                                        if (hapticStrength != HapticStrength.OFF) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        selectedCategory = category
                                    },
                                    label = { Text(category.displayName) },
                                    shape = CircleShape,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }

                        // Subtypes for active pattern
                        if (params.patternType.subTypes.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "${params.patternType.displayName} Variations",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = params.patternType.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    params.patternType.subTypes.forEachIndexed { index, subType ->
                                        val isSelected = params.subTypeIndex == index
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                if (hapticStrength != HapticStrength.OFF) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                                onParamsChange { it.copy(subTypeIndex = index) }
                                            },
                                            label = { Text(subType) },
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Wireframe Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Wireframe Outline Mode",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Render hollow architectural vector strokes",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = params.isWireframe,
                                onCheckedChange = { checked ->
                                    onParamsChange { it.copy(isWireframe = checked) }
                                }
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                        // 2-Column Visual Pattern Cards
                        val filteredPatterns = remember(selectedCategory) {
                            if (selectedCategory == PatternCategory.ALL) {
                                WallpaperPatternType.entries
                            } else {
                                WallpaperPatternType.entries.filter { it.category == selectedCategory }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filteredPatterns.chunked(2).forEach { rowPatterns ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowPatterns.forEach { pattern ->
                                        PatternPreviewCard(
                                            pattern = pattern,
                                            isSelected = pattern == params.patternType,
                                            palette = if (pattern == params.patternType) params.palette else PaletteEngine.getDefaultPaletteForPattern(pattern),
                                            onClick = {
                                                if (hapticStrength != HapticStrength.OFF) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                                onPatternSelect(pattern)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (rowPatterns.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    1 -> { // Parametric Tuning
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Parameters",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            FilledTonalButton(
                                onClick = {
                                    if (hapticStrength != HapticStrength.OFF) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onResetTuning()
                                },
                                shape = CircleShape,
                                modifier = Modifier.testTag("reset_tuning_button")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reset", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Complexity & Density", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = String.format("%.2fx", params.complexity),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = params.complexity,
                                onValueChange = { comp -> onParamsChange { it.copy(complexity = comp) } },
                                valueRange = 0.5f..2.5f
                            )
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Stroke Weight", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = String.format("%.1fdp", params.lineWidth),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = params.lineWidth,
                                onValueChange = { lw -> onParamsChange { it.copy(lineWidth = lw) } },
                                valueRange = 1.0f..12.0f
                            )
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Base Scale Factor", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = String.format("%.2fx", params.scale),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = params.scale,
                                onValueChange = { sc -> onParamsChange { it.copy(scale = sc) } },
                                valueRange = 0.5f..2.5f
                            )
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Wave Distortion & Warp", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = String.format("%.1f%%", params.distortion * 100f),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = params.distortion,
                                onValueChange = { dist -> onParamsChange { it.copy(distortion = dist) } },
                                valueRange = 0.0f..1.0f
                            )
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Grain,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(text = "Film Grain Texture", style = MaterialTheme.typography.bodySmall)
                                }
                                Text(
                                    text = "${(params.filmGrain * 100).toInt()}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Slider(
                                value = params.filmGrain,
                                onValueChange = { grain -> onParamsChange { it.copy(filmGrain = grain) } },
                                valueRange = 0.0f..1.0f,
                                modifier = Modifier.testTag("film_grain_slider")
                            )
                        }

                        if (params.patternType == WallpaperPatternType.STACKED_PILLS) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            Text(
                                text = "Pill Geometry",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Pill Width", style = MaterialTheme.typography.bodySmall)
                                    Text(text = String.format("%.1f%%", params.pillWidth * 100f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }
                                Slider(
                                    value = params.pillWidth,
                                    onValueChange = { w -> onParamsChange { it.copy(pillWidth = w) } },
                                    valueRange = 0.15f..0.85f
                                )
                            }

                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Pill Height", style = MaterialTheme.typography.bodySmall)
                                    Text(text = String.format("%.1f%%", params.pillHeight * 100f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }
                                Slider(
                                    value = params.pillHeight,
                                    onValueChange = { h -> onParamsChange { it.copy(pillHeight = h) } },
                                    valueRange = 0.02f..0.15f
                                )
                            }
                        }
                    }

                    2 -> { // Geometry, Tone & Aspect Ratio
                        Text(
                            text = "Canvas Aspect Ratio",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AspectRatioPreset.entries.forEach { aspect ->
                                val isSelected = aspect == params.aspectRatio
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        if (hapticStrength != HapticStrength.OFF) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        onAspectRatioChange(aspect)
                                    },
                                    label = { Text(aspect.displayName) },
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Global Canvas Angle", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "${params.rotationDegrees.toInt()}°",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = params.rotationDegrees,
                                onValueChange = { rot -> onParamsChange { it.copy(rotationDegrees = rot) } },
                                valueRange = 0f..360f
                            )
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Color Progression Frequency", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = String.format("%.1fx", params.colorCycleFreq),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = params.colorCycleFreq,
                                onValueChange = { freq -> onParamsChange { it.copy(colorCycleFreq = freq) } },
                                valueRange = 0.5f..3.0f
                            )
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Contrast", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = String.format("%.2fx", params.contrast),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = params.contrast,
                                onValueChange = { c -> onParamsChange { it.copy(contrast = c) } },
                                valueRange = 0.7f..1.5f
                            )
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Brightness", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = String.format("%+.0f%%", params.brightness * 100f),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = params.brightness,
                                onValueChange = { b -> onParamsChange { it.copy(brightness = b) } },
                                valueRange = -0.25f..0.25f
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PatternPreviewCard(
    pattern: WallpaperPatternType,
    isSelected: Boolean,
    palette: ColorPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thumbBitmap by produceState<Bitmap?>(initialValue = null, pattern, palette.id) {
        value = ProceduralRenderer.renderToBitmap(
            width = 108,
            height = 144,
            params = WallpaperParams(
                patternType = pattern,
                palette = palette,
                seed = 4242L
            )
        )
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
        border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("pattern_card_${pattern.name.lowercase()}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.15f)
                    .background(palette.colors.firstOrNull() ?: MaterialTheme.colorScheme.surfaceContainer)
            ) {
                if (thumbBitmap != null) {
                    Image(
                        bitmap = thumbBitmap!!.asImageBitmap(),
                        contentDescription = pattern.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (isSelected) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = getPatternIcon(pattern),
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = pattern.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
