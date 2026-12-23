package com.nexplay.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NexPlayShapes =
    Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(32.dp),
    )

private val DarkColorScheme = darkColorScheme(
    primary = NexPlayDarkPrimary,
    onPrimary = Color.White,
    primaryContainer = NexPlayDarkPrimaryContainer,
    onPrimaryContainer = NexPlayDarkOnPrimaryContainer,
    background = NexPlayDarkBackground,
    onBackground = NexPlayDarkForeground,
    surface = NexPlayDarkSurface,
    onSurface = NexPlayDarkSurfaceForeground,
    surfaceVariant = NexPlayDarkMuted,
    onSurfaceVariant = NexPlayDarkMutedForeground,
    secondary = NexPlayDarkPrimary,
    onSecondary = Color.White,
    secondaryContainer = NexPlayDarkSecondaryContainer,
    onSecondaryContainer = NexPlayDarkOnSecondaryContainer,
    tertiary = NexPlayDarkTertiary,
    onTertiary = Color(0xFF0B2420),
    tertiaryContainer = NexPlayDarkTertiaryContainer,
    onTertiaryContainer = NexPlayDarkOnTertiaryContainer,
    surfaceContainer = NexPlayDarkSurfaceContainer,
    surfaceContainerHigh = NexPlayDarkSurfaceContainerHigh,
    surfaceContainerHighest = NexPlayDarkSurfaceContainerHighest,
    outline = NexPlayDarkOutline,
    outlineVariant = NexPlayDarkOutline,
)

private val LightColorScheme = lightColorScheme(
    primary = NexPlayLightPrimary,
    onPrimary = Color.White,
    primaryContainer = NexPlayLightPrimaryContainer,
    onPrimaryContainer = NexPlayLightOnPrimaryContainer,
    background = NexPlayLightBackground,
    onBackground = NexPlayLightForeground,
    surface = NexPlayLightSurface,
    onSurface = NexPlayLightSurfaceForeground,
    surfaceVariant = NexPlayLightMuted,
    onSurfaceVariant = NexPlayLightMutedForeground,
    secondary = NexPlayLightPrimary,
    onSecondary = Color.White,
    secondaryContainer = NexPlayLightSecondaryContainer,
    onSecondaryContainer = NexPlayLightOnSecondaryContainer,
    tertiary = NexPlayLightTertiary,
    onTertiary = Color.White,
    tertiaryContainer = NexPlayLightTertiaryContainer,
    onTertiaryContainer = NexPlayLightOnTertiaryContainer,
    surfaceContainer = NexPlayLightSurfaceContainer,
    surfaceContainerHigh = NexPlayLightSurfaceContainerHigh,
    surfaceContainerHighest = NexPlayLightSurfaceContainerHighest,
    outline = NexPlayLightOutline,
    outlineVariant = NexPlayLightOutline,
)

@Composable
fun NexPlayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme =
            if (darkTheme) {
                DarkColorScheme
            } else {
                LightColorScheme
            },
        typography = Typography,
        shapes = NexPlayShapes,
        content = content,
    )
}