package ir.sarresid.app.core

import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueStatus
import ir.sarresid.app.data.DueType
import ir.sarresid.app.data.Recurrence

/**
 * نوبت‌های یک سررسید در یک بازه، شامل نوبت‌های «پیش‌بینی‌شده»ی بعدی.
 * در دیتابیس فقط نوبت فعلی ذخیره می‌شود؛ نوبت‌های بعدی از قاعده‌ی تکرار حساب می‌شوند.
 */
object DueOccurrences {

    private const val MAX_STEPS = 400

    /**
     * تاریخ‌های سررسید در بازه‌ی [from, to] (هر دو سر شامل). نوبت فعلی هم اگر در بازه باشد می‌آید.
     * قسط فقط به‌اندازه‌ی اقساط باقی‌مانده نوبت دارد؛ سررسید بدون تکرار فقط همان یک نوبت را.
     */
    fun inRange(due: DueEntity, from: Long, to: Long): List<Long> {
        if (due.status != DueStatus.ACTIVE) return emptyList()
        val isInstallment = due.type == DueType.INSTALLMENT && due.installmentTotal > 0
        val maxCount = if (isInstallment) (due.installmentTotal - due.installmentPaid).coerceAtLeast(0) else Int.MAX_VALUE
        val recurrence = if (due.type == DueType.INSTALLMENT) Recurrence.MONTHLY else due.recurrence

        val result = ArrayList<Long>()
        var current = due.dueEpochDay
        var count = 0
        var steps = 0
        while (count < maxCount && current <= to && steps < MAX_STEPS) {
            if (current >= from) result.add(current)
            count += 1
            steps += 1
            current = DueLogic.nextDueEpochDay(current, recurrence, due.recurrenceEveryDays) ?: break
        }
        return result
    }
}
