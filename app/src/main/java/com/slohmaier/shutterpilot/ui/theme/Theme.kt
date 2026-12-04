package com.slohmaier.shutterpilot.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = NavyMid,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E0F5),
    onPrimaryContainer = NavyDeep,
    secondary = Color(0xFF4A5A73),
    onSecondary = Color.White,
    background = Color(0xFFFBFBFE),
    onBackground = Color(0xFF1A1C20),
    surface = Color(0xFFFBFBFE),
    onSurface = Color(0xFF1A1C20),
    surfaceVariant = Color(0xFFE0E4EC),
    onSurfaceVariant = Color(0xFF44474E),
)

private val DarkColors = darkColorScheme(
    primary = Periwinkle,
    onPrimary = NavyDeep,
    primaryContainer = NavyMid,
    onPrimaryContainer = Periwinkle,
    secondary = PeriwinkleDim,
    onSecondary = NavyDeep,
    background = Color(0xFF14181E),
    onBackground = Color(0xFFE3E6EC),
    surface = Color(0xFF14181E),
    onSurface = Color(0xFFE3E6EC),
    surfaceVariant = Color(0xFF2A3038),
    onSurfaceVariant = Color(0xFFC3C8D2),
)

// Bewusst ohne dynamische Systemfarben: die Palette kommt aus dem App-Icon und
// bleibt so in beiden Themes kontraststark und vorhersagbar.
@Composable
fun ShutterPilotTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
