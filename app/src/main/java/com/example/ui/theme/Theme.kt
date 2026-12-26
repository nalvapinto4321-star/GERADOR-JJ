package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val TacticalDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = TextOnAccent,
    primaryContainer = CyanMuted,
    onPrimaryContainer = ElectricCyan,
    secondary = LaserCrimson,
    onSecondary = TextPrimary,
    secondaryContainer = CrimsonMuted,
    onSecondaryContainer = LaserCrimson,
    tertiary = ChampionshipGold,
    onTertiary = TextOnAccent,
    tertiaryContainer = GoldMuted,
    onTertiaryContainer = ChampionshipGold,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = DeepNavySurface,
    onSurface = TextPrimary,
    surfaceVariant = TacticalCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = DeepNavySurface,
    surfaceContainer = TacticalCard,
    surfaceContainerHigh = TacticalCardElevated,
    surfaceContainerHighest = TacticalCardElevated,
    outline = TacticalCardBorder,
    outlineVariant = TacticalCardBorder.copy(alpha = 0.55f),
    error = LaserCrimson,
    onError = TextPrimary,
    errorContainer = CrimsonMuted,
    onErrorContainer = TextPrimary
)

val GeradorJJShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GeradorJJTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = TacticalDarkColorScheme,
        typography = GeradorJJTypography,
        shapes = GeradorJJShapes,
        content = content
    )
}
