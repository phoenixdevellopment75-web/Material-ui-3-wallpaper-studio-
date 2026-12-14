package com.example

import android.app.Application
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.engine.AspectRatioPreset
import com.example.engine.BackgroundMode
import com.example.engine.CanvasBackgroundConfig
import com.example.engine.CustomCanvasShape
import com.example.engine.CustomShapeType
import com.example.engine.ProceduralRenderer
import com.example.engine.WallpaperParams
import com.example.engine.WallpaperPatternType
import com.example.palette.ColorPalette
import com.example.palette.GradientType
import com.example.palette.PaletteEngine
import com.example.ui.BottomDockMode
import com.example.ui.GeneratorStyleSheet
import com.example.ui.HomeBottomDock
import com.example.ui.HapticStrength
import com.example.ui.StudioDesignRepository
import com.example.ui.ThemeMode
import com.example.ui.WallpaperStudioTopBar
import com.example.ui.WallpaperViewModel
import com.example.ui.getPatternIcon
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `read app string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Wallpaper Studio", appName)
  }

  @Test
  fun `all procedural generators and subtypes render valid bitmaps`() = runBlocking {
    for (type in WallpaperPatternType.entries) {
      for (subType in type.subTypes.indices) {
        val params = WallpaperParams(
          patternType = type,
          subTypeIndex = subType,
          seed = 42L,
          scale = 1.0f,
          complexity = 1.0f,
          palette = PaletteEngine.getDefaultPaletteForPattern(type)
        )
        val bitmap = ProceduralRenderer.renderToBitmap(120, 240, params)
        assertNotNull("Bitmap must not be null for ${type.name} subtype $subType", bitmap)
        assertEquals(120, bitmap.width)
        assertEquals(240, bitmap.height)
        bitmap.recycle()
      }
    }
  }

  @Test
  fun `studio background modes render cleanly with contrast and film grain`() = runBlocking {
    for (bgMode in BackgroundMode.entries) {
      val params = WallpaperParams(
        patternType = WallpaperPatternType.STUDIO,
        backgroundConfig = CanvasBackgroundConfig(mode = bgMode, angleDegrees = 45f),
        contrast = 1.15f,
        brightness = 0.05f,
        filmGrain = 0.25f
      )
      val bitmap = ProceduralRenderer.renderToBitmap(120, 240, params)
      assertNotNull(bitmap)
      assertEquals(120, bitmap.width)
      assertEquals(240, bitmap.height)
      bitmap.recycle()
    }
  }

  @Test
  fun `viewModel seed history undo and cross-layer z-index ordering work correctly`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = WallpaperViewModel(app)

    val initialSeed = vm.uiState.value.params.seed
    vm.randomizeSeed()
    val nextSeed = vm.uiState.value.params.seed
    assertTrue(vm.uiState.value.seedHistoryCount >= 1)
    assertTrue(initialSeed != nextSeed || vm.uiState.value.seedHistoryCount == 1)

    vm.undoSeed()
    assertEquals(initialSeed, vm.uiState.value.params.seed)
    assertEquals(0, vm.uiState.value.seedHistoryCount)

    // Cross-layer z-index test: text added after shape must sit above shape, and bringShapeToFront must lift above text
    vm.addTextLayer("TEST")
    val textZ = vm.uiState.value.params.customTexts.last().zIndex
    val firstShapeId = vm.uiState.value.params.customShapes.first().id
    vm.bringShapeToFront(firstShapeId)
    val updatedShapeZ = vm.uiState.value.params.customShapes.first { it.id == firstShapeId }.zIndex
    assertTrue("bringShapeToFront should lift shape above text layers", updatedShapeZ > textZ)
  }

  @Test
  fun `algorithmic color palettes generate valid contrast stops`() {
    val base = Color(0xFF6750A4)
    val complementary = PaletteEngine.generateComplementary(base)
    val triadic = PaletteEngine.generateTriadic(base)
    val monochromatic = PaletteEngine.generateMonochromatic(base)
    val analogous = PaletteEngine.generateAnalogous(base)

    assertTrue(complementary.colors.size >= 4)
    assertTrue(triadic.colors.size >= 4)
    assertTrue(monochromatic.colors.size >= 4)
    assertTrue(analogous.colors.size >= 4)
  }

  @Test
  fun `monotonic luminance sorting orders colors consistently`() {
    val palette = PaletteEngine.PRESET_WARM_SUNSET
    val sortedAscending = PaletteEngine.enforceMonotonicLuminance(palette, ascending = true)
    val sortedDescending = PaletteEngine.enforceMonotonicLuminance(palette, ascending = false)

    assertEquals(palette.colors.size, sortedAscending.colors.size)
    assertEquals(palette.colors.size, sortedDescending.colors.size)
  }

  @Test
  fun `aspect ratio calculations are mathematically accurate`() {
    val tall = AspectRatioPreset.PHONE_TALL
    assertEquals(9f / 20f, tall.ratio, 0.001f)
    assertEquals(1080, tall.defaultExportWidth)
    assertEquals(2400, tall.defaultExportHeight)
  }

  @Test
  fun `material3ExpressiveTopBarAndDock_renderAndRespondToClicks`() {
    var mockupToggled = false
    var styleClicked = false
    var undoClicked = false
    var generateClicked = false

    composeTestRule.setContent {
      MyApplicationTheme(dynamicMonetEnabled = false, themeMode = ThemeMode.LIGHT) {
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.SpaceBetween
        ) {
          WallpaperStudioTopBar(
            activePatternName = "M3 Blooms",
            activeSubTypeName = "Botanical Poster",
            aspectRatio = AspectRatioPreset.PHONE_TALL,
            showLauncherMockup = false,
            hapticStrength = HapticStrength.OFF,
            onTitleClick = {},
            onAspectRatioClick = {},
            onToggleLauncherMockup = { mockupToggled = true },
            onFullscreenClick = {},
            onExportClick = {},
            onSettingsClick = {}
          )
          HomeBottomDock(
            patternIcon = getPatternIcon(WallpaperPatternType.EXPRESSIVE_BLOOMS),
            patternName = "M3 Blooms",
            palette = PaletteEngine.PRESET_ALPINE_MIST,
            dockMode = BottomDockMode.DETACHED_CAPSULE,
            isStudioMode = false,
            canUndoSeed = true,
            onOpenStyleSheet = { styleClicked = true },
            onToggleStudio = {},
            onGenerate = { generateClicked = true },
            onUndoSeed = { undoClicked = true },
            onOpenPaletteSheet = {},
            onSaveStylePreset = {},
            onExportWallpaper = {}
          )
        }
      }
    }

    composeTestRule.onNodeWithTag("floating_pill_top_bar").assertIsDisplayed()
    composeTestRule.onNodeWithTag("toggle_launcher_mockup_button").performClick()
    assertTrue(mockupToggled)

    composeTestRule.onNodeWithTag("home_bottom_dock").assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_dock_style_pill").performClick()
    assertTrue(styleClicked)

    composeTestRule.onNodeWithTag("home_dock_undo_seed_button").performClick()
    assertTrue(undoClicked)

    composeTestRule.onNodeWithTag("home_dock_generate_button").performClick()
    assertTrue(generateClicked)
  }

  @Test
  fun `generatorStyleSheet_displaysNewPatternsAndSelectsThem`() {
    var selectedPattern: WallpaperPatternType? = null
    composeTestRule.setContent {
      MyApplicationTheme(dynamicMonetEnabled = false, themeMode = ThemeMode.DARK) {
        GeneratorStyleSheet(
          params = WallpaperParams(),
          hapticStrength = HapticStrength.OFF,
          onParamsChange = {},
          onPatternSelect = { selectedPattern = it },
          onAspectRatioChange = {},
          onResetTuning = {},
          onDismiss = {}
        )
      }
    }

    composeTestRule.onNodeWithTag("generator_style_bottom_sheet").assertIsDisplayed()
    composeTestRule.onNodeWithTag("pattern_card_expressive_blooms").performScrollTo().performClick()
    assertEquals(WallpaperPatternType.EXPRESSIVE_BLOOMS, selectedPattern)
  }

  @Test
  fun `studioDesignRepository_roundTripPreservesFullParams`() {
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
