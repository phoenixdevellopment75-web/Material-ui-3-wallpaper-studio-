package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.MotionScale
import com.example.ui.StaticThemePreset
import com.example.ui.ThemeMode

private val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

// --- Default Monet / Fallback Palettes (Warm Botanical Expressive) ---
private val DefaultDarkColorScheme = darkColorScheme(
    primary = Color(0xFFB7D1A8),
    onPrimary = Color(0xFF23381B),
    primaryContainer = Color(0xFF38502F),
    onPrimaryContainer = Color(0xFFD3EEC3),
    secondary = Color(0xFFC1CBB6),
    onSecondary = Color(0xFF2B3425),
    secondaryContainer = Color(0xFF414B3A),
    onSecondaryContainer = Color(0xFFDDE7D1),
    tertiary = Color(0xFFA0CFD0),
    onTertiary = Color(0xFF003738),
    tertiaryContainer = Color(0xFF1E4E4F),
    onTertiaryContainer = Color(0xFFBCEBEC),
    background = Color(0xFF121410),
    surface = Color(0xFF121410),
    surfaceContainerLowest = Color(0xFF0D0F0B),
    surfaceContainerLow = Color(0xFF1A1D18),
    surfaceContainer = Color(0xFF1E211C),
    surfaceContainerHigh = Color(0xFF282B26),
    surfaceContainerHighest = Color(0xFF333630),
    onBackground = Color(0xFFE3E4DC),
    onSurface = Color(0xFFE3E4DC),
    onSurfaceVariant = Color(0xFFC4C8BC),
    outline = Color(0xFF8E9287),
    outlineVariant = Color(0xFF44483F)
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val DefaultLightColorScheme = expressiveLightColorScheme()

// --- Curated Minimalist Static Themes ---
// 1. Warm Sand
private val WarmSandLight = lightColorScheme(
    primary = Color(0xFF8C4F28),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBCF),
    onPrimaryContainer = Color(0xFF370E00),
    secondary = Color(0xFF765748),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDBCC),
    onSecondaryContainer = Color(0xFF2B160B),
    tertiary = Color(0xFF636032),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEAE5AB),
    onTertiaryContainer = Color(0xFF1E1C00),
    surface = Color(0xFFFFF8F6),
    background = Color(0xFFFFF8F6),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFBF1EC),
    surfaceContainer = Color(0xFFF6E9E3),
    surfaceContainerHigh = Color(0xFFF0E3DC),
    surfaceContainerHighest = Color(0xFFEADCD5),
    onBackground = Color(0xFF221A15),
    onSurface = Color(0xFF221A15),
    onSurfaceVariant = Color(0xFF53443C),
    outline = Color(0xFF85746B),
    outlineVariant = Color(0xFFD8C2B8)
)

private val WarmSandDark = darkColorScheme(
    primary = Color(0xFFFFB590),
    onPrimary = Color(0xFF542100),
    primaryContainer = Color(0xFF713713),
    onPrimaryContainer = Color(0xFFFFDBCF),
    secondary = Color(0xFFE6BEAB),
    onSecondary = Color(0xFF432A1D),
    secondaryContainer = Color(0xFF5C4032),
    onSecondaryContainer = Color(0xFFFFDBCC),
    tertiary = Color(0xFFCDC991),
    onTertiary = Color(0xFF343208),
    tertiaryContainer = Color(0xFF4B481D),
    onTertiaryContainer = Color(0xFFEAE5AB),
    surface = Color(0xFF19120E),
    background = Color(0xFF19120E),
    surfaceContainerLowest = Color(0xFF140D0A),
    surfaceContainerLow = Color(0xFF221A15),
    surfaceContainer = Color(0xFF261E19),
    surfaceContainerHigh = Color(0xFF2E241F),
    surfaceContainerHighest = Color(0xFF3A2F29),
    onBackground = Color(0xFFEFE0D9),
    onSurface = Color(0xFFEFE0D9),
    onSurfaceVariant = Color(0xFFD8C2B8),
    outline = Color(0xFFA08D83),
    outlineVariant = Color(0xFF53443C)
)

// 2. Nordic Slate
private val NordicSlateLight = lightColorScheme(
    primary = Color(0xFF385E8A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD4E3FF),
    onPrimaryContainer = Color(0xFF001C3A),
    secondary = Color(0xFF545F70),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8E3F8),
    onSecondaryContainer = Color(0xFF111C2B),
    tertiary = Color(0xFF6D5677),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF6D9FF),
    onTertiaryContainer = Color(0xFF271430),
    surface = Color(0xFFF8F9FF),
    background = Color(0xFFF8F9FF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F3FA),
    surfaceContainer = Color(0xFFEAEFF7),
    surfaceContainerHigh = Color(0xFFE2E8F0),
    surfaceContainerHighest = Color(0xFFDCE2EC),
    onBackground = Color(0xFF191C20),
    onSurface = Color(0xFF191C20),
    onSurfaceVariant = Color(0xFF43474E),
    outline = Color(0xFF74777F),
    outlineVariant = Color(0xFFC3C6CF)
)

private val NordicSlateDark = darkColorScheme(
    primary = Color(0xFFA5C8FE),
    onPrimary = Color(0xFF00315D),
    primaryContainer = Color(0xFF1E4772),
    onPrimaryContainer = Color(0xFFD4E3FF),
    secondary = Color(0xFFBCC7DB),
    onSecondary = Color(0xFF263141),
    secondaryContainer = Color(0xFF3C4758),
    onSecondaryContainer = Color(0xFFD8E3F8),
    tertiary = Color(0xFFD9BDE3),
    onTertiary = Color(0xFF3D2946),
    tertiaryContainer = Color(0xFF543F5E),
    onTertiaryContainer = Color(0xFFF6D9FF),
    surface = Color(0xFF111418),
    background = Color(0xFF111418),
    surfaceContainerLowest = Color(0xFF0C0E12),
    surfaceContainerLow = Color(0xFF191C20),
    surfaceContainer = Color(0xFF1D2025),
    surfaceContainerHigh = Color(0xFF23262B),
    surfaceContainerHighest = Color(0xFF2E3137),
    onBackground = Color(0xFFE2E2E8),
    onSurface = Color(0xFFE2E2E8),
    onSurfaceVariant = Color(0xFFC3C6CF),
    outline = Color(0xFF8D9199),
    outlineVariant = Color(0xFF43474E)
)

// 3. OLED Obsidian
private val OledObsidianDark = darkColorScheme(
    primary = Color(0xFFB5CCBA),
    onPrimary = Color(0xFF1E3526),
    primaryContainer = Color(0xFF26382C),
    onPrimaryContainer = Color(0xFFD8F0DC),
    secondary = Color(0xFFAEC5D6),
    onSecondary = Color(0xFF19303E),
    secondaryContainer = Color(0xFF22303A),
    onSecondaryContainer = Color(0xFFD2E5F4),
    tertiary = Color(0xFFE0C0B1),
    onTertiary = Color(0xFF402B22),
    tertiaryContainer = Color(0xFF332620),
    onTertiaryContainer = Color(0xFFFADDD0),
    surface = Color(0xFF000000),
    background = Color(0xFF000000),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF0A0A0B),
    surfaceContainer = Color(0xFF101112),
    surfaceContainerHigh = Color(0xFF17181A),
    surfaceContainerHighest = Color(0xFF202225),
    onBackground = Color(0xFFF0F1EE),
    onSurface = Color(0xFFF0F1EE),
    onSurfaceVariant = Color(0xFFBFC4BE),
    outline = Color(0xFF8A8F89),
    outlineVariant = Color(0xFF3B3F3B)
)

private val OledObsidianLight = lightColorScheme(
    primary = Color(0xFF3E5A47),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCBE7D1),
    onPrimaryContainer = Color(0xFF0B2114),
    secondary = Color(0xFF4B606E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFE4F5),
    onSecondaryContainer = Color(0xFF071E29),
    tertiary = Color(0xFF745749),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDBC9),
    onTertiaryContainer = Color(0xFF2B160B),
    surface = Color(0xFFFBFCFA),
    background = Color(0xFFFBFCFA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4F6F3),
    surfaceContainer = Color(0xFFEEF1ED),
    surfaceContainerHigh = Color(0xFFE8EBE7),
    surfaceContainerHighest = Color(0xFFE2E5E1),
    onBackground = Color(0xFF191C19),
    onSurface = Color(0xFF191C19),
    onSurfaceVariant = Color(0xFF424842),
    outline = Color(0xFF727871),
    outlineVariant = Color(0xFFC2C8BF)
)

// 4. Sage Botanical (Material You Expressive Signature)
private val SageBotanicalLight = lightColorScheme(
    primary = Color(0xFF3B6939),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFBCF0B4),
    onPrimaryContainer = Color(0xFF002204),
    secondary = Color(0xFF52634F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD5E8CE),
    onSecondaryContainer = Color(0xFF111F0F),
    tertiary = Color(0xFF38656A),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFBCEBF0),
    onTertiaryContainer = Color(0xFF002023),
    surface = Color(0xFFF7FBF1),
    background = Color(0xFFF7FBF1),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F5EC),
    surfaceContainer = Color(0xFFEBEFE6),
    surfaceContainerHigh = Color(0xFFE6EAE0),
    surfaceContainerHighest = Color(0xFFE0E4DB),
    onBackground = Color(0xFF181D17),
    onSurface = Color(0xFF181D17),
    onSurfaceVariant = Color(0xFF424940),
    outline = Color(0xFF72796F),
    outlineVariant = Color(0xFFC2C9BD)
)

private val SageBotanicalDark = darkColorScheme(
    primary = Color(0xFFA1D39A),
    onPrimary = Color(0xFF0A390F),
    primaryContainer = Color(0xFF235024),
    onPrimaryContainer = Color(0xFFBCF0B4),
    secondary = Color(0xFFBACCB3),
    onSecondary = Color(0xFF253423),
    secondaryContainer = Color(0xFF3B4B38),
    onSecondaryContainer = Color(0xFFD5E8CE),
    tertiary = Color(0xFFA0CFD4),
    onTertiary = Color(0xFF00363B),
    tertiaryContainer = Color(0xFF1F4D52),
    onTertiaryContainer = Color(0xFFBCEBF0),
    surface = Color(0xFF10140F),
    background = Color(0xFF10140F),
    surfaceContainerLowest = Color(0xFF0B0F0A),
    surfaceContainerLow = Color(0xFF181D17),
    surfaceContainer = Color(0xFF1C211B),
    surfaceContainerHigh = Color(0xFF272B25),
    surfaceContainerHighest = Color(0xFF313630),
    onBackground = Color(0xFFE0E4DB),
    onSurface = Color(0xFFE0E4DB),
    onSurfaceVariant = Color(0xFFC2C9BD),
    outline = Color(0xFF8C9388),
    outlineVariant = Color(0xFF424940)
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MyApplicationTheme(
    dynamicMonetEnabled: Boolean = true,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    staticPreset: StaticThemePreset = StaticThemePreset.SAGE_BOTANICAL,
    motionScale: MotionScale = MotionScale.EXPRESSIVE,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val context = LocalContext.current

    val colorScheme: ColorScheme = if (dynamicMonetEnabled) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            if (isDark) DefaultDarkColorScheme else DefaultLightColorScheme
        }
    } else {
        when (staticPreset) {
            StaticThemePreset.WARM_SAND -> if (isDark) WarmSandDark else WarmSandLight
            StaticThemePreset.NORDIC_SLATE -> if (isDark) NordicSlateDark else NordicSlateLight
            StaticThemePreset.OLED_OBSIDIAN -> if (isDark) OledObsidianDark else OledObsidianLight
            StaticThemePreset.SAGE_BOTANICAL -> if (isDark) SageBotanicalDark else SageBotanicalLight
        }
    }

    val motionScheme = when (motionScale) {
        MotionScale.GENTLE -> MotionScheme.standard()
        MotionScale.SNAPPY, MotionScale.EXPRESSIVE -> MotionScheme.expressive()
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = motionScheme,
        shapes = ExpressiveShapes,
        typography = Typography,
        content = content
    )
}
