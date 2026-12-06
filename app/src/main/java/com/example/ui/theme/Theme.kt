package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SlateInk,
    onPrimary = PureWhite,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldTintDark,
    secondary = EmeraldDeep,
    onSecondary = PureWhite,
    secondaryContainer = CobaltSoft,
    onSecondaryContainer = CobaltTintDark,
    tertiary = CobaltAccent,
    onTertiary = PureWhite,
    background = AlabasterSurface,
    onBackground = SlateInk,
    surface = PureWhite,
    onSurface = SlateInk,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = Slate200,
    outlineVariant = Slate200,
    error = CrimsonError,
    onError = PureWhite,
    errorContainer = CrimsonSoft,
    onErrorContainer = CrimsonError
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldBright,
    onPrimary = SlateInk,
    primaryContainer = EmeraldTintDark,
    onPrimaryContainer = EmeraldSoft,
    secondary = EmeraldAccent,
    onSecondary = SlateInk,
    secondaryContainer = CobaltTintDark,
    onSecondaryContainer = CobaltSoft,
    tertiary = CobaltAccent,
    onTertiary = PureWhite,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = Slate800,
    outlineVariant = Slate800,
    error = CrimsonError,
    onError = PureWhite,
    errorContainer = CrimsonSoft,
    onErrorContainer = CrimsonError
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DevStudioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
