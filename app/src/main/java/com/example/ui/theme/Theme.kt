package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DeepfindDarkColorScheme = darkColorScheme(
    primary = PrecisionBlue,
    onPrimary = Color(0xFF041A36),
    primaryContainer = PrecisionBlueDark,
    onPrimaryContainer = TextPrimaryDark,
    secondary = IceCyan,
    onSecondary = Color(0xFF031F30),
    secondaryContainer = IceCyanContainer,
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = SignalAmber,
    onTertiary = Color(0xFF2B1D02),
    tertiaryContainer = SignalAmberContainer,
    onTertiaryContainer = Color(0xFFFDE68A),
    background = ObsidianVoid,
    onBackground = TextPrimaryDark,
    surface = DeepNavySurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = MidnightContainer,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = DeepNavySurface,
    surfaceContainer = MidnightContainer,
    surfaceContainerHigh = SlateCard,
    surfaceContainerHighest = ElevatedNavy,
    outline = NavyOutline,
    outlineVariant = NavyOutlineSubtle,
    error = CrimsonAccent,
    onError = Color(0xFF2B060B),
    errorContainer = CrimsonContainer,
    onErrorContainer = Color(0xFFFECACA),
)

private val DeepfindLightColorScheme = lightColorScheme(
    primary = DeepCobalt,
    onPrimary = Color.White,
    primaryContainer = DeepCobaltContainer,
    onPrimaryContainer = Color(0xFF004B9A),
    secondary = OceanCyan,
    onSecondary = Color.White,
    secondaryContainer = OceanCyanContainer,
    onSecondaryContainer = Color(0xFF073652),
    tertiary = AmberLight,
    onTertiary = Color.White,
    tertiaryContainer = AmberLightContainer,
    onTertiaryContainer = Color(0xFF4A2503),
    background = FrostCanvas,
    onBackground = TextPrimaryLight,
    surface = PureCard,
    onSurface = TextPrimaryLight,
    surfaceVariant = SoftTint,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = PureCard,
    surfaceContainerLow = FrostCanvas,
    surfaceContainer = PureCard,
    surfaceContainerHigh = SoftTintHigh,
    surfaceContainerHighest = Color(0xFFDDE5F2),
    outline = LightOutline,
    outlineVariant = LightOutline,
    error = Color(0xFFFF3B30),
    onError = Color.White,
    errorContainer = Color(0xFFFFE5E4),
    onErrorContainer = Color(0xFF7F1D1D),
)

val DeepfindShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

enum class ThemeMode { DARK, LIGHT, SYSTEM }

@Composable
fun DeepfindTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDark) DeepfindDarkColorScheme else DeepfindLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !useDark
                    isAppearanceLightNavigationBars = !useDark
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = DeepfindShapes,
        content = content
    )
}
