package ir.sarresid.app.core

import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueStatus
import ir.sarresid.app.data.DueType
import ir.sarresid.app.data.Recurrence

/** قواعد «پرداخت شد» و تاریخ بعدی. */
object DueLogic {

    /** تاریخ سررسید بعدی؛ برای «بدون تکرار» یا تعداد روز نامعتبر null است. */
    fun nextDueEpochDay(current: Long, recurrence: Recurrence, everyDays: Int): Long? = when (recurrence) {
        Recurrence.NONE -> null
        Recurrence.WEEKLY -> current + 7L
        Recurrence.MONTHLY -> addJalaliMonths(current, 1)
        Recurrence.YEARLY -> addJalaliMonths(current, 12)
        Recurrence.CUSTOM_DAYS -> if (everyDays > 0) current + everyDays.toLong() else null
    }

    /**
     * نتیجه‌ی زدن «پرداخت شد»:
     * - قسط: یکی به پرداخت‌شده‌ها اضافه می‌شود و تاریخ یک ماه جلو می‌رود؛ آخرین قسط سررسید را تمام می‌کند.
     * - تکراری: تاریخ به نوبت بعد می‌رود و فعال می‌ماند.
     * - بدون تکرار (مثل چک): وضعیت «پرداخت‌شده» می‌شود.
     */
    fun markPaid(due: DueEntity, nowMillis: Long): DueEntity {
        if (due.type == DueType.INSTALLMENT && due.installmentTotal > 0) {
            val paid = (due.installmentPaid + 1).coerceAtMost(due.installmentTotal)
            return if (paid >= due.installmentTotal) {
                due.copy(installmentPaid = paid, status = DueStatus.PAID, paidAtMillis = nowMillis)
            } else {
                due.copy(
                    installmentPaid = paid,
                    dueEpochDay = addJalaliMonths(due.dueEpochDay, 1),
                    paidAtMillis = nowMillis
                )
            }
        }
        val next = nextDueEpochDay(due.dueEpochDay, due.recurrence, due.recurrenceEveryDays)
        return if (next != null) {
            due.copy(dueEpochDay = next, paidAtMillis = nowMillis)
        } else {
            due.copy(status = DueStatus.PAID, paidAtMillis = nowMillis)
        }
    }

    /** بدهی باقی‌مانده‌ی یک قسط (ریال)؛ برای سایر انواع صفر. */
    fun remainingInstallmentsRial(due: DueEntity): Long =
        if (due.type == DueType.INSTALLMENT && due.status == DueStatus.ACTIVE) {
            (due.installmentTotal - due.installmentPaid).coerceAtLeast(0).toLong() * due.amountRial
        } else {
            0L
        }

    private fun addJalaliMonths(epochDay: Long, months: Int): Long = try {
        val date = JalaliCalendar.fromEpochDay(epochDay)
        JalaliCalendar.toEpochDay(JalaliCalendar.addMonths(date, months))
    } catch (e: IllegalArgumentException) {
        // خارج از بازه‌ی تقویم پشتیبانی‌شده؛ تقریب ساده به‌جای کرش.
        epochDay + 30L * months
    }
}
