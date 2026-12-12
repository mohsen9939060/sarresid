package ir.sarresid.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import ir.sarresid.app.core.ThemeSpec
import ir.sarresid.app.core.ThemeSpecs

/** یک پالت رنگ آماده‌ی Compose که از روی [ThemeSpec] ساخته می‌شود. */
data class AppPalette(
    val id: String,
    val nameFa: String,
    val isDark: Boolean,
    val scheme: ColorScheme
)

object Palettes {

    val all: List<AppPalette> = ThemeSpecs.all.map { toPalette(it) }

    /** پالت نهایی از روی انتخاب کاربر («خودکار» یا شناسه‌ی تم) و حالت تیره‌ی سیستم. */
    fun resolve(themeId: String, systemDark: Boolean): AppPalette {
        val spec = ThemeSpecs.resolve(themeId, systemDark)
        return all.first { it.id == spec.id }
    }

    fun byId(id: String): AppPalette? = all.firstOrNull { it.id == id }

    private fun toPalette(spec: ThemeSpec): AppPalette {
        val primary = Color(spec.primary)
        val onPrimary = Color(spec.onPrimary)
        val primaryContainer = Color(spec.primaryContainer)
        val onPrimaryContainer = Color(spec.onPrimaryContainer)
        val background = Color(spec.background)
        val onBackground = Color(spec.onBackground)
        val surface = Color(spec.surface)
        val onSurface = Color(spec.onSurface)
        val surfaceVariant = Color(spec.surfaceVariant)
        val onSurfaceVariant = Color(spec.onSurfaceVariant)
        val outline = Color(spec.outline)
        val error = Color(spec.error)
        val onError = Color(spec.onError)

        val scheme = if (spec.isDark) {
            darkColorScheme(
                primary = primary,
                onPrimary = onPrimary,
                primaryContainer = primaryContainer,
                onPrimaryContainer = onPrimaryContainer,
                secondary = primary,
                onSecondary = onPrimary,
                secondaryContainer = primaryContainer,
                onSecondaryContainer = onPrimaryContainer,
                background = background,
                onBackground = onBackground,
                surface = surface,
                onSurface = onSurface,
                surfaceVariant = surfaceVariant,
                onSurfaceVariant = onSurfaceVariant,
                outline = outline,
                error = error,
                onError = onError,
                surfaceContainerLowest = surface,
                surfaceContainerLow = surface,
                surfaceContainer = surface,
                surfaceContainerHigh = surfaceVariant,
                surfaceContainerHighest = surfaceVariant
            )
        } else {
            lightColorScheme(
                primary = primary,
                onPrimary = onPrimary,
                primaryContainer = primaryContainer,
                onPrimaryContainer = onPrimaryContainer,
                secondary = primary,
                onSecondary = onPrimary,
                secondaryContainer = primaryContainer,
                onSecondaryContainer = onPrimaryContainer,
                background = background,
                onBackground = onBackground,
                surface = surface,
                onSurface = onSurface,
                surfaceVariant = surfaceVariant,
                onSurfaceVariant = onSurfaceVariant,
                outline = outline,
                error = error,
                onError = onError,
                surfaceContainerLowest = surface,
                surfaceContainerLow = surface,
                surfaceContainer = surface,
                surfaceContainerHigh = surfaceVariant,
                surfaceContainerHighest = surfaceVariant
            )
        }
        return AppPalette(spec.id, spec.nameFa, spec.isDark, scheme)
    }
}
