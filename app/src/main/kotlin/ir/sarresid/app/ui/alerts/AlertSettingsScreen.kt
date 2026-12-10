package ir.sarresid.app.ui.alerts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.sarresid.app.core.AlertText

/** صفحه‌ی «هشدارها»: وضعیت اجازه‌ها، ساعت ارسال، اعلان آزمایشی و هشدار بعدی. */
@Composable
fun AlertSettingsScreen(
    notificationsEnabled: Boolean,
    needsRuntimePermission: Boolean,
    exactAlarmAllowed: Boolean,
    hour: Int,
    minute: Int,
    nextAlertText: String?,
    onRequestNotificationPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onChangeTime: (Int, Int) -> Unit,
    onSendTest: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "هشدارها",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            TextButton(onClick = onBack) { Text("بستن") }
        }

        StatusCard(
            title = "اعلان‌ها",
            ok = notificationsEnabled,
            description = if (notificationsEnabled) {
                "اعلان‌ها روشن‌اند؛ هشدار سررسیدها نشان داده می‌شود."
            } else {
                "اعلان‌ها خاموش‌اند، پس هشدار نمی‌بینی. اجازه بده یا از تنظیمات گوشی روشنشان کن."
            }
        ) {
            if (!notificationsEnabled) {
                if (needsRuntimePermission) {
                    Button(onClick = onRequestNotificationPermission) { Text("اجازه‌ی اعلان") }
                }
                OutlinedButton(onClick = onOpenNotificationSettings) { Text("تنظیمات اعلان گوشی") }
            }
        }

        StatusCard(
            title = "زمان دقیق هشدار",
            ok = exactAlarmAllowed,
            description = if (exactAlarmAllowed) {
                "اجازه‌ی آلارم دقیق داده شده؛ هشدار سر ساعت می‌آید."
            } else {
                "بدون این اجازه هشدار ممکن است چند دقیقه دیرتر برسد. در Android 14 به بعد باید دستی روشنش کنی."
            }
        ) {
            if (!exactAlarmAllowed) {
                OutlinedButton(onClick = onOpenExactAlarmSettings) { Text("روشن کردن آلارم دقیق") }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "ساعت ارسال هشدارها",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "هر هشدار (قبل از سررسید و روز سررسید) همین ساعت می‌آید.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { onChangeTime((hour + 23) % 24, minute) },
                    modifier = Modifier.size(48.dp),
                    contentPadding = PaddingValues(0.dp)
                ) { Text("−") }
                Text(
                    text = AlertText.formatTime(hour, minute),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedButton(
                    onClick = { onChangeTime((hour + 1) % 24, minute) },
                    modifier = Modifier.size(48.dp),
                    contentPadding = PaddingValues(0.dp)
                ) { Text("+") }
                Spacer(modifier = Modifier.size(8.dp))
                OutlinedButton(
                    onClick = { onChangeTime(hour, (minute + 55) % 60) },
                    modifier = Modifier.size(48.dp),
                    contentPadding = PaddingValues(0.dp)
                ) { Text("−") }
                Text(
                    text = "دقیقه",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { onChangeTime(hour, (minute + 5) % 60) },
                    modifier = Modifier.size(48.dp),
                    contentPadding = PaddingValues(0.dp)
                ) { Text("+") }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "هشدار بعدی",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = nextAlertText ?: "هشدار آینده‌ای برنامه‌ریزی نشده. برای هر سررسید «یادآوری» را در فرم روی «بدون هشدار» نگذار.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.size(4.dp))
            OutlinedButton(
                onClick = onSendTest,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) { Text("ارسال اعلان آزمایشی") }
        }

        Spacer(modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun StatusCard(
    title: String,
    ok: Boolean,
    description: String,
    actions: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (ok) "✅" else "⚠️",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        actions()
    }
}
