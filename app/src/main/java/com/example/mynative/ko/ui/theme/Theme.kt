package com.example.mynative.ko.ui.theme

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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// 深色配色方案
private val DarkColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = PrimaryDark,
    onPrimaryContainer = Color.White,
    secondary = Accent,
    onSecondary = Color.White,
    secondaryContainer = AccentDark,
    onSecondaryContainer = Color.White,
    tertiary = Purple80,
    onTertiary = Color.White,
    tertiaryContainer = PurpleGrey80,
    onTertiaryContainer = Color.White,
    error = Accent,
    onError = Color.White,
    errorContainer = AccentDark,
    onErrorContainer = Color.White,
    background = DarkBackground,
    onBackground = Color.White,
    surface = DarkSurface,
    onSurface = Color.White,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color.White.copy(alpha = 0.7f),
    outline = Color.White.copy(alpha = 0.2f),
    outlineVariant = Color.White.copy(alpha = 0.1f),
    scrim = Color.Black.copy(alpha = 0.5f),
    inverseSurface = Color.White,
    inverseOnSurface = DarkBackground,
    inversePrimary = PrimaryDark
)

// 浅色配色方案
private val LightColorScheme = lightColorScheme(
    primary = PrimaryDark,
    onPrimary = Color.White,
    primaryContainer = Primary,
    onPrimaryContainer = Color.White,
    secondary = AccentDark,
    onSecondary = Color.White,
    secondaryContainer = Accent,
    onSecondaryContainer = Color.White,
    tertiary = Purple40,
    onTertiary = Color.White,
    tertiaryContainer = PurpleGrey40,
    onTertiaryContainer = Color.White,
    error = AccentDark,
    onError = Color.White,
    errorContainer = Accent,
    onErrorContainer = Color.White,
    background = Color.White,
    onBackground = DarkBackground,
    surface = Color.White.copy(alpha = 0.95f),
    onSurface = DarkBackground,
    surfaceVariant = Color.White.copy(alpha = 0.8f),
    onSurfaceVariant = DarkBackground.copy(alpha = 0.7f),
    outline = DarkBackground.copy(alpha = 0.2f),
    outlineVariant = DarkBackground.copy(alpha = 0.1f),
    scrim = Color.Black.copy(alpha = 0.3f),
    inverseSurface = DarkBackground,
    inverseOnSurface = Color.White,
    inversePrimary = Primary
)

@Composable
fun GlassClockTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
