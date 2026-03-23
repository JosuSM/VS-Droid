package com.vsdroid.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ─── Dark scheme (VS Code–inspired surfaces + M3 Expressive accents) ────────
private val DarkColorScheme = darkColorScheme(
    primary          = VSDroidBlue,
    onPrimary        = SurfaceDark,
    primaryContainer = Color(0xFF003D73),
    onPrimaryContainer = VSDroidCyan,

    secondary        = VSDroidPurple,
    onSecondary      = SurfaceDark,
    secondaryContainer = Color(0xFF3B1E7A),
    onSecondaryContainer = Color(0xFFD4BFFF),

    tertiary         = VSDroidGreen,
    onTertiary       = SurfaceDark,
    tertiaryContainer = Color(0xFF00574A),
    onTertiaryContainer = Color(0xFFA8F0E4),

    background       = SurfaceDark,
    onBackground     = OnSurfaceDark,
    surface          = SurfaceDarkMid,
    onSurface        = OnSurfaceDark,
    surfaceVariant   = SurfaceDarkPanel,
    onSurfaceVariant = OnSurfaceDimDark,
    outline          = SurfaceDarkBorder,
    outlineVariant   = Color(0xFF2D2D2D),

    error            = VSDroidRed,
    onError          = SurfaceDark,
)

// ─── Light scheme ────────────────────────────────────────────────────────────
private val LightColorScheme = lightColorScheme(
    primary          = VSDroidBlue,
    onPrimary        = SurfaceLightMid,
    primaryContainer = Color(0xFFD0E8FF),
    onPrimaryContainer = Color(0xFF003D73),

    secondary        = VSDroidPurple,
    onSecondary      = SurfaceLightMid,
    secondaryContainer = Color(0xFFE8DFFF),
    onSecondaryContainer = Color(0xFF3B1E7A),

    tertiary         = Color(0xFF00796B),
    onTertiary       = SurfaceLightMid,
    tertiaryContainer = Color(0xFFA8F0E4),
    onTertiaryContainer = Color(0xFF00574A),

    background       = SurfaceLight,
    onBackground     = OnSurfaceLight,
    surface          = SurfaceLightMid,
    onSurface        = OnSurfaceLight,
    surfaceVariant   = SurfaceLightPanel,
    onSurfaceVariant = OnSurfaceDimLight,
    outline          = SurfaceLightBorder,
    outlineVariant   = Color(0xFFE0E0E0),

    error            = Color(0xFFD32F2F),
    onError          = SurfaceLightMid,
)

/**
 * VS Droid app theme.
 *
 * • Supports Material You dynamic color on Android 12+.
 * • Falls back to VS Code–inspired dark / light schemes.
 * • Uses expressive shapes and bold typography from [VSDroidShapes] /
 *   [VSDroidTypography].
 */
@Composable
fun VSDroidTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else      -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = VSDroidTypography,
        shapes      = VSDroidShapes,
        content     = content,
    )
}


