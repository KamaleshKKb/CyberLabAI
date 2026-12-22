package com.cyberlab.ai.ui.theme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = CyberCyan, secondary = CyberPurple,
    background = CyberBg, surface = CyberSurface,
    onPrimary = CyberBg, onSurface = CyberText,
    onBackground = CyberText, tertiary = CyberGreen,
    surfaceVariant = Color(0xFF1E2540), onSurfaceVariant = CyberMuted
)

@Composable
fun CyberLabTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}
