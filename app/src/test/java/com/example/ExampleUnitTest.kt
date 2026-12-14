package com.example

import androidx.compose.ui.graphics.Color
import com.example.engine.AspectRatioPreset
import com.example.engine.BackgroundMode
import com.example.engine.CanvasBackgroundConfig
import com.example.engine.CustomCanvasShape
import com.example.engine.CustomShapeType
import com.example.engine.PatternCategory
import com.example.engine.WallpaperParams
import com.example.engine.WallpaperPatternType
import com.example.math.MathUtils
import com.example.palette.ColorPalette
import com.example.palette.GradientType
import com.example.palette.PaletteEngine
import com.example.ui.StudioDesignRepository
import com.example.ui.UpdateChecker
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun mathUtils_noiseBounded() {
    val n = MathUtils.perlin2D(12.5f, 34.2f, 42f)
    assertTrue(n >= -1.0f && n <= 1.0f)
  }

  @Test
  fun mathUtils_distanceMetrics() {
    val dEuclidean = MathUtils.calculateDistance(0f, 0f, 3f, 4f, MathUtils.DistanceMetric.EUCLIDEAN)
    assertEquals(5f, dEuclidean, 0.001f)

    val dManhattan = MathUtils.calculateDistance(0f, 0f, 3f, 4f, MathUtils.DistanceMetric.MANHATTAN)
    assertEquals(7f, dManhattan, 0.001f)

    val dChebyshev = MathUtils.calculateDistance(0f, 0f, 3f, 4f, MathUtils.DistanceMetric.CHEBYSHEV)
    assertEquals(4f, dChebyshev, 0.001f)
  }

  @Test
  fun paletteEngine_interpolationAndPatternsComplete() {
    val palette = PaletteEngine.PRESET_WARM_SUNSET
    val cStart = palette.getColorAt(0f)
    val cEnd = palette.getColorAt(1f)
    assertNotNull(cStart)
    assertNotNull(cEnd)

    val hex = PaletteEngine.colorToHex(Color.Red)
    assertEquals("#FF0000", hex)

    for (pattern in WallpaperPatternType.entries) {
      val palettes = PaletteEngine.getPalettesForPattern(pattern)
      assertTrue("Pattern ${pattern.name} should have curated palettes", palettes.isNotEmpty())
    }
  }

  @Test
  fun patternCatalog_includesNewEnginesAndCategories() {
    assertTrue(WallpaperPatternType.entries.size >= 18)
    assertTrue(WallpaperPatternType.entries.contains(WallpaperPatternType.EXPRESSIVE_BLOOMS))
    assertTrue(WallpaperPatternType.entries.contains(WallpaperPatternType.SILK_MESH))
    assertTrue(WallpaperPatternType.entries.contains(WallpaperPatternType.TONAL_MOSAIC))
    assertTrue(WallpaperPatternType.entries.contains(WallpaperPatternType.POLAR_LABYRINTH))
    assertTrue(WallpaperPatternType.entries.contains(WallpaperPatternType.MODULAR_BAUHAUS))

    for (cat in PatternCategory.entries) {
      if (cat != PatternCategory.ALL) {
        assertTrue(WallpaperPatternType.entries.any { it.category == cat })
      }
    }
  }

  @Test
  fun updateChecker_semverComparisonHandlesTags() {
    assertTrue(UpdateChecker.isRemoteVersionNewer("v2.7.0", "v2.6.0"))
    assertTrue(UpdateChecker.isRemoteVersionNewer("v2.8.0", "v2.7.0"))
    assertFalse(UpdateChecker.isRemoteVersionNewer("Wallpaper-Studio-betav2.6.0", "v2.7.0"))
    assertFalse(UpdateChecker.isRemoteVersionNewer("v2.7.0", "v2.7.0"))
    assertFalse(UpdateChecker.isRemoteVersionNewer("", "v2.7.0"))
  }

  @Test
  fun customCanvasShape_granularPropertiesPreserved() {
    val shape = CustomCanvasShape(
      id = "test_shape_1",
      opacity = 0.75f,
      shadowRadius = 14f,
      blurRadius = 8f
    )
    assertEquals(0.75f, shape.opacity, 0.001f)
    assertEquals(14f, shape.shadowRadius, 0.001f)
    assertEquals(8f, shape.blurRadius, 0.001f)
  }

  @Test
  fun studioDesignRepository_roundTripPreservesFullParams() {
    val customPalette = ColorPalette(
      id = "custom_test_1",
      name = "Test Botanical",
      colors = listOf(Color(0xFF102015), Color(0xFF3E6B48), Color(0xFFD8E6CF)),
      gradientType = GradientType.RADIAL,
      isDarkBackground = true
    )
    val original = WallpaperParams(
      patternType = WallpaperPatternType.EXPRESSIVE_BLOOMS,
      subTypeIndex = 2,
      seed = 987654L,
      scale = 1.45f,
      complexity = 1.8f,
      distortion = 0.72f,
      lineWidth = 4.5f,
      colorCycleFreq = 1.6f,
      rotationDegrees = 45f,
      isWireframe = true,
      contrast = 1.25f,
      brightness = -0.1f,
      palette = customPalette,
      aspectRatio = AspectRatioPreset.TABLET,
      filmGrain = 0.35f,
      backgroundConfig = CanvasBackgroundConfig(
        mode = BackgroundMode.LINEAR_GRADIENT,
        angleDegrees = 135f
      ),
      customShapes = listOf(
        CustomCanvasShape(
          id = "s1",
          type = CustomShapeType.CLOVER_4,
          normalizedX = 0.3f,
          normalizedY = 0.7f,
          zIndex = 5
        )
      )
    )

    val json = StudioDesignRepository.serializeParamsToJson(original)
    val restored = StudioDesignRepository.deserializeParamsFromJson(json)
    assertNotNull(restored)
    restored!!
    assertEquals(original.patternType, restored.patternType)
    assertEquals(original.subTypeIndex, restored.subTypeIndex)
    assertEquals(original.seed, restored.seed)
    assertEquals(original.scale, restored.scale, 0.001f)
    assertEquals(original.complexity, restored.complexity, 0.001f)
    assertEquals(original.distortion, restored.distortion, 0.001f)
    assertEquals(original.lineWidth, restored.lineWidth, 0.001f)
    assertEquals(original.colorCycleFreq, restored.colorCycleFreq, 0.001f)
    assertEquals(original.rotationDegrees, restored.rotationDegrees, 0.001f)
    assertEquals(original.isWireframe, restored.isWireframe)
    assertEquals(original.contrast, restored.contrast, 0.001f)
    assertEquals(original.brightness, restored.brightness, 0.001f)
    assertEquals(original.aspectRatio, restored.aspectRatio)
    assertEquals(original.filmGrain, restored.filmGrain, 0.001f)
    assertEquals(original.backgroundConfig.mode, restored.backgroundConfig.mode)
    assertEquals(original.backgroundConfig.angleDegrees, restored.backgroundConfig.angleDegrees, 0.01f)
    assertEquals(customPalette.name, restored.palette.name)
    assertEquals(customPalette.colors.size, restored.palette.colors.size)
    assertEquals(1, restored.customShapes.size)
    assertEquals(5, restored.customShapes[0].zIndex)
  }
}
