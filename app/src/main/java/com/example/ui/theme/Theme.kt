package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EmeraldGoldColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = EmeraldDeep,
    primaryContainer = EmeraldSurfaceElevated,
    onPrimaryContainer = GoldBright,
    secondary = GoldBright,
    onSecondary = EmeraldDeep,
    secondaryContainer = EmeraldSurface,
    onSecondaryContainer = IvoryPearl,
    tertiary = EmeraldSuccess,
    onTertiary = EmeraldDeep,
    background = EmeraldBackground,
    onBackground = IvoryPearl,
    surface = EmeraldSurface,
    onSurface = IvoryPearl,
    surfaceVariant = EmeraldSurfaceElevated,
    onSurfaceVariant = SageMuted,
    outline = EmeraldBorder,
    outlineVariant = GoldMuted,
    error = RoseDanger,
    onError = EmeraldDeep
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DuroodTasbeehTheme(
    content: @Composable () -> Unit
) {
    // Always use our curated dark emerald & antique gold Islamic palette
    MaterialTheme(
        colorScheme = EmeraldGoldColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
