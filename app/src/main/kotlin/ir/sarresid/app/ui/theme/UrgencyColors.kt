package ir.sarresid.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import ir.sarresid.app.core.Urgency

/** رنگ نشان فوریت؛ بر اساس روشن یا تیره بودن پالت فعلی انتخاب می‌شود. */
data class UrgencyStyle(val container: Color, val content: Color)

@Composable
fun urgencyStyle(urgency: Urgency): UrgencyStyle {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return when (urgency) {
        Urgency.OVERDUE ->
            if (dark) UrgencyStyle(Color(0xFF4A1F1F), Color(0xFFFFB4B0)) else UrgencyStyle(Color(0xFFFDE2E1), Color(0xFF9B1C1C))
        Urgency.TODAY ->
            if (dark) UrgencyStyle(Color(0xFF4A2E12), Color(0xFFFFC999)) else UrgencyStyle(Color(0xFFFFE8D1), Color(0xFF9A4A00))
        Urgency.SOON ->
            if (dark) UrgencyStyle(Color(0xFF45390F), Color(0xFFFFE08A)) else UrgencyStyle(Color(0xFFFFF4CC), Color(0xFF7A5C00))
        Urgency.THIS_WEEK ->
            if (dark) UrgencyStyle(Color(0xFF11324D), Color(0xFF9CCBFF)) else UrgencyStyle(Color(0xFFE0F0FF), Color(0xFF0B4F8A))
        Urgency.LATER ->
            UrgencyStyle(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
