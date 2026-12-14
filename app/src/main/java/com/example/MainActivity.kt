package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppLaunchScreen
import com.example.ui.LocalMotionPhysics
import com.example.ui.MotionScale
import com.example.ui.MotionStyle
import com.example.ui.RootNavigation
import com.example.ui.WallpaperViewModel
import com.example.ui.getMotionPhysics
import com.example.ui.pixelPlayerCircularReveal
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: WallpaperViewModel = viewModel()
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      var isLaunching by rememberSaveable { mutableStateOf(true) }

      val motionPhysics = remember(uiState.settings.motionScale) {
        val style = when (uiState.settings.motionScale) {
          MotionScale.SNAPPY -> MotionStyle.SNAPPY
          MotionScale.EXPRESSIVE -> MotionStyle.EXPRESSIVE
          MotionScale.GENTLE -> MotionStyle.GENTLE
        }
        getMotionPhysics(style)
      }

      val revealProgress by animateFloatAsState(
        targetValue = if (!isLaunching) 1f else 0f,
        animationSpec = motionPhysics.floatSpring,
        label = "PixelPlayerCircularReveal"
      )

      CompositionLocalProvider(LocalMotionPhysics provides motionPhysics) {
        MyApplicationTheme(
          dynamicMonetEnabled = uiState.settings.dynamicMonetEnabled,
          themeMode = uiState.settings.themeMode,
          staticPreset = uiState.settings.staticThemePreset,
          motionScale = uiState.settings.motionScale
        ) {
        Box(modifier = Modifier.fillMaxSize()) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .pixelPlayerCircularReveal(revealProgress)
          ) {
            RootNavigation(viewModel = viewModel)
          }

          AnimatedVisibility(
            visible = isLaunching,
            enter = fadeIn(),
            exit = fadeOut(animationSpec = tween(400))
          ) {
            AppLaunchScreen(
              onLaunchComplete = { isLaunching = false }
            )
          }
        }
        }
      }
    }
  }
}
