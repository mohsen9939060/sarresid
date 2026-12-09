package ir.sarresid.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.sarresid.app.core.DueSummary
import ir.sarresid.app.core.DueTiming
import ir.sarresid.app.core.DueTotals
import ir.sarresid.app.core.JalaliCalendar
import ir.sarresid.app.core.MoneyFormat
import ir.sarresid.app.core.MoneyUnit
import ir.sarresid.app.core.PersianDigits
import ir.sarresid.app.core.Urgency
import ir.sarresid.app.data.Direction
import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueType
import ir.sarresid.app.data.Recurrence
import ir.sarresid.app.ui.components.ChoiceChip
import ir.sarresid.app.ui.components.ClickableCard
import ir.sarresid.app.ui.theme.urgencyStyle

@Composable
fun HomeScreen(
    dues: List<DueEntity>?,
    unit: MoneyUnit,
    todayEpochDay: Long,
    onAdd: () -> Unit,
    onEdit: (DueEntity) -> Unit,
    onMarkPaid: (DueEntity) -> Unit,
    onUnitChange: (MoneyUnit) -> Unit
) {
    val dueList = dues.orEmpty()
    val totals = remember(dues, todayEpochDay) { DueSummary.totals(dueList, todayEpochDay) }
    val groups = remember(dues, todayEpochDay) { DueSummary.groupByUrgency(dueList, todayEpochDay) }
    var payTarget by remember { mutableStateOf<DueEntity?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAdd) {
                Text(text = "+ افزودن سررسید", style = MaterialTheme.typography.labelLarge)
            }
        }
    ) { inner ->
        if (dues == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = inner.calculateTopPadding() + 12.dp,
                    bottom = inner.calculateBottomPadding() + 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "header") {
                    Header(todayEpochDay = todayEpochDay, unit = unit, onUnitChange = onUnitChange)
                }
                item(key = "summary") {
                    SummaryBlock(totals = totals, unit = unit)
                }
                if (dueList.isEmpty()) {
                    item(key = "empty") { EmptyState() }
                } else {
                    for ((urgency, list) in groups) {
                        item(key = "h_" + urgency.name) {
                            val style = urgencyStyle(urgency)
                            Text(
                                text = urgency.labelFa + " · " + PersianDigits.toPersian(list.size.toString()),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (urgency == Urgency.LATER) {
                                    MaterialTheme.colorScheme.onBackground
                                } else {
                                    style.content
                                },
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                        items(list, key = { it.id }) { due ->
                            DueCard(
                                due = due,
                                unit = unit,
                                todayEpochDay = todayEpochDay,
                                onClick = { onEdit(due) },
                                onMarkPaid = { payTarget = due }
                            )
                        }
                    }
                }
            }
        }
    }

    val target = payTarget
    if (target != null) {
        val receive = target.direction == Direction.RECEIVE
        AlertDialog(
            onDismissRequest = { payTarget = null },
            title = { Text(if (receive) "ثبت دریافت" else "ثبت پرداخت") },
            text = {
                Text(
                    "«" + target.title + "» " + (if (receive) "دریافت شد؟" else "پرداخت شد؟") +
                        if (target.type == DueType.INSTALLMENT) "\nقسط بعدی خودکار برای ماه بعد ثبت می‌شود." else ""
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onMarkPaid(target)
                    payTarget = null
                }) { Text("بله") }
            },
            dismissButton = {
                TextButton(onClick = { payTarget = null }) { Text("نه") }
            }
        )
    }
}

@Composable
private fun Header(todayEpochDay: Long, unit: MoneyUnit, onUnitChange: (MoneyUnit) -> Unit) {
    val today = JalaliCalendar.fromEpochDay(todayEpochDay)
    val weekday = JalaliCalendar.weekdayName(JalaliCalendar.dayOfWeek(todayEpochDay))
    Column {
        Text(
            text = "سررسید",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = weekday + " " + today.formatLong(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceChip(label = MoneyUnit.TOMAN.labelFa, selected = unit == MoneyUnit.TOMAN, onClick = { onUnitChange(MoneyUnit.TOMAN) })
            ChoiceChip(label = MoneyUnit.RIAL.labelFa, selected = unit == MoneyUnit.RIAL, onClick = { onUnitChange(MoneyUnit.RIAL) })
        }
    }
}

@Composable
private fun SummaryBlock(totals: DueTotals, unit: MoneyUnit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.primary)
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "این هفته باید بپردازی",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = MoneyFormat.format(totals.weekRial, unit),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                if (totals.overdueCount > 0) {
                    Text(
                        text = PersianDigits.toPersian(totals.overdueCount.toString()) + " مورد عقب‌افتاده: " +
                            MoneyFormat.format(totals.overdueRial, unit),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MiniTotal(label = "ماه جاری", rial = totals.thisMonthRial, unit = unit, modifier = Modifier.weight(1f))
            MiniTotal(label = "ماه بعد", rial = totals.nextMonthRial, unit = unit, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun MiniTotal(label: String, rial: Long, unit: MoneyUnit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = MoneyFormat.format(rial, unit),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "🗓️", style = MaterialTheme.typography.displayMedium)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "هنوز سررسیدی ثبت نکرده‌ای",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "با دکمه‌ی «افزودن سررسید» اولین مورد را بساز. با قالب‌های آماده کمتر از ۱۰ ثانیه طول می‌کشد.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DueCard(
    due: DueEntity,
    unit: MoneyUnit,
    todayEpochDay: Long,
    onClick: () -> Unit,
    onMarkPaid: () -> Unit
) {
    val days = DueTiming.daysUntil(due.dueEpochDay, todayEpochDay)
    val style = urgencyStyle(DueTiming.urgency(days))
    val date = JalaliCalendar.fromEpochDay(due.dueEpochDay)
    val receive = due.direction == Direction.RECEIVE

    ClickableCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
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
                        text = metaText(due),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = date.formatLong(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onMarkPaid) {
                    Text(if (receive) "دریافت شد" else "پرداخت شد")
                }
            }
        }
    }
}

private fun metaText(due: DueEntity): String {
    val parts = ArrayList<String>()
    parts.add(due.type.labelFa)
    if (due.type == DueType.INSTALLMENT && due.installmentTotal > 0) {
        parts.add(PersianDigits.toPersian("قسط " + (due.installmentPaid + 1) + " از " + due.installmentTotal))
    }
    if (due.type == DueType.CHECK) {
        parts.add(due.direction.labelFa)
    }
    if (due.type != DueType.INSTALLMENT && due.type != DueType.CHECK && due.recurrence != Recurrence.NONE) {
        if (due.recurrence == Recurrence.CUSTOM_DAYS && due.recurrenceEveryDays > 0) {
            parts.add(PersianDigits.toPersian("هر " + due.recurrenceEveryDays + " روز"))
        } else {
            parts.add(due.recurrence.labelFa)
        }
    }
    return parts.joinToString(" · ")
}
