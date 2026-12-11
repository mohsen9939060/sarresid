package ir.sarresid.app.ui.theme

import androidx.compose.ui.graphics.Color
import ir.sarresid.app.data.DueCategory

/** رنگ ثابت هر دسته در نمودارها؛ رنگ‌ها هم در حالت روشن و هم تیره دیده می‌شوند. */
fun categoryColor(category: DueCategory): Color = when (category) {
    DueCategory.RENT -> Color(0xFF5B6CFF)
    DueCategory.BUILDING_CHARGE -> Color(0xFF00A6A6)
    DueCategory.UTILITY -> Color(0xFFF29E4C)
    DueCategory.INSURANCE -> Color(0xFF8E6CEF)
    DueCategory.SUBSCRIPTION -> Color(0xFFEF5DA8)
    DueCategory.LOAN -> Color(0xFFE4572E)
    DueCategory.CHECK -> Color(0xFF4CAF50)
    DueCategory.OTHER -> Color(0xFF8D99AE)
}
