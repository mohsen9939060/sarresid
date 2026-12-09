package ir.sarresid.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.sarresid.app.core.JalaliCalendar
import ir.sarresid.app.core.JalaliDate
import ir.sarresid.app.core.PersianDigits

private val WEEKDAY_SHORT = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

/**
 * انتخاب تاریخ جلالی با تقویم ماهانه (شنبه اولین ستون).
 * خروجی «شماره‌ی روز» است (epoch day).
 */
@Composable
fun JalaliDatePickerDialog(
    initialEpochDay: Long,
    todayEpochDay: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    val initial = remember(initialEpochDay) { JalaliCalendar.fromEpochDay(initialEpochDay) }
    var year by remember { mutableStateOf(initial.year.coerceIn(JalaliCalendar.MIN_YEAR, JalaliCalendar.MAX_YEAR)) }
    var month by remember { mutableStateOf(initial.month) }
    var day by remember { mutableStateOf(initial.day) }

    val length = JalaliCalendar.monthLength(year, month)
    val selectedDay = minOf(day, length)
    val firstEpoch = JalaliCalendar.toEpochDay(JalaliDate(year, month, 1))
    val firstWeekday = JalaliCalendar.dayOfWeek(firstEpoch)
    val rows = (firstWeekday + length + 6) / 7

    fun goMonth(delta: Int) {
        var y = year
        var m = month + delta
        if (m < 1) {
            m = 12
            y -= 1
        } else if (m > 12) {
            m = 1
            y += 1
        }
        if (y in JalaliCalendar.MIN_YEAR..JalaliCalendar.MAX_YEAR) {
            year = y
            month = m
        }
    }

    fun goYear(delta: Int) {
        val y = year + delta
        if (y in JalaliCalendar.MIN_YEAR..JalaliCalendar.MAX_YEAR) year = y
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("انتخاب تاریخ") },
        text = {
            Column {
                // در راست‌به‌چپ، دکمه‌ی اول سمت راست است: «قبلی» راست و «بعدی» چپ.
                NavRow(
                    label = JalaliCalendar.monthName(month),
                    onPrevious = { goMonth(-1) },
                    onNext = { goMonth(1) }
                )
                NavRow(
                    label = PersianDigits.toPersian(year.toString()),
                    onPrevious = { goYear(-1) },
                    onNext = { goYear(1) }
                )
                Spacer(modifier = Modifier.padding(top = 8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (name in WEEKDAY_SHORT) {
                        Text(
                            text = name,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                for (r in 0 until rows) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (c in 0 until 7) {
                            val d = r * 7 + c - firstWeekday + 1
                            if (d in 1..length) {
                                DayCell(
                                    text = PersianDigits.toPersian(d.toString()),
                                    selected = d == selectedDay,
                                    today = firstEpoch + d - 1L == todayEpochDay,
                                    onClick = { day = d },
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(JalaliCalendar.toEpochDay(JalaliDate(year, month, selectedDay))) }
            ) { Text("تأیید") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDismiss) { Text("انصراف") }
                TextButton(onClick = {
                    val t = JalaliCalendar.fromEpochDay(todayEpochDay)
                    year = t.year.coerceIn(JalaliCalendar.MIN_YEAR, JalaliCalendar.MAX_YEAR)
                    month = t.month
                    day = t.day
                }) { Text("امروز") }
            }
        }
    )
}

@Composable
private fun NavRow(label: String, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TextButton(onClick = onPrevious) { Text("▶") }
        Text(text = label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        TextButton(onClick = onNext) { Text("◀") }
    }
}

@Composable
private fun DayCell(
    text: String,
    selected: Boolean,
    today: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val background = when {
        selected -> MaterialTheme.colorScheme.primary
        today -> MaterialTheme.colorScheme.surfaceVariant
        else -> Color.Transparent
    }
    val content = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(background)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = content, style = MaterialTheme.typography.bodyMedium)
    }
}
