package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = IrisPrimary,
    onPrimary = IrisOnPrimary,
    primaryContainer = IrisPrimaryContainer,
    onPrimaryContainer = IrisOnPrimaryContainer,
    secondary = PlumSecondary,
    onSecondary = PlumOnSecondary,
    secondaryContainer = PlumSecondaryContainer,
    onSecondaryContainer = PlumOnSecondaryContainer,
    tertiary = TealTertiary,
    onTertiary = TealOnTertiary,
    tertiaryContainer = TealTertiaryContainer,
    onTertiaryContainer = TealOnTertiaryContainer,
    background = ObsidianNavy,
    onBackground = SoftLavenderInk,
    surface = DeepSlateNavy,
    onSurface = SoftLavenderInk,
    surfaceVariant = ElevatedNavyCard,
    onSurfaceVariant = MutedSlateText,
    outline = SubtleNavyBorder,
    outlineVariant = Color(0xFF1D2842),
    surfaceContainerLowest = Color(0xFF070B16),
    surfaceContainerLow = Color(0xFF0E1628),
    surfaceContainer = DeepSlateNavy,
    surfaceContainerHigh = ElevatedNavyCard,
    surfaceContainerHighest = Color(0xFF202D4C),
    error = RoseErrorDark,
    onError = Color(0xFF2B0007),
    errorContainer = Color(0xFF4A101B),
    onErrorContainer = Color(0xFFFFDADF)
)

private val LightColorScheme = lightColorScheme(
    primary = RoyalVioletPrimary,
    onPrimary = CrispWhite,
    primaryContainer = RoyalVioletContainer,
    onPrimaryContainer = RoyalVioletOnContainer,
    secondary = DeepPlumSecondary,
    onSecondary = CrispWhite,
    secondaryContainer = DeepPlumContainer,
    onSecondaryContainer = DeepPlumOnContainer,
    tertiary = AcademyTealTertiary,
    onTertiary = CrispWhite,
    tertiaryContainer = AcademyTealContainer,
    onTertiaryContainer = AcademyTealOnContainer,
    background = AlabasterCanvas,
    onBackground = MidnightInk,
    surface = CrispWhite,
    onSurface = MidnightInk,
    surfaceVariant = SoftIndigoSurface,
    onSurfaceVariant = CharcoalMuted,
    outline = LightBorder,
    outlineVariant = Color(0xFFE6EAF5),
    surfaceContainerLowest = CrispWhite,
    surfaceContainerLow = Color(0xFFFAFBFD),
    surfaceContainer = Color(0xFFF1F3FA),
    surfaceContainerHigh = SoftIndigoSurface,
    surfaceContainerHighest = Color(0xFFE2E6F3),
    error = RoseErrorLight,
    onError = CrispWhite,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

val PersonaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun PersonaAITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PersonaShapes,
        content = content
    )
}
