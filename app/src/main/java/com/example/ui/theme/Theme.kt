package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CoiffeuseLightColorScheme = lightColorScheme(
    primary = PlumAccent,
    onPrimary = CardSurface,
    primaryContainer = PlumContainer,
    onPrimaryContainer = OnPlumContainer,
    secondary = NantesDot,
    onSecondary = CardSurface,
    secondaryContainer = NantesBg,
    onSecondaryContainer = NantesText,
    tertiary = IndreDot,
    onTertiary = CardSurface,
    tertiaryContainer = HoneyBg,
    onTertiaryContainer = HoneyText,
    background = CreamBackground,
    onBackground = InkText,
    surface = CardSurface,
    onSurface = InkText,
    surfaceVariant = SoftFieldBg,
    onSurfaceVariant = MutedText,
    surfaceContainerLowest = CardSurface,
    surfaceContainerLow = PlumSoftSurface,
    surfaceContainer = SoftFieldBg,
    surfaceContainerHigh = PlumContainer,
    surfaceContainerHighest = SubtleBorder,
    outline = SubtleBorder,
    outlineVariant = Color(0xFFEDE6EF),
)

private val CoiffeuseDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkBg,
    primaryContainer = PlumAccent,
    onPrimaryContainer = PlumContainer,
    background = DarkBg,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = Color(0xFF47374D),
    outlineVariant = Color(0xFF36283B),
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun AtelierLoireTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) CoiffeuseDarkColorScheme else CoiffeuseLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AtelierTypography,
        shapes = AppShapes,
        content = content,
    )
}
