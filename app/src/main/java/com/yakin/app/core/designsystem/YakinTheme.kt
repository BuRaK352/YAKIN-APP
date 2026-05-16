package com.yakin.app.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = YakinTeal40,
    onPrimary = YakinNeutral99,
    primaryContainer = YakinTeal90,
    onPrimaryContainer = YakinTeal10,
    error = YakinRed40,
    onError = YakinNeutral99,
    errorContainer = YakinRed90,
    onErrorContainer = YakinRed10,
    background = YakinNeutral99,
    onBackground = YakinNeutral10,
    surface = YakinNeutral99,
    onSurface = YakinNeutral10,
    surfaceVariant = YakinNeutral95,
    onSurfaceVariant = YakinNeutral30,
    outline = YakinNeutral80,
)

private val DarkColorScheme = darkColorScheme(
    primary = YakinTeal80,
    onPrimary = YakinTeal20,
    primaryContainer = YakinTeal30,
    onPrimaryContainer = YakinTeal90,
    error = YakinRed80,
    onError = YakinRed20,
    errorContainer = YakinRed30,
    onErrorContainer = YakinRed90,
    background = YakinNeutral10,
    onBackground = YakinNeutral90,
    surface = YakinNeutral10,
    onSurface = YakinNeutral90,
    surfaceVariant = YakinNeutral20,
    onSurfaceVariant = YakinNeutral80,
    outline = YakinNeutral40,
)

private val HighContrastColorScheme = darkColorScheme(
    primary = YakinHcPrimary,
    onPrimary = YakinHcBackground,
    primaryContainer = YakinHcPrimary,
    onPrimaryContainer = YakinHcBackground,
    error = YakinHcError,
    onError = YakinHcBackground,
    errorContainer = YakinHcError,
    onErrorContainer = YakinHcBackground,
    background = YakinHcBackground,
    onBackground = YakinHcOnBackground,
    surface = YakinHcBackground,
    onSurface = YakinHcOnBackground,
    surfaceVariant = YakinNeutral10,
    onSurfaceVariant = YakinHcOnBackground,
    outline = YakinHcOnBackground,
)

@Composable
fun YakinTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    highContrast: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme: ColorScheme = when {
        highContrast -> HighContrastColorScheme
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(LocalYakinSpacing provides YakinSpacing()) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = YakinTypography,
            shapes = YakinShapes,
            content = content,
        )
    }
}

// Convenience accessor — avoids repeating LocalYakinSpacing.current throughout the codebase
object YakinTheme {
    val spacing: YakinSpacing
        @Composable @ReadOnlyComposable
        get() = LocalYakinSpacing.current
}
