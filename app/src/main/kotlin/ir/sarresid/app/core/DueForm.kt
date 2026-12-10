package ir.sarresid.app.core

import ir.sarresid.app.data.Direction
import ir.sarresid.app.data.DueCategory
import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueStatus
import ir.sarresid.app.data.DueType
import ir.sarresid.app.data.Recurrence

/** وضعیت فرم افزودن/ویرایش. فیلدهای عددی به‌صورت متن‌اند تا کاربر آزادانه (فارسی یا لاتین) بنویسد. */
data class DueFormState(
    val id: Long = 0L,
    val title: String = "",
    val type: DueType = DueType.RECURRING,
    val direction: Direction = Direction.PAY,
    val amountText: String = "",
    val unit: MoneyUnit = MoneyUnit.TOMAN,
    val dueEpochDay: Long = 0L,
    val category: DueCategory = DueCategory.OTHER,
    val note: String = "",
    val checkNumber: String = "",
    val bankName: String = "",
    val accountOwner: String = "",
    val installmentTotalText: String = "",
    val installmentPaidText: String = "0",
    val recurrence: Recurrence = Recurrence.MONTHLY,
    val recurrenceEveryDaysText: String = "",
    val remindDaysBefore: Int = 1,
    val status: DueStatus = DueStatus.ACTIVE,
    val createdAtMillis: Long = 0L,
    val paidAtMillis: Long = 0L,
    /** بعد از اولین زدن «ذخیره» خطاها نشان داده می‌شوند. */
    val attempted: Boolean = false
)

enum class FormError {
    TITLE_EMPTY,
    AMOUNT_INVALID,
    INSTALLMENT_TOTAL_INVALID,
    INSTALLMENT_PAID_INVALID,
    EVERY_DAYS_INVALID
}

object DueFormLogic {

    const val MAX_TITLE = 60
    const val MAX_INSTALLMENTS = 600
    const val MAX_EVERY_DAYS = 3650
    const val MAX_REMIND_DAYS = 14

    /** remindDaysBefore = -1 یعنی «بدون هشدار». */
    const val NO_REMINDER = -1

    fun newForm(todayEpochDay: Long, unit: MoneyUnit): DueFormState =
        DueFormState(dueEpochDay = todayEpochDay, unit = unit)

    /** فرم ویرایش؛ اگر ریالِ ذخیره‌شده به تومان رند نیست، واحد ریال انتخاب می‌شود تا چیزی گرد نشود. */
    fun fromEntity(due: DueEntity, preferredUnit: MoneyUnit): DueFormState {
        val unit = if (due.amountRial % MoneyUnit.TOMAN.rialPerUnit != 0L) MoneyUnit.RIAL else preferredUnit
        return DueFormState(
            id = due.id,
            title = due.title,
            type = due.type,
            direction = due.direction,
            amountText = MoneyFormat.format(due.amountRial, unit, withUnit = false),
            unit = unit,
            dueEpochDay = due.dueEpochDay,
            category = due.category,
            note = due.note,
            checkNumber = due.checkNumber,
            bankName = due.bankName,
            accountOwner = due.accountOwner,
            installmentTotalText = if (due.installmentTotal > 0) PersianDigits.toPersian(due.installmentTotal.toString()) else "",
            installmentPaidText = PersianDigits.toPersian(due.installmentPaid.toString()),
            recurrence = due.recurrence,
            recurrenceEveryDaysText = if (due.recurrenceEveryDays > 0) PersianDigits.toPersian(due.recurrenceEveryDays.toString()) else "",
            remindDaysBefore = due.remindDaysBefore,
            status = due.status,
            createdAtMillis = due.createdAtMillis,
            paidAtMillis = due.paidAtMillis
        )
    }

    /** با عوض شدن نوع، تکرار و دسته به پیش‌فرض آن نوع می‌روند. */
    fun changeType(state: DueFormState, type: DueType): DueFormState = state.copy(
        type = type,
        direction = if (type == DueType.CHECK) state.direction else Direction.PAY,
        recurrence = if (type == DueType.CHECK) Recurrence.NONE else Recurrence.MONTHLY,
        category = when (type) {
            DueType.CHECK -> DueCategory.CHECK
            DueType.INSTALLMENT -> DueCategory.LOAN
            DueType.SUBSCRIPTION -> DueCategory.SUBSCRIPTION
            DueType.RECURRING -> DueCategory.OTHER
        }
    )

    fun applyTemplate(state: DueFormState, template: DueTemplate): DueFormState = state.copy(
        title = template.title,
        type = template.type,
        category = template.category,
        direction = template.direction,
        recurrence = template.recurrence,
        installmentTotalText = if (template.installmentTotal > 0) PersianDigits.toPersian(template.installmentTotal.toString()) else "",
        installmentPaidText = "۰",
        remindDaysBefore = template.remindDaysBefore
    )

    fun validate(state: DueFormState): List<FormError> {
        val errors = ArrayList<FormError>()
        if (state.title.trim().isEmpty()) errors.add(FormError.TITLE_EMPTY)

        val amount = MoneyFormat.parseToRial(state.amountText, state.unit)
        if (amount == null || amount <= 0L) errors.add(FormError.AMOUNT_INVALID)

        if (state.type == DueType.INSTALLMENT) {
            val total = parseInt(state.installmentTotalText)
            val totalOk = total != null && total in 1..MAX_INSTALLMENTS
            if (!totalOk) errors.add(FormError.INSTALLMENT_TOTAL_INVALID)
            val paid = parseInt(state.installmentPaidText)
            val paidOk = paid != null && paid >= 0 && (!totalOk || paid < total!!)
            if (!paidOk) errors.add(FormError.INSTALLMENT_PAID_INVALID)
        }

        val repeats = state.type == DueType.RECURRING || state.type == DueType.SUBSCRIPTION
        if (repeats && state.recurrence == Recurrence.CUSTOM_DAYS) {
            val days = parseInt(state.recurrenceEveryDaysText)
            if (days == null || days !in 1..MAX_EVERY_DAYS) errors.add(FormError.EVERY_DAYS_INVALID)
        }
        return errors
    }

    /** موجودیت آماده‌ی ذخیره؛ اگر فرم نامعتبر باشد null. */
    fun toEntity(state: DueFormState, nowMillis: Long): DueEntity? {
        if (validate(state).isNotEmpty()) return null
        val amount = MoneyFormat.parseToRial(state.amountText, state.unit) ?: return null
        val isInstallment = state.type == DueType.INSTALLMENT
        val isCheck = state.type == DueType.CHECK
        val recurrence = when (state.type) {
            DueType.INSTALLMENT -> Recurrence.MONTHLY
            DueType.CHECK -> Recurrence.NONE
            else -> state.recurrence
        }
        val everyDays = if (recurrence == Recurrence.CUSTOM_DAYS) parseInt(state.recurrenceEveryDaysText) ?: 0 else 0
        return DueEntity(
            id = state.id,
            title = state.title.trim().take(MAX_TITLE),
            type = state.type,
            direction = if (isCheck) state.direction else Direction.PAY,
            amountRial = amount,
            dueEpochDay = state.dueEpochDay,
            category = state.category,
            note = state.note.trim(),
            checkNumber = if (isCheck) state.checkNumber.trim() else "",
            bankName = if (isCheck) state.bankName.trim() else "",
            accountOwner = if (isCheck) state.accountOwner.trim() else "",
            installmentTotal = if (isInstallment) parseInt(state.installmentTotalText) ?: 0 else 0,
            installmentPaid = if (isInstallment) parseInt(state.installmentPaidText) ?: 0 else 0,
            recurrence = recurrence,
            recurrenceEveryDays = everyDays,
            remindDaysBefore = state.remindDaysBefore.coerceIn(NO_REMINDER, MAX_REMIND_DAYS),
            status = state.status,
            createdAtMillis = if (state.createdAtMillis == 0L) nowMillis else state.createdAtMillis,
            paidAtMillis = state.paidAtMillis
        )
    }

    private fun parseInt(text: String): Int? {
        val cleaned = PersianDigits.toLatin(text).filter { !it.isWhitespace() && it != ',' && it != '\u066C' && it != '\u060C' }
        if (cleaned.isEmpty() || cleaned.length > 9) return null
        return cleaned.toIntOrNull()
    }
}
