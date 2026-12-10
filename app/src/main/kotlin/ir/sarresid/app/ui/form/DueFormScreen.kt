package ir.sarresid.app.ui.form

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.sarresid.app.core.DueFormLogic
import ir.sarresid.app.core.DueFormState
import ir.sarresid.app.core.DueTemplate
import ir.sarresid.app.core.DueTemplates
import ir.sarresid.app.core.FormError
import ir.sarresid.app.core.JalaliCalendar
import ir.sarresid.app.core.MoneyFormat
import ir.sarresid.app.core.MoneyUnit
import ir.sarresid.app.core.PersianDigits
import ir.sarresid.app.data.Direction
import ir.sarresid.app.data.DueCategory
import ir.sarresid.app.data.DueType
import ir.sarresid.app.data.Recurrence
import ir.sarresid.app.ui.components.ChoiceChip
import ir.sarresid.app.ui.components.JalaliDatePickerDialog

@Composable
fun DueFormScreen(
    state: DueFormState,
    isEditing: Boolean,
    todayEpochDay: Long,
    onChange: ((DueFormState) -> DueFormState) -> Unit,
    onType: (DueType) -> Unit,
    onTemplate: (DueTemplate) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    onDelete: () -> Unit
) {
    val errors = if (state.attempted) DueFormLogic.validate(state) else emptyList()
    var showDatePicker by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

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
                text = if (isEditing) "ویرایش سررسید" else "افزودن سررسید",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            TextButton(onClick = onClose) { Text("بستن") }
        }

        if (!isEditing) {
            SectionLabel("قالب‌های آماده (اختیاری)")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (template in DueTemplates.all) {
                    ChoiceChip(label = template.labelFa, selected = false, onClick = { onTemplate(template) })
                }
            }
        }

        SectionLabel("نوع")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (type in DueType.values()) {
                ChoiceChip(label = type.labelFa, selected = state.type == type, onClick = { onType(type) })
            }
        }

        OutlinedTextField(
            value = state.title,
            onValueChange = { value -> onChange { it.copy(title = value.take(DueFormLogic.MAX_TITLE)) } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("عنوان") },
            singleLine = true,
            isError = FormError.TITLE_EMPTY in errors,
            supportingText = if (FormError.TITLE_EMPTY in errors) {
                { Text("یک عنوان بنویس، مثلاً «اجاره‌ی خانه».") }
            } else {
                null
            }
        )

        // ----- مبلغ -----
        OutlinedTextField(
            value = state.amountText,
            onValueChange = { value -> onChange { it.copy(amountText = value) } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("مبلغ (" + state.unit.labelFa + ")") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = FormError.AMOUNT_INVALID in errors,
            supportingText = {
                val parsed = MoneyFormat.parseToRial(state.amountText, state.unit)
                if (FormError.AMOUNT_INVALID in errors) {
                    Text("یک مبلغ بزرگ‌تر از صفر وارد کن.")
                } else if (parsed != null && parsed > 0L) {
                    Text(MoneyFormat.format(parsed, state.unit))
                }
            }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceChip(label = MoneyUnit.TOMAN.labelFa, selected = state.unit == MoneyUnit.TOMAN, onClick = { onChange { it.copy(unit = MoneyUnit.TOMAN) } })
            ChoiceChip(label = MoneyUnit.RIAL.labelFa, selected = state.unit == MoneyUnit.RIAL, onClick = { onChange { it.copy(unit = MoneyUnit.RIAL) } })
        }

        // ----- تاریخ -----
        SectionLabel("تاریخ سررسید")
        val date = JalaliCalendar.fromEpochDay(state.dueEpochDay)
        val weekday = JalaliCalendar.weekdayName(JalaliCalendar.dayOfWeek(state.dueEpochDay))
        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
        ) {
            Text(weekday + " " + date.formatLong())
        }

        // ----- بخش‌های مخصوص نوع -----
        when (state.type) {
            DueType.CHECK -> {
                SectionLabel("جهت چک")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (direction in Direction.values()) {
                        ChoiceChip(
                            label = direction.labelFa,
                            selected = state.direction == direction,
                            onClick = { onChange { it.copy(direction = direction) } }
                        )
                    }
                }
                OutlinedTextField(
                    value = state.checkNumber,
                    onValueChange = { value -> onChange { it.copy(checkNumber = value.take(30)) } },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("شماره‌ی چک (اختیاری)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = state.bankName,
                    onValueChange = { value -> onChange { it.copy(bankName = value.take(40)) } },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("بانک (اختیاری)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = state.accountOwner,
                    onValueChange = { value -> onChange { it.copy(accountOwner = value.take(60)) } },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("صاحب حساب (اختیاری)") },
                    singleLine = true
                )
            }
            DueType.INSTALLMENT -> {
                SectionLabel("اقساط")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = state.installmentTotalText,
                        onValueChange = { value -> onChange { it.copy(installmentTotalText = value.take(4)) } },
                        modifier = Modifier.weight(1f),
                        label = { Text("تعداد کل") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = FormError.INSTALLMENT_TOTAL_INVALID in errors,
                        supportingText = if (FormError.INSTALLMENT_TOTAL_INVALID in errors) {
                            { Text("بین ۱ تا ۶۰۰") }
                        } else {
                            null
                        }
                    )
                    OutlinedTextField(
                        value = state.installmentPaidText,
                        onValueChange = { value -> onChange { it.copy(installmentPaidText = value.take(4)) } },
                        modifier = Modifier.weight(1f),
                        label = { Text("پرداخت‌شده") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = FormError.INSTALLMENT_PAID_INVALID in errors,
                        supportingText = if (FormError.INSTALLMENT_PAID_INVALID in errors) {
                            { Text("کمتر از تعداد کل") }
                        } else {
                            null
                        }
                    )
                }
                Text(
                    text = "قسط‌ها هر ماه جلالی تکرار می‌شوند؛ با هر «پرداخت شد» تاریخ یک ماه جلو می‌رود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            DueType.RECURRING, DueType.SUBSCRIPTION -> {
                SectionLabel("تکرار")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (recurrence in Recurrence.values()) {
                        ChoiceChip(
                            label = recurrence.labelFa,
                            selected = state.recurrence == recurrence,
                            onClick = { onChange { it.copy(recurrence = recurrence) } }
                        )
                    }
                }
                if (state.recurrence == Recurrence.CUSTOM_DAYS) {
                    OutlinedTextField(
                        value = state.recurrenceEveryDaysText,
                        onValueChange = { value -> onChange { it.copy(recurrenceEveryDaysText = value.take(4)) } },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("هر چند روز یک‌بار") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = FormError.EVERY_DAYS_INVALID in errors,
                        supportingText = if (FormError.EVERY_DAYS_INVALID in errors) {
                            { Text("بین ۱ تا ۳۶۵۰ روز") }
                        } else {
                            null
                        }
                    )
                }
            }
        }

        // ----- دسته -----
        SectionLabel("دسته")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (category in DueCategory.values()) {
                ChoiceChip(
                    label = category.labelFa,
                    selected = state.category == category,
                    onClick = { onChange { it.copy(category = category) } }
                )
            }
        }

        // ----- یادآوری (فعلاً فقط ذخیره می‌شود) -----
        SectionLabel("یادآوری")
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { onChange { it.copy(remindDaysBefore = (it.remindDaysBefore - 1).coerceAtLeast(DueFormLogic.NO_REMINDER)) } },
                modifier = Modifier.size(48.dp),
                contentPadding = PaddingValues(0.dp)
            ) { Text("−") }
            Text(
                text = when {
                    state.remindDaysBefore < 0 -> "بدون هشدار"
                    state.remindDaysBefore == 0 -> "همان روز"
                    else -> PersianDigits.toPersian(state.remindDaysBefore.toString()) + " روز قبل"
                },
                style = MaterialTheme.typography.titleMedium
            )
            OutlinedButton(
                onClick = {
                    onChange { it.copy(remindDaysBefore = (it.remindDaysBefore + 1).coerceAtMost(DueFormLogic.MAX_REMIND_DAYS)) }
                },
                modifier = Modifier.size(48.dp),
                contentPadding = PaddingValues(0.dp)
            ) { Text("+") }
        }
        Text(
            text = "اعلان روز سررسید همیشه می‌آید؛ اگر عدد بزرگ‌تر از صفر باشد، یک اعلان هم همان‌قدر روز زودتر می‌آید. ساعت اعلان را در «هشدارها» تنظیم کن.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = state.note,
            onValueChange = { value -> onChange { it.copy(note = value.take(300)) } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("یادداشت (اختیاری)") },
            minLines = 2
        )

        Button(
            onClick = onSave,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
        ) {
            Text(if (isEditing) "ذخیره‌ی تغییرات" else "ذخیره")
        }
        if (isEditing) {
            OutlinedButton(
                onClick = { confirmDelete = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("حذف این سررسید")
            }
        }
        Spacer(modifier = Modifier.size(24.dp))
    }

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialEpochDay = state.dueEpochDay,
            todayEpochDay = todayEpochDay,
            onDismiss = { showDatePicker = false },
            onConfirm = { epochDay ->
                onChange { it.copy(dueEpochDay = epochDay) }
                showDatePicker = false
            }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("حذف سررسید") },
            text = { Text("«" + state.title + "» برای همیشه حذف شود؟") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete()
                }) { Text("حذف") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
