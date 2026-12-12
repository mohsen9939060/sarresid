package ir.sarresid.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import ir.sarresid.app.core.LockPolicy
import ir.sarresid.app.core.MoneyUnit
import ir.sarresid.app.core.PersianDigits
import ir.sarresid.app.core.PinHasher
import ir.sarresid.app.core.ThemeSpecs
import ir.sarresid.app.data.UiSettings
import ir.sarresid.app.ui.components.ChoiceChip
import ir.sarresid.app.ui.theme.AppPalette
import ir.sarresid.app.ui.theme.Palettes

private enum class PinFlow { ENABLE, VERIFY_DISABLE, VERIFY_CHANGE, SET_NEW }

/** تب «تنظیمات»: تم، واحد مبلغ، حریم خصوصی، قفل برنامه و هشدارها. */
@Composable
fun SettingsScreen(
    ui: UiSettings,
    unit: MoneyUnit,
    biometricSupported: Boolean,
    versionName: String,
    contentPadding: PaddingValues,
    onThemeChange: (String) -> Unit,
    onUnitChange: (MoneyUnit) -> Unit,
    onHideAmountsChange: (Boolean) -> Unit,
    onBlockScreenshotsChange: (Boolean) -> Unit,
    onEnablePin: (String) -> Boolean,
    onCheckPin: (String) -> Boolean,
    onDisableLock: () -> Unit,
    onBiometricChange: (Boolean) -> Unit,
    onTimeoutChange: (Int) -> Unit,
    onOpenAlerts: () -> Unit
) {
    var flow by remember { mutableStateOf<PinFlow?>(null) }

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
            Text(
                text = "تنظیمات",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item(key = "theme") {
            SettingsCard(title = "تم", description = "با انتخاب هر تم، همان لحظه اعمال می‌شود. «خودکار» از حالت روشن/تیره‌ی گوشی پیروی می‌کند.") {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AutoThemeCard(selected = ui.themeId == ThemeSpecs.AUTO, onClick = { onThemeChange(ThemeSpecs.AUTO) })
                    for (palette in Palettes.all) {
                        ThemeCard(palette = palette, selected = ui.themeId == palette.id, onClick = { onThemeChange(palette.id) })
                    }
                }
            }
        }

        item(key = "money") {
            SettingsCard(title = "مبلغ‌ها") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChip(label = MoneyUnit.TOMAN.labelFa, selected = unit == MoneyUnit.TOMAN, onClick = { onUnitChange(MoneyUnit.TOMAN) })
                    ChoiceChip(label = MoneyUnit.RIAL.labelFa, selected = unit == MoneyUnit.RIAL, onClick = { onUnitChange(MoneyUnit.RIAL) })
                }
                SwitchRow(
                    title = "مخفی‌کردن مبلغ‌ها",
                    description = "همه‌ی مبلغ‌ها در برنامه و در اعلان‌ها «•••••» نشان داده می‌شوند. در صفحه‌ی خانه هم با دکمه‌ی 🙈 می‌شود سریع روشن و خاموشش کرد.",
                    checked = ui.hideAmounts,
                    onCheckedChange = onHideAmountsChange
                )
            }
        }

        item(key = "alerts") {
            SettingsCard(title = "هشدارها", description = "ساعت ارسال، اجازه‌ی اعلان و آلارم، و راهنمای باتری.") {
                OutlinedButton(
                    onClick = onOpenAlerts,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) { Text("🔔 تنظیمات هشدار") }
            }
        }

        item(key = "security") {
            SettingsCard(
                title = "امنیت",
                description = "همه‌ی اطلاعات فقط روی گوشی خودت می‌ماند. این قفل جلوی نگاه اتفاقی دیگران را می‌گیرد."
            ) {
                SwitchRow(
                    title = "قفل برنامه با پین",
                    description = "پین ۴ تا ۸ رقمی؛ بعد از ۵ پین اشتباه مدتی صبر لازم است.",
                    checked = ui.lockEnabled,
                    onCheckedChange = { wantOn ->
                        flow = if (wantOn) PinFlow.ENABLE else PinFlow.VERIFY_DISABLE
                    }
                )
                if (ui.lockEnabled) {
                    OutlinedButton(
                        onClick = { flow = PinFlow.VERIFY_CHANGE },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) { Text("تغییر پین") }

                    Text(
                        text = "قفل شدن بعد از دور شدن از برنامه",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (seconds in LockPolicy.TIMEOUT_OPTIONS_SECONDS) {
                            ChoiceChip(
                                label = LockPolicy.timeoutLabel(seconds),
                                selected = ui.lockTimeoutSeconds == seconds,
                                onClick = { onTimeoutChange(seconds) }
                            )
                        }
                    }
                    if (biometricSupported) {
                        SwitchRow(
                            title = "اثر انگشت یا چهره",
                            description = "علاوه بر پین، با اثر انگشت یا چهره هم قفل باز می‌شود (Android 11 به بالا).",
                            checked = ui.biometricEnabled,
                            onCheckedChange = onBiometricChange
                        )
                    }
                    Text(
                        text = "⚠️ اگر پین را فراموش کنی، راه بازیابی جز پاک‌کردن اطلاعات برنامه (Settings ← Apps ← سررسید ← Storage ← Clear data) نیست و همه‌ی سررسیدها پاک می‌شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SwitchRow(
                    title = "جلوگیری از اسکرین‌شات",
                    description = "اسکرین‌شات و نمایش محتوا در پیش‌نمایش برنامه‌های اخیر (Recents) را می‌بندد.",
                    checked = ui.blockScreenshots,
                    onCheckedChange = onBlockScreenshotsChange
                )
            }
        }

        item(key = "about") {
            SettingsCard(title = "درباره") {
                Text(
                    text = "سررسید · نسخه‌ی " + versionName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "کاملاً آفلاین: برنامه به اینترنت دسترسی ندارد و هیچ داده‌ای به جایی نمی‌فرستد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    when (flow) {
        PinFlow.ENABLE, PinFlow.SET_NEW -> PinDialog(
            title = if (flow == PinFlow.ENABLE) "ساخت پین" else "پین تازه",
            message = "یک پین ۴ تا ۸ رقمی بنویس. اگر فراموشش کنی، راه بازیابی جز پاک‌کردن اطلاعات برنامه نیست.",
            askConfirm = true,
            onDismiss = { flow = null },
            onSubmit = { pin ->
                if (onEnablePin(pin)) {
                    flow = null
                    null
                } else {
                    "پین نامعتبر است."
                }
            }
        )
        PinFlow.VERIFY_DISABLE -> PinDialog(
            title = "خاموش‌کردن قفل",
            message = "برای خاموش‌کردن قفل، پین فعلی را وارد کن.",
            askConfirm = false,
            onDismiss = { flow = null },
            onSubmit = { pin ->
                if (onCheckPin(pin)) {
                    onDisableLock()
                    flow = null
                    null
                } else {
                    "پین اشتباه است."
                }
            }
        )
        PinFlow.VERIFY_CHANGE -> PinDialog(
            title = "تغییر پین",
            message = "اول پین فعلی را وارد کن.",
            askConfirm = false,
            onDismiss = { flow = null },
            onSubmit = { pin ->
                if (onCheckPin(pin)) {
                    flow = PinFlow.SET_NEW
                    null
                } else {
                    "پین اشتباه است."
                }
            }
        )
        null -> Unit
    }
}

@Composable
private fun SettingsCard(title: String, description: String? = null, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (description != null) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        content()
    }
}

@Composable
private fun SwitchRow(title: String, description: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

/** پیش‌نمایش یک تم با رنگ‌های خودش (نه رنگ‌های تم فعلی). */
@Composable
private fun ThemeCard(palette: AppPalette, selected: Boolean, onClick: () -> Unit) {
    val scheme = palette.scheme
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .width(104.dp)
            .clip(shape)
            .background(scheme.background)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) scheme.primary else scheme.outline,
                shape = shape
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(scheme.surface)
                .padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(scheme.primary)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .width(28.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(scheme.surfaceVariant)
            )
        }
        Text(
            text = (if (selected) "✓ " else "") + palette.nameFa,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = scheme.onBackground
        )
    }
}

@Composable
private fun AutoThemeCard(selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .width(104.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = shape
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "🌓", style = MaterialTheme.typography.headlineSmall)
        }
        Text(
            text = (if (selected) "✓ " else "") + "خودکار",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * پنجره‌ی ورود پین. [onSubmit] پین لاتین و معتبر را می‌گیرد و اگر خطا بود متن خطا را برمی‌گرداند
 * (null یعنی موفق و خود فراخواننده پنجره را می‌بندد).
 */
@Composable
private fun PinDialog(
    title: String,
    message: String,
    askConfirm: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String) -> String?
) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = message, style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = pin,
                    onValueChange = { value -> pin = value.take(PinHasher.MAX_LENGTH); errorText = null },
                    label = { Text("پین") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                if (askConfirm) {
                    OutlinedTextField(
                        value = confirm,
                        onValueChange = { value -> confirm = value.take(PinHasher.MAX_LENGTH); errorText = null },
                        label = { Text("تکرار پین") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                val shown = errorText
                if (shown != null) {
                    Text(text = shown, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val latin = PersianDigits.toLatin(pin.trim())
                if (!PinHasher.isValidPin(latin)) {
                    errorText = "پین باید ۴ تا ۸ رقم باشد."
                } else if (askConfirm && latin != PersianDigits.toLatin(confirm.trim())) {
                    errorText = "دو پین یکسان نیستند."
                } else {
                    errorText = onSubmit(latin)
                }
            }) { Text("تأیید") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
