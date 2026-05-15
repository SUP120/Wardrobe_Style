package com.fitscan.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NeoDarkColorScheme = darkColorScheme(
    primary          = FitScanPrimary,
    onPrimary        = FitScanOnPrimary,
    primaryContainer = Color(0xFF1A3D28),
    onPrimaryContainer = FitScanPrimary,

    secondary          = FitScanSecondary,
    onSecondary        = FitScanOnSecondary,
    secondaryContainer = Color(0xFF2E2F00),
    onSecondaryContainer = FitScanSecondary,

    tertiary          = FitScanTertiary,
    onTertiary        = FitScanOnTertiary,
    tertiaryContainer = Color(0xFF2A2252),
    onTertiaryContainer = FitScanTertiary,

    background  = FitScanBackground,
    onBackground = FitScanOnBackground,
    surface     = FitScanSurface,
    onSurface   = FitScanOnSurface,
    surfaceVariant = FitScanSurfaceVariant,
    onSurfaceVariant = FitScanOnSurfaceVar,

    outline     = FitScanOutline,
    error       = FitScanError,
    onError     = Color.White
)

@Composable
fun FitScanTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NeoDarkColorScheme,
        typography  = FitScanTypography,
        content     = content
    )
}
