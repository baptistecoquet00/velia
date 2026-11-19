package com.velia.velia.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// L'identité Velia est fixe : pas de couleurs dynamiques ni de thème sombre pour l'instant.
private val VeliaColorScheme = lightColorScheme(
    primary = PurpleVelia,
    onPrimary = White,
    primaryContainer = PurpleSoftVelia,
    onPrimaryContainer = PurpleVelia,
    secondary = PurpleLightVelia,
    onSecondary = White,
    tertiary = GreenVelia,
    background = White,
    onBackground = InkVelia,
    surface = White,
    onSurface = InkVelia,
    surfaceVariant = SurfaceVelia,
    onSurfaceVariant = MutedVelia,
    outline = BorderVelia,
    outlineVariant = DividerVelia,
    error = OrangeVelia,
)

@Composable
fun VeliaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VeliaColorScheme,
        typography = VeliaTypography,
        content = content,
    )
}
