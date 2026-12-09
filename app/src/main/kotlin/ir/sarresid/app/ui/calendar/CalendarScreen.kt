package ir.sarresid.app.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.sarresid.app.core.CalendarGrid
import ir.sarresid.app.core.DayEntry
import ir.sarresid.app.core.DueTiming
import ir.sarresid.app.core.JalaliCalendar
import ir.sarresid.app.core.MoneyFormat
import ir.sarresid.app.core.MoneyUnit
import ir.sarresid.app.core.PersianDigits
import ir.sarresid.app.data.Direction
import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.ui.components.ClickableCard
import ir.sarresid.app.ui.theme.urgencyStyle

private val WEEKDAY_SHORT = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

/** تقویم ماهانه‌ی جلالی با نقطه‌ی رنگی روی روزهای دارای سررسید و فهرست جزئیات روز انتخاب‌شده. */
@Composable
fun CalendarScreen(
    dues: List<DueEntity>?,
    unit: MoneyUnit,
    todayEpochDay: Long,
    year: Int,
    month: Int,
    selectedEpochDay: Long,
    contentPadding: PaddingValues,
    onMonthChange: (Int, Int) -> Unit,
    onSelectDay: (Long) -> Unit,
    onEdit: (DueEntity) -> Unit,
    onRequestPay: (DueEntity) -> Unit
) {
    if (dues == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val grid = remember(year, month) { CalendarGrid.build(year, month) }
    val entries = remember(dues, grid) { CalendarGrid.entriesByDay(dues, grid) }
    val selectedEntries = entries[selectedEpochDay].orEmpty()
    val today = JalaliCalendar.fromEpochDay(todayEpochDay)
    val selected = JalaliCalendar.fromEpochDay(selectedEpochDay)
    val selectedWeekday = JalaliCalendar.weekdayName(JalaliCalendar.dayOfWeek(selectedEpochDay))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "nav") {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // در راست‌به‌چپ، دکمه‌ی اول سمت راست است: «قبلی» راست و «بعدی» چپ.
                    TextButton(onClick = {
                        CalendarGrid.shift(year, month, -1)?.let { (y, m) -> onMonthChange(y, m) }
                    }) { Text("▶") }
                    Text(
                        text = JalaliCalendar.monthName(month) + " " + PersianDigits.toPersian(year.toString()),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(onClick = {
                        CalendarGrid.shift(year, month, 1)?.let { (y, m) -> onMonthChange(y, m) }
                    }) { Text("◀") }
                }
                if (year != today.year || month != today.month) {
                    TextButton(
                        onClick = { onMonthChange(today.year, today.month) },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) { Text("برگشت به امروز") }
                }
            }
        }

        item(key = "grid") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for ((index, name) in WEEKDAY_SHORT.withIndex()) {
                        Text(
                            text = name,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (index == 6) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                for (r in 0 until grid.rows) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (c in 0 until 7) {
                            val day = grid.dayAt(r, c)
                            if (day == null) {
                                Spacer(modifier = Modifier.weight(1f))
                            } else {
                                val epoch = grid.epochOf(day)
                                CalendarCell(
                                    day = day,
                                    entries = entries[epoch].orEmpty(),
                                    todayEpochDay = todayEpochDay,
                                    isToday = epoch == todayEpochDay,
                                    isSelected = epoch == selectedEpochDay,
                                    isFriday = c == 6,
                                    onClick = { onSelectDay(epoch) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "detail_header") {
            val payable = CalendarGrid.payableTotal(selectedEntries)
            val receivable = CalendarGrid.receivableTotal(selectedEntries)
            Column {
                Text(
                    text = selectedWeekday + " " + selected.formatLong(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (selectedEntries.isEmpty()) {
                    Text(
                        text = "برای این روز سررسیدی نیست. با دکمه‌ی «+ افزودن سررسید» یکی برایش بساز.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    val parts = ArrayList<String>()
                    parts.add(PersianDigits.toPersian(selectedEntries.size.toString()) + " مورد")
                    if (payable > 0L) parts.add("پرداختنی " + MoneyFormat.format(payable, unit))
                    if (receivable > 0L) parts.add("دریافتنی " + MoneyFormat.format(receivable, unit))
                    Text(
                        text = parts.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(selectedEntries, key = { it.due.id.toString() + "_" + it.epochDay }) { entry ->
            DayEntryCard(
                entry = entry,
                unit = unit,
                todayEpochDay = todayEpochDay,
                onEdit = { onEdit(entry.due) },
                onRequestPay = { onRequestPay(entry.due) }
            )
        }
    }
}

@Composable
private fun CalendarCell(
    day: Int,
    entries: List<DayEntry>,
    todayEpochDay: Long,
    isToday: Boolean,
    isSelected: Boolean,
    isFriday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val background = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isToday -> MaterialTheme.colorScheme.surfaceVariant
        else -> Color.Transparent
    }
    val numberColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isFriday -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }
    val dotColors = ArrayList<Color>()
    for (entry in entries.take(3)) {
        val base = if (isSelected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            urgencyStyle(DueTiming.urgency(DueTiming.daysUntil(entry.epochDay, todayEpochDay))).content
        }
        dotColors.add(if (entry.projected) base.copy(alpha = 0.45f) else base)
    }

    Box(
        modifier = modifier
            .aspectRatio(0.85f)
            .padding(2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = PersianDigits.toPersian(day.toString()),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                color = numberColor
            )
            Spacer(modifier = Modifier.height(3.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.height(6.dp)
            ) {
                for (color in dotColors) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }
        }
    }
}

@Composable
private fun DayEntryCard(
    entry: DayEntry,
    unit: MoneyUnit,
    todayEpochDay: Long,
    onEdit: () -> Unit,
    onRequestPay: () -> Unit
) {
    val due = entry.due
    val days = DueTiming.daysUntil(entry.epochDay, todayEpochDay)
    val style = urgencyStyle(DueTiming.urgency(days))
    val receive = due.direction == Direction.RECEIVE

    ClickableCard(onClick = onEdit, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = due.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = due.type.labelFa + if (entry.projected) " · پیش‌بینی‌شده" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(style.container)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = DueTiming.relativeText(days),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = style.content
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = MoneyFormat.format(due.amountRial, unit),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (receive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            if (!entry.projected) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onRequestPay) {
                        Text(if (receive) "دریافت شد" else "پرداخت شد")
                    }
                }
            }
        }
    }
}
