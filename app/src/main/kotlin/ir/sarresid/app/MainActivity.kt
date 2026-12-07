package ir.sarresid.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.sarresid.app.core.Clock
import ir.sarresid.app.core.JalaliCalendar
import ir.sarresid.app.core.MoneyFormat
import ir.sarresid.app.core.MoneyUnit
import ir.sarresid.app.core.PersianDigits
import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueRepository
import ir.sarresid.app.data.DueType
import ir.sarresid.app.ui.theme.SarresidTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as SarresidApp).repository
        setContent {
            SarresidTheme {
                CoreCheckScreen(repository)
            }
        }
    }
}

/**
 * صفحه‌ی موقت «بررسی هسته» برای تست روی گوشی (تقویم جلالی، قالب مبلغ، فونت و Room).
 * در v0.3.0 با صفحه‌ی اصلی واقعی جایگزین می‌شود.
 */
@Composable
fun CoreCheckScreen(repository: DueRepository) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val scope = rememberCoroutineScope()
        val dues by remember(repository) { repository.observeActive() }
            .collectAsState(initial = emptyList())
        var unit by remember { mutableStateOf(MoneyUnit.TOMAN) }

        val todayEpoch = remember { Clock.todayEpochDay() }
        val today = remember(todayEpoch) { JalaliCalendar.fromEpochDay(todayEpoch) }
        val weekday = JalaliCalendar.weekdayName(JalaliCalendar.dayOfWeek(todayEpoch))
        val sampleRial = 12_500_000L

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                  Column {
                    Text(
                        text = stringResource(R.string.hello),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.tagline),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                  }
                }

                item {
                    InfoCard(
                        title = "امروز (تقویم جلالی)",
                        value = "$weekday ${today.formatLong()}",
                        detail = "قالب کوتاه: ${today.formatShort()}"
                    )
                }

                item {
                  Column {
                    InfoCard(
                        title = "قالب مبلغ (نمونه‌ی ۱٬۲۵۰٬۰۰۰ تومان)",
                        value = MoneyFormat.format(sampleRial, unit),
                        detail = "داخل دیتابیس همیشه ریال ذخیره می‌شود: " +
                            MoneyFormat.format(sampleRial, MoneyUnit.RIAL)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(onClick = { unit = MoneyUnit.TOMAN }) { Text("تومان") }
                        OutlinedButton(onClick = { unit = MoneyUnit.RIAL }) { Text("ریال") }
                    }
                  }
                }

                item {
                  Column {
                    InfoCard(
                        title = "پایگاه داده (Room)",
                        value = "سررسیدهای فعال: " +
                            PersianDigits.toPersian(dues.size.toString()),
                        detail = "با دکمه‌ها یک سررسید آزمایشی اضافه یا همه را پاک کن."
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(onClick = {
                            scope.launch {
                                repository.add(
                                    DueEntity(
                                        title = "قسط آزمایشی",
                                        type = DueType.INSTALLMENT,
                                        amountRial = sampleRial,
                                        dueEpochDay = todayEpoch + (dues.size + 1) * 3L,
                                        createdAtMillis = System.currentTimeMillis()
                                    )
                                )
                            }
                        }) { Text("افزودن آزمایشی") }
                        OutlinedButton(onClick = {
                            scope.launch { repository.deleteAll() }
                        }) { Text("پاک کردن همه") }
                    }
                  }
                }

                items(dues, key = { it.id }) { due ->
                    InfoCard(
                        title = due.type.labelFa,
                        value = due.title,
                        detail = MoneyFormat.format(due.amountRial, unit) + " · " +
                            JalaliCalendar.fromEpochDay(due.dueEpochDay).formatLong()
                    )
                }

                item {
                    Text(
                        text = stringResource(R.string.version_fmt, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, value: String, detail: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
