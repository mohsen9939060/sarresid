package ir.sarresid.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import ir.sarresid.app.core.CalendarGrid
import ir.sarresid.app.core.Clock
import ir.sarresid.app.core.JalaliCalendar
import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.ui.calendar.CalendarScreen
import ir.sarresid.app.ui.components.PayConfirmDialog
import ir.sarresid.app.ui.form.DueFormScreen
import ir.sarresid.app.ui.home.HomeScreen
import kotlinx.coroutines.delay

private const val TAB_HOME = 0
private const val TAB_CALENDAR = 1

/** ریشه‌ی رابط: تب خانه، تب تقویم یا فرم افزودن/ویرایش. راست‌به‌چپ اجباری است. */
@Composable
fun AppRoot(viewModel: DueViewModel) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val dues by viewModel.dues.collectAsState()
        val unit by viewModel.unit.collectAsState()
        val form by viewModel.form.collectAsState()

        // «امروز» هر دقیقه تازه می‌شود تا بعد از نیمه‌شب هم درست بماند.
        var today by remember { mutableStateOf(Clock.todayEpochDay()) }
        LaunchedEffect(Unit) {
            while (true) {
                delay(60_000L)
                today = Clock.todayEpochDay()
            }
        }

        // وضعیت‌های رابط که با چرخش صفحه هم می‌مانند.
        var tab by rememberSaveable { mutableStateOf(TAB_HOME) }
        val startDate = remember { JalaliCalendar.fromEpochDay(Clock.todayEpochDay()) }
        var calYear by rememberSaveable { mutableStateOf(startDate.year) }
        var calMonth by rememberSaveable { mutableStateOf(startDate.month) }
        var selectedDay by rememberSaveable { mutableStateOf(Clock.todayEpochDay()) }
        var payTarget by remember { mutableStateOf<DueEntity?>(null) }

        val formOpen = form != null
        BackHandler(enabled = formOpen) { viewModel.closeForm() }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Crossfade(targetState = formOpen, label = "screen") { showForm ->
                val current = form
                if (showForm && current != null) {
                    DueFormScreen(
                        state = current,
                        isEditing = current.id != 0L,
                        todayEpochDay = today,
                        onChange = { transform -> viewModel.updateForm(transform) },
                        onType = { type -> viewModel.changeType(type) },
                        onTemplate = { template -> viewModel.applyTemplate(template) },
                        onSave = { viewModel.submitForm() },
                        onClose = { viewModel.closeForm() },
                        onDelete = { viewModel.deleteFromForm() }
                    )
                } else {
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        bottomBar = {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = tab == TAB_HOME,
                                    onClick = { tab = TAB_HOME },
                                    icon = { Text("🏠") },
                                    label = { Text("خانه") }
                                )
                                NavigationBarItem(
                                    selected = tab == TAB_CALENDAR,
                                    onClick = { tab = TAB_CALENDAR },
                                    icon = { Text("🗓️") },
                                    label = { Text("تقویم") }
                                )
                            }
                        },
                        floatingActionButton = {
                            ExtendedFloatingActionButton(
                                onClick = {
                                    viewModel.openNewForm(if (tab == TAB_CALENDAR) selectedDay else null)
                                }
                            ) {
                                Text("+ افزودن سررسید")
                            }
                        }
                    ) { inner ->
                        if (tab == TAB_HOME) {
                            HomeScreen(
                                dues = dues,
                                unit = unit,
                                todayEpochDay = today,
                                contentPadding = inner,
                                onEdit = { due -> viewModel.openEditForm(due) },
                                onRequestPay = { due -> payTarget = due },
                                onUnitChange = { value -> viewModel.setUnit(value) }
                            )
                        } else {
                            CalendarScreen(
                                dues = dues,
                                unit = unit,
                                todayEpochDay = today,
                                year = calYear,
                                month = calMonth,
                                selectedEpochDay = selectedDay,
                                contentPadding = inner,
                                onMonthChange = { year, month ->
                                    calYear = year
                                    calMonth = month
                                    // با عوض شدن ماه، روز انتخاب‌شده به امروز (اگر در این ماه است) یا اول ماه می‌رود.
                                    val grid = CalendarGrid.build(year, month)
                                    selectedDay = if (today in grid.firstEpochDay..grid.lastEpochDay) today else grid.firstEpochDay
                                },
                                onSelectDay = { epoch -> selectedDay = epoch },
                                onEdit = { due -> viewModel.openEditForm(due) },
                                onRequestPay = { due -> payTarget = due }
                            )
                        }
                    }
                }
            }
        }

        val target = payTarget
        if (target != null) {
            PayConfirmDialog(
                target = target,
                onConfirm = {
                    viewModel.markPaid(target)
                    payTarget = null
                },
                onDismiss = { payTarget = null }
            )
        }
    }
}
