package ir.sarresid.app.core

import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueStatus
import ir.sarresid.app.data.Direction

/** جمع‌های صفحه‌ی اصلی؛ همه ریال و فقط «پرداختنی»های فعال. */
data class DueTotals(
    val weekRial: Long,
    val thisMonthRial: Long,
    val nextMonthRial: Long,
    val overdueRial: Long,
    val overdueCount: Int
)

object DueSummary {

    /**
     * هفته یعنی از امروز تا شش روز بعد (هفت روز). ماه، ماه جلالیِ امروز و ماه بعد است.
     * نوبت‌های پیش‌بینی‌شده‌ی تکراری‌ها و اقساط هم شمرده می‌شوند؛ «عقب‌افتاده» فقط نوبت ثبت‌شده است.
     */
    fun totals(dues: List<DueEntity>, todayEpochDay: Long): DueTotals {
        val payable = dues.filter { it.status == DueStatus.ACTIVE && it.direction == Direction.PAY }

        val today = JalaliCalendar.fromEpochDay(todayEpochDay)
        val thisMonth = monthRange(today.year, today.month)
        val next = JalaliCalendar.addMonths(JalaliDate(today.year, today.month, 1), 1)
        val nextMonth = monthRange(next.year, next.month)
        val week = todayEpochDay..(todayEpochDay + 6L)

        var weekSum = 0L
        var monthSum = 0L
        var nextSum = 0L
        var overdueSum = 0L
        var overdueCount = 0
        for (due in payable) {
            if (due.dueEpochDay < todayEpochDay) {
                overdueSum += due.amountRial
                overdueCount += 1
            }
            // نوبت‌های پیش‌بینی‌شده‌ی بعدی (تکراری‌ها و اقساط) هم در جمع هفته و ماه می‌آیند.
            weekSum += due.amountRial * DueOccurrences.inRange(due, week.first, week.last).size
            monthSum += due.amountRial * DueOccurrences.inRange(due, thisMonth.first, thisMonth.last).size
            nextSum += due.amountRial * DueOccurrences.inRange(due, nextMonth.first, nextMonth.last).size
        }
        return DueTotals(weekSum, monthSum, nextSum, overdueSum, overdueCount)
    }

    private fun monthRange(year: Int, month: Int): LongRange {
        val first = JalaliCalendar.toEpochDay(JalaliDate(year, month, 1))
        return first..(first + JalaliCalendar.monthLength(year, month) - 1L)
    }

    /** سررسیدها را به ترتیب فوریت دسته‌بندی می‌کند؛ دسته‌ی خالی نمی‌آید و داخل هر دسته به ترتیب تاریخ است. */
    fun groupByUrgency(dues: List<DueEntity>, todayEpochDay: Long): List<Pair<Urgency, List<DueEntity>>> {
        val sorted = dues.sortedWith(compareBy({ it.dueEpochDay }, { it.id }))
        return Urgency.values().mapNotNull { urgency ->
            val items = sorted.filter {
                DueTiming.urgency(DueTiming.daysUntil(it.dueEpochDay, todayEpochDay)) == urgency
            }
            if (items.isEmpty()) null else urgency to items
        }
    }
}
