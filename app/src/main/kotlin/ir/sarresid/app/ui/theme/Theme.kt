package ir.sarresid.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF4C3FD1),
    onPrimary = Color(0xFFFFFFFF),
    background = Color(0xFFF7F6FF),
    onBackground = Color(0xFF1B1A2E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B1A2E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB9B0FF),
    onPrimary = Color(0xFF1C1260),
    background = Color(0xFF12111F),
    onBackground = Color(0xFFE8E6FA),
    surface = Color(0xFF1B1A2E),
    onSurface = Color(0xFFE8E6FA)
)

@Composable
fun SarresidTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
