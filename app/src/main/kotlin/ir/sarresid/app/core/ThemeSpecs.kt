package ir.sarresid.app.core

/**
 * مشخصات یک تم (رنگ‌ها به‌صورت ARGB). این‌ها خالص‌اند تا بتوان کنتراست را با تست واحد سنجید؛
 * `ui/theme/Palettes.kt` از روی همین‌ها ColorScheme می‌سازد.
 */
data class ThemeSpec(
    val id: String,
    val nameFa: String,
    val isDark: Boolean,
    val primary: Long,
    val onPrimary: Long,
    val primaryContainer: Long,
    val onPrimaryContainer: Long,
    val background: Long,
    val onBackground: Long,
    val surface: Long,
    val onSurface: Long,
    val surfaceVariant: Long,
    val onSurfaceVariant: Long,
    val outline: Long,
    val error: Long,
    val onError: Long
)

object ThemeSpecs {

    /** شناسه‌ی «خودکار»: روشن یا تیره بودن را از سیستم می‌گیرد. */
    const val AUTO = "auto"

    const val DEFAULT_LIGHT = "indigo"
    const val DEFAULT_DARK = "night"

    val indigo = ThemeSpec(
        id = "indigo", nameFa = "نیلی", isDark = false,
        primary = 0xFF4C3FD1, onPrimary = 0xFFFFFFFF, primaryContainer = 0xFFE3DFFF, onPrimaryContainer = 0xFF1A1060,
        background = 0xFFF7F6FF, onBackground = 0xFF1B1A2E, surface = 0xFFFFFFFF, onSurface = 0xFF1B1A2E,
        surfaceVariant = 0xFFE9E7FA, onSurfaceVariant = 0xFF4A4868, outline = 0xFF6F6D8E,
        error = 0xFFB3261E, onError = 0xFFFFFFFF
    )

    val mint = ThemeSpec(
        id = "mint", nameFa = "نعناع", isDark = false,
        primary = 0xFF0B7A6B, onPrimary = 0xFFFFFFFF, primaryContainer = 0xFFCDEFE6, onPrimaryContainer = 0xFF00382F,
        background = 0xFFF2FAF7, onBackground = 0xFF10231F, surface = 0xFFFFFFFF, onSurface = 0xFF10231F,
        surfaceVariant = 0xFFDDF0EA, onSurfaceVariant = 0xFF3C5B54, outline = 0xFF6B8A83,
        error = 0xFFB3261E, onError = 0xFFFFFFFF
    )

    val amber = ThemeSpec(
        id = "amber", nameFa = "کهربا", isDark = false,
        primary = 0xFF9A4400, onPrimary = 0xFFFFFFFF, primaryContainer = 0xFFFFDCC2, onPrimaryContainer = 0xFF3B1A00,
        background = 0xFFFFF8F0, onBackground = 0xFF2B1C0F, surface = 0xFFFFFFFF, onSurface = 0xFF2B1C0F,
        surfaceVariant = 0xFFF6E6D4, onSurfaceVariant = 0xFF5A4330, outline = 0xFF8A6F58,
        error = 0xFFB3261E, onError = 0xFFFFFFFF
    )

    val night = ThemeSpec(
        id = "night", nameFa = "شب", isDark = true,
        primary = 0xFFB9B0FF, onPrimary = 0xFF1C1260, primaryContainer = 0xFF342C8F, onPrimaryContainer = 0xFFE3DFFF,
        background = 0xFF12111F, onBackground = 0xFFE8E6FA, surface = 0xFF1B1A2E, onSurface = 0xFFE8E6FA,
        surfaceVariant = 0xFF2A2842, onSurfaceVariant = 0xFFC9C6E6, outline = 0xFF8C89B0,
        error = 0xFFF2B8B5, onError = 0xFF601410
    )

    /** تم دلخواه: آبی عمیق اقیانوس با تأکید فیروزه‌ای. */
    val ocean = ThemeSpec(
        id = "ocean", nameFa = "اقیانوس", isDark = true,
        primary = 0xFF5CC8E6, onPrimary = 0xFF00323F, primaryContainer = 0xFF004D61, onPrimaryContainer = 0xFFB8EAFF,
        background = 0xFF0B1620, onBackground = 0xFFE3EEF5, surface = 0xFF12222F, onSurface = 0xFFE3EEF5,
        surfaceVariant = 0xFF1D3446, onSurfaceVariant = 0xFFB7CAD8, outline = 0xFF7E97A8,
        error = 0xFFF2B8B5, onError = 0xFF601410
    )

    val all: List<ThemeSpec> = listOf(indigo, mint, amber, night, ocean)

    fun byId(id: String): ThemeSpec? = all.firstOrNull { it.id == id }

    /** تم نهایی از روی انتخاب کاربر؛ «خودکار» یا شناسه‌ی نامعتبر به تم پیش‌فرض روشن/تیره می‌رود. */
    fun resolve(setting: String, systemDark: Boolean): ThemeSpec {
        val chosen = byId(setting)
        if (chosen != null) return chosen
        return if (systemDark) night else indigo
    }
}

/** نسبت کنتراست WCAG بین دو رنگ ARGB (۱ تا ۲۱). */
object Contrast {

    private fun channel(value: Long): Double {
        val c = value / 255.0
        return if (c <= 0.03928) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
    }

    fun luminance(argb: Long): Double {
        val r = channel((argb shr 16) and 0xFF)
        val g = channel((argb shr 8) and 0xFF)
        val b = channel(argb and 0xFF)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    fun ratio(a: Long, b: Long): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }
}
