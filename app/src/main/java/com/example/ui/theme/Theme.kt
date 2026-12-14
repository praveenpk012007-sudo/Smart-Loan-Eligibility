package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SemanticColors(
    val safe: Color,
    val safeContainer: Color,
    val onSafeContainer: Color,
    val tight: Color,
    val tightContainer: Color,
    val onTightContainer: Color,
    val risky: Color,
    val riskyContainer: Color,
    val onRiskyContainer: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val heroCtaBackground: Color,
    val heroCtaForeground: Color
)

private val LightSemanticColors = SemanticColors(
    safe = SafeGreenLight,
    safeContainer = SafeGreenContainerLight,
    onSafeContainer = OnSafeGreenContainerLight,
    tight = TightAmberLight,
    tightContainer = TightAmberContainerLight,
    onTightContainer = OnTightAmberContainerLight,
    risky = RiskyRedLight,
    riskyContainer = RiskyRedContainerLight,
    onRiskyContainer = OnRiskyRedContainerLight,
    heroStart = LightHeroStart,
    heroEnd = LightHeroEnd,
    heroCtaBackground = HeroCtaBackground,
    heroCtaForeground = HeroCtaForeground
)

private val DarkSemanticColors = SemanticColors(
    safe = SafeGreenDark,
    safeContainer = SafeGreenContainerDark,
    onSafeContainer = OnSafeGreenContainerDark,
    tight = TightAmberDark,
    tightContainer = TightAmberContainerDark,
    onTightContainer = OnTightAmberContainerDark,
    risky = RiskyRedDark,
    riskyContainer = RiskyRedContainerDark,
    onRiskyContainer = OnRiskyRedContainerDark,
    heroStart = DarkHeroStart,
    heroEnd = DarkHeroEnd,
    heroCtaBackground = HeroCtaBackground,
    heroCtaForeground = HeroCtaForeground
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = ObsidianPrimary,
    onPrimary = ObsidianOnPrimary,
    primaryContainer = ObsidianPrimaryContainer,
    onPrimaryContainer = ObsidianOnPrimaryContainer,
    secondary = BronzeSecondary,
    onSecondary = BronzeOnSecondary,
    secondaryContainer = BronzeSecondaryContainer,
    onSecondaryContainer = BronzeOnSecondaryContainer,
    tertiary = TaupeTertiary,
    onTertiary = TaupeOnTertiary,
    tertiaryContainer = TaupeTertiaryContainer,
    onTertiaryContainer = TaupeOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = RiskyRedLight,
    errorContainer = RiskyRedContainerLight,
    onErrorContainer = OnRiskyRedContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkGoldPrimary,
    onPrimary = DarkGoldOnPrimary,
    primaryContainer = DarkGoldPrimaryContainer,
    onPrimaryContainer = DarkGoldOnPrimaryContainer,
    secondary = DarkBronzeSecondary,
    onSecondary = DarkBronzeOnSecondary,
    secondaryContainer = DarkBronzeSecondaryContainer,
    onSecondaryContainer = DarkBronzeOnSecondaryContainer,
    tertiary = DarkPewterTertiary,
    onTertiary = DarkPewterOnTertiary,
    tertiaryContainer = DarkPewterTertiaryContainer,
    onTertiaryContainer = DarkPewterOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = RiskyRedDark,
    errorContainer = RiskyRedContainerDark,
    onErrorContainer = OnRiskyRedContainerDark
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SmartLoanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
