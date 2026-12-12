package ir.sarresid.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import ir.sarresid.app.core.ThemeSpecs

@Composable
fun SarresidTheme(
    themeId: String = ThemeSpecs.AUTO,
    content: @Composable () -> Unit
) {
    val palette = Palettes.resolve(themeId, isSystemInDarkTheme())
    MaterialTheme(
        colorScheme = palette.scheme,
        typography = SarresidTypography,
        content = content
    )
}
