package ir.sarresid.app.ui

import android.os.Build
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import ir.sarresid.app.BuildConfig
import ir.sarresid.app.alerts.AlertPermissions
import ir.sarresid.app.alerts.NotificationHelper
import ir.sarresid.app.core.AlertPlanner
import ir.sarresid.app.core.AlertText
import ir.sarresid.app.core.BatteryGuide
import ir.sarresid.app.core.CalendarGrid
import ir.sarresid.app.core.Clock
import ir.sarresid.app.core.JalaliCalendar
import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.SettingsStore
import ir.sarresid.app.ui.alerts.AlertSettingsScreen
import ir.sarresid.app.ui.calendar.CalendarScreen
import ir.sarresid.app.ui.components.LocalHideAmounts
import ir.sarresid.app.ui.components.PayConfirmDialog
import ir.sarresid.app.ui.form.DueFormScreen
import ir.sarresid.app.ui.home.HomeScreen
import ir.sarresid.app.ui.lock.BiometricHelper
import ir.sarresid.app.ui.lock.LockScreen
import ir.sarresid.app.ui.report.ReportScreen
import ir.sarresid.app.ui.settings.SettingsScreen
import kotlinx.coroutines.delay
import java.util.TimeZone

private const val TAB_HOME = 0
private const val TAB_CALENDAR = 1
private const val TAB_REPORT = 2
private const val TAB_SETTINGS = 3

/** ریشه‌ی رابط: تب خانه، تب تقویم یا فرم افزودن/ویرایش. راست‌به‌چپ اجباری است. */
@Composable
fun AppRoot(
    viewModel: DueViewModel,
    settings: SettingsStore,
    resumeTick: Int,
    onRequestNotificationPermission: () -> Unit,
    onRefreshAlerts: () -> Unit
) {
    val ui by viewModel.ui.collectAsState()
    val locked by viewModel.locked.collectAsState()
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalHideAmounts provides ui.hideAmounts
    ) {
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
        var reportYear by rememberSaveable { mutableStateOf(startDate.year) }
        var reportMonth by rememberSaveable { mutableStateOf(startDate.month) }
        var payTarget by remember { mutableStateOf<DueEntity?>(null) }

        // ----- هشدارها -----
        val context = LocalContext.current
        var showAlerts by rememberSaveable { mutableStateOf(false) }
        var alertTime by remember { mutableStateOf(settings.getAlertTime()) }
        // با هر بازگشت به اپ (مثلاً از تنظیمات گوشی) وضعیت اجازه‌ها دوباره خوانده می‌شود.
        val notificationsOn = remember(resumeTick) { AlertPermissions.notificationsEnabled(context) }
        val exactAllowed = remember(resumeTick) { AlertPermissions.canScheduleExact(context) }
        val batteryRestricted = remember(resumeTick) { !AlertPermissions.isIgnoringBatteryOptimizations(context) }
        val biometricSupported = remember { BiometricHelper.isAvailable(context) }
        val deviceName = remember { Build.MANUFACTURER + " " + Build.MODEL }
        val detectedBrand = remember { BatteryGuide.brandFor(Build.MANUFACTURER) }
        val nextAlertText = remember(dues, alertTime, resumeTick, showAlerts) {
            val list = dues.orEmpty()
            val now = System.currentTimeMillis()
            val tz = TimeZone.getDefault().getOffset(now)
            val plan = AlertPlanner.plan(list, alertTime.first, alertTime.second, tz, settings.getSnoozes())
            val decision = AlertPlanner.decide(plan, settings.getDeliveredKeys(), now, false)
            val at = decision.nextTriggerMillis
            if (at == null) {
                null
            } else {
                val title = list.firstOrNull { it.id == decision.nextDueId }?.title
                AlertText.formatTrigger(at, tz) + if (title != null) " · " + title else ""
            }
        }

        val formOpen = form != null
        BackHandler(enabled = formOpen) { viewModel.closeForm() }
        BackHandler(enabled = showAlerts && !formOpen) { showAlerts = false }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            if (locked) {
                LockScreen(
                    pinLength = ui.pinLength.coerceAtLeast(4),
                    biometricAvailable = ui.biometricEnabled && biometricSupported,
                    onSubmitPin = { pin -> viewModel.tryUnlock(pin) },
                    onBiometric = {
                        BiometricHelper.authenticate(context) { viewModel.unlockWithBiometric() }
                    }
                )
            } else Crossfade(targetState = formOpen, label = "screen") { showForm ->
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
                } else if (showAlerts) {
                    AlertSettingsScreen(
                        notificationsEnabled = notificationsOn,
                        needsRuntimePermission = AlertPermissions.needsRuntimeNotificationPermission(),
                        exactAlarmAllowed = exactAllowed,
                        hour = alertTime.first,
                        minute = alertTime.second,
                        nextAlertText = nextAlertText,
                        batteryRestricted = batteryRestricted,
                        deviceName = deviceName,
                        detectedBrand = detectedBrand,
                        onRequestNotificationPermission = onRequestNotificationPermission,
                        onOpenNotificationSettings = { AlertPermissions.openNotificationSettings(context) },
                        onOpenExactAlarmSettings = { AlertPermissions.openExactAlarmSettings(context) },
                        onChangeTime = { hour, minute ->
                            settings.setAlertTime(hour, minute)
                            alertTime = hour to minute
                            onRefreshAlerts()
                        },
                        onSendTest = { NotificationHelper.postTest(context) },
                        onOpenBatterySettings = { AlertPermissions.openBatteryOptimizationSettings(context) },
                        onOpenAppDetails = { AlertPermissions.openAppDetails(context) },
                        onBack = { showAlerts = false }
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
                                NavigationBarItem(
                                    selected = tab == TAB_REPORT,
                                    onClick = { tab = TAB_REPORT },
                                    icon = { Text("📊") },
                                    label = { Text("گزارش") }
                                )
                                NavigationBarItem(
                                    selected = tab == TAB_SETTINGS,
                                    onClick = { tab = TAB_SETTINGS },
                                    icon = { Text("⚙️") },
                                    label = { Text("تنظیمات") }
                                )
                            }
                        },
                        floatingActionButton = {
                            if (tab == TAB_HOME || tab == TAB_CALENDAR) {
                                ExtendedFloatingActionButton(
                                    onClick = {
                                        viewModel.openNewForm(if (tab == TAB_CALENDAR) selectedDay else null)
                                    }
                                ) {
                                    Text("+ افزودن سررسید")
                                }
                            }
                        }
                    ) { inner ->
                        if (tab == TAB_HOME) {
                            HomeScreen(
                                dues = dues,
                                unit = unit,
                                todayEpochDay = today,
                                contentPadding = inner,
                                notificationsOff = !notificationsOn,
                                hideAmounts = ui.hideAmounts,
                                onToggleHide = { viewModel.setHideAmounts(!ui.hideAmounts) },
                                onOpenAlerts = { showAlerts = true },
                                onEdit = { due -> viewModel.openEditForm(due) },
                                onRequestPay = { due -> payTarget = due },
                                onUnitChange = { value -> viewModel.setUnit(value) }
                            )
                        } else if (tab == TAB_CALENDAR) {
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
                        } else if (tab == TAB_REPORT) {
                            ReportScreen(
                                dues = dues,
                                unit = unit,
                                todayEpochDay = today,
                                year = reportYear,
                                month = reportMonth,
                                contentPadding = inner,
                                onMonthChange = { year, month ->
                                    reportYear = year
                                    reportMonth = month
                                }
                            )
                        } else {
                            SettingsScreen(
                                ui = ui,
                                unit = unit,
                                biometricSupported = biometricSupported,
                                versionName = BuildConfig.VERSION_NAME,
                                contentPadding = inner,
                                onThemeChange = { id -> viewModel.setTheme(id) },
                                onUnitChange = { value -> viewModel.setUnit(value) },
                                onHideAmountsChange = { hide -> viewModel.setHideAmounts(hide) },
                                onBlockScreenshotsChange = { block -> viewModel.setBlockScreenshots(block) },
                                onEnablePin = { pin -> viewModel.enablePin(pin) },
                                onCheckPin = { pin -> viewModel.checkPin(pin) },
                                onDisableLock = { viewModel.disableLock() },
                                onBiometricChange = { enabled -> viewModel.setBiometricEnabled(enabled) },
                                onTimeoutChange = { seconds -> viewModel.setLockTimeoutSeconds(seconds) },
                                onOpenAlerts = { showAlerts = true }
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
