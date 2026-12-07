package ir.sarresid.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** یک پالت رنگ. در v0.7.0 تا پنج پالت و انتخاب کاربر اضافه می‌شود. */
data class AppPalette(
    val id: String,
    val nameFa: String,
    val isDark: Boolean,
    val scheme: ColorScheme
)

object Palettes {
    val Indigo = AppPalette(
        id = "indigo",
        nameFa = "نیلی",
        isDark = false,
        scheme = lightColorScheme(
            primary = Color(0xFF4C3FD1),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFE4E0FF),
            onPrimaryContainer = Color(0xFF1C1260),
            background = Color(0xFFF7F6FF),
            onBackground = Color(0xFF1B1A2E),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF1B1A2E),
            surfaceVariant = Color(0xFFEAE8F8),
            onSurfaceVariant = Color(0xFF47455C),
            outline = Color(0xFF79778F)
        )
    )

    val Night = AppPalette(
        id = "night",
        nameFa = "شب",
        isDark = true,
        scheme = darkColorScheme(
            primary = Color(0xFFB9B0FF),
            onPrimary = Color(0xFF1C1260),
            primaryContainer = Color(0xFF332A8F),
            onPrimaryContainer = Color(0xFFE4E0FF),
            background = Color(0xFF12111F),
            onBackground = Color(0xFFE8E6FA),
            surface = Color(0xFF1B1A2E),
            onSurface = Color(0xFFE8E6FA),
            surfaceVariant = Color(0xFF2A2840),
            onSurfaceVariant = Color(0xFFC9C6DE),
            outline = Color(0xFF938FA8)
        )
    )

    val all: List<AppPalette> = listOf(Indigo, Night)

    fun forSystem(systemDark: Boolean): AppPalette = if (systemDark) Night else Indigo
}
