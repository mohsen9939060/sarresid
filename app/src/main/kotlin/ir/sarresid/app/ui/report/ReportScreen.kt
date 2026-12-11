package ir.sarresid.app.ui.report

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.sarresid.app.core.CalendarGrid
import ir.sarresid.app.core.JalaliCalendar
import ir.sarresid.app.core.MoneyFormat
import ir.sarresid.app.core.MoneyUnit
import ir.sarresid.app.core.PersianDigits
import ir.sarresid.app.core.Reports
import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.ui.theme.categoryColor

/** تب «گزارش»: بار مالی ماه به تفکیک دسته، پیش‌بینی ۶ ماه و بدهی باقی‌مانده‌ی اقساط. */
@Composable
fun ReportScreen(
    dues: List<DueEntity>?,
    unit: MoneyUnit,
    todayEpochDay: Long,
    year: Int,
    month: Int,
    contentPadding: PaddingValues,
    onMonthChange: (Int, Int) -> Unit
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

    val today = JalaliCalendar.fromEpochDay(todayEpochDay)
    val slices = remember(dues, year, month) { Reports.breakdown(dues, year, month) }
    val total = Reports.total(slices)
    val forecast = remember(dues, todayEpochDay) { Reports.forecast(dues, today.year, today.month, 6) }
    val forecastTotal = forecast.sumOf { it.amountRial }
    val debts = remember(dues) { Reports.installmentDebts(dues) }
    val debtTotal = debts.sumOf { it.remainingRial }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "title") {
            Column {
                Text(
                    text = "گزارش",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "بار مالی از روی سررسیدهای ثبت‌شده و نوبت‌های پیش‌بینی‌شده‌ی تکراری‌ها و اقساط حساب می‌شود (پرداخت‌های انجام‌شده در گزارش نیستند).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item(key = "summary") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard(
                    label = "جمع ۶ ماه آینده",
                    value = MoneyFormat.format(forecastTotal, unit),
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    label = "بدهی باقی‌مانده‌ی اقساط",
                    value = MoneyFormat.format(debtTotal, unit),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item(key = "category") {
            ReportCard(title = "هزینه‌ی ماهانه به تفکیک دسته") {
                MonthNav(year = year, month = month, todayYear = today.year, todayMonth = today.month, onMonthChange = onMonthChange)
                if (slices.isEmpty()) {
                    Text(
                        text = "برای این ماه سررسید پرداختنی ثبت نشده است.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    val summary = "نمودار حلقوی: جمع " + MoneyFormat.format(total, unit) + " در " +
                        PersianDigits.toPersian(slices.size.toString()) + " دسته"
                    DonutChart(
                        slices = slices.map { ChartSlice(it.amountRial.toFloat(), categoryColor(it.category)) },
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .size(200.dp)
                            .align(Alignment.CenterHorizontally)
                            .semantics { contentDescription = summary }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = MoneyFormat.compact(total, unit),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = unit.labelFa,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    for (slice in slices) {
                        LegendRow(
                            color = categoryColor(slice.category),
                            label = slice.category.labelFa,
                            percent = Reports.percent(slice.amountRial, total),
                            amount = MoneyFormat.format(slice.amountRial, unit)
                        )
                    }
                }
            }
        }

        item(key = "forecast") {
            ReportCard(title = "پیش‌بینی ۶ ماه آینده") {
                if (forecastTotal <= 0L) {
                    Text(
                        text = "برای ۶ ماه آینده سررسید پرداختنی ثبت نشده است.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    val summary = "نمودار میله‌ای پیش‌بینی " + PersianDigits.toPersian(forecast.size.toString()) + " ماه، جمع " +
                        MoneyFormat.format(forecastTotal, unit)
                    BarChart(
                        bars = forecast.mapIndexed { index, item -> ChartBar(item.amountRial.toFloat(), index == 0) },
                        barColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        highlightColor = MaterialTheme.colorScheme.primary,
                        baselineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .semantics { contentDescription = summary }
                    )
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (item in forecast) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = MoneyFormat.compact(item.amountRial, unit),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                                Text(
                                    text = JalaliCalendar.monthName(item.month),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Text(
                        text = "واحد مبلغ‌ها: " + unit.labelFa,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item(key = "installments") {
            ReportCard(title = "بدهی باقی‌مانده‌ی اقساط") {
                if (debts.isEmpty()) {
                    Text(
                        text = "قسط فعالی نداری.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    Text(
                        text = MoneyFormat.format(debtTotal, unit),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    for (debt in debts) {
                        val due = debt.due
                        val fraction = if (due.installmentTotal > 0) {
                            due.installmentPaid.toFloat() / due.installmentTotal.toFloat()
                        } else {
                            0f
                        }
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = due.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = MoneyFormat.format(debt.remainingRial, unit),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            ProgressBar(fraction = fraction)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = PersianDigits.toPersian(
                                    due.installmentPaid.toString() + " از " + due.installmentTotal + " قسط پرداخت شده · " +
                                        debt.remainingCount + " قسط مانده، هرکدام "
                                ) + MoneyFormat.format(due.amountRial, unit),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(label: String, value: String, modifier: Modifier = Modifier) {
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
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ReportCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        content()
    }
}

@Composable
private fun MonthNav(year: Int, month: Int, todayYear: Int, todayMonth: Int, onMonthChange: (Int, Int) -> Unit) {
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
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            TextButton(onClick = {
                CalendarGrid.shift(year, month, 1)?.let { (y, m) -> onMonthChange(y, m) }
            }) { Text("◀") }
        }
        if (year != todayYear || month != todayMonth) {
            TextButton(
                onClick = { onMonthChange(todayYear, todayMonth) },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) { Text("برگشت به این ماه") }
        }
    }
}

@Composable
private fun LegendRow(color: androidx.compose.ui.graphics.Color, label: String, percent: Int, amount: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = PersianDigits.toPersian(percent.toString()) + "٪",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ProgressBar(fraction: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}
