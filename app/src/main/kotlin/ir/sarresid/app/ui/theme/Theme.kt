package ir.sarresid.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun SarresidTheme(
    palette: AppPalette = Palettes.forSystem(isSystemInDarkTheme()),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = palette.scheme,
        typography = SarresidTypography,
        content = content
    )
}
