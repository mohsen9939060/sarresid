package ir.sarresid.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import ir.sarresid.app.core.Clock
import ir.sarresid.app.ui.form.DueFormScreen
import ir.sarresid.app.ui.home.HomeScreen
import kotlinx.coroutines.delay

/** ریشه‌ی رابط: صفحه‌ی اصلی یا فرم افزودن/ویرایش. راست‌به‌چپ اجباری است. */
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
                    HomeScreen(
                        dues = dues,
                        unit = unit,
                        todayEpochDay = today,
                        onAdd = { viewModel.openNewForm() },
                        onEdit = { due -> viewModel.openEditForm(due) },
                        onMarkPaid = { due -> viewModel.markPaid(due) },
                        onUnitChange = { value -> viewModel.setUnit(value) }
                    )
                }
            }
        }
    }
}
