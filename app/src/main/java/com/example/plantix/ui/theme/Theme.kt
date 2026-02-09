package com.example.plantix.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = AppleGreenDark,
    onPrimary = Slate900,
    secondary = AppleGreenMuted,
    onSecondary = Slate900,
    tertiary = Slate300,
    onTertiary = Slate900,
    background = Color(0xFF0B0F0D),
    onBackground = Color(0xFFE7EFE9),
    surface = Color(0xFF0F1512),
    onSurface = Color(0xFFE7EFE9),
    surfaceVariant = Color(0xFF141B18),
    onSurfaceVariant = Color(0xFFD3DED6),
    outline = Slate700,
    error = ErrorDark,
    onError = Slate900
)

private val LightColorScheme = lightColorScheme(
    primary = AppleGreen,
    onPrimary = Color.White,
    secondary = AppleGreenMuted,
    onSecondary = Slate900,
    tertiary = Slate300,
    onTertiary = Slate900,
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF0E1412),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0E1412),
    surfaceVariant = Color(0xFFF6F7F2),
    onSurfaceVariant = Color(0xFF394347),
    outline = Slate300,
    error = ErrorLight,
    onError = Color.White

    /* Other default colors to override
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun PlantiXTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
