package com.openclassrooms.eventorias.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val EventoriasColorScheme = darkColorScheme(
    primary = AccentRed,
    onPrimary = TextPrimary,
    primaryContainer = AccentRed,
    onPrimaryContainer = TextPrimary,
    secondaryContainer = DarkSurfaceHighest,
    onSecondaryContainer = TextPrimary,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkBackground,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceHighest,
    onSurfaceVariant = TextSecondary,
    surfaceContainerHighest = DarkSurfaceHighest
)

/**
 * Thème de l'application. Il est toujours sombre, conformément à la maquette :
 * ni thème clair, ni couleurs dynamiques du système.
 */
@Composable
fun EventoriasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EventoriasColorScheme,
        typography = Typography,
        content = content
    )
}
