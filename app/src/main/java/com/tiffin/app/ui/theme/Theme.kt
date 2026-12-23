package com.tiffin.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = TiffinPrimary,
    onPrimary = TiffinSurface,
    secondary = TiffinPaleGreen,
    onSecondary = TiffinOnSurface,
    background = TiffinBackground,
    onBackground = TiffinOnSurface,
    surface = TiffinSurface,
    onSurface = TiffinOnSurface,
    surfaceVariant = TiffinPaleGreen,
    onSurfaceVariant = TiffinMuted
)

private val DarkColorScheme = darkColorScheme(
    primary = TiffinPaleGreen,
    onPrimary = TiffinSurface,
    background = TiffinPrimaryDark,
    onBackground = TiffinSurface,
    surface = Color(0xFF1E3027),
    onSurface = TiffinSurface
)

@Composable
fun TiffinTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
