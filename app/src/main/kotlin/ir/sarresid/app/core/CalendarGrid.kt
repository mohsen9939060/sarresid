package ir.sarresid.app.core

import ir.sarresid.app.data.Direction
import ir.sarresid.app.data.DueEntity

/** یک ماه جلالی برای رسم تقویم؛ ستون ۰ شنبه است. */
data class MonthGrid(
    val year: Int,
    val month: Int,
    val firstEpochDay: Long,
    val length: Int,
    val firstWeekday: Int
) {
    val rows: Int get() = (firstWeekday + length + 6) / 7
    val lastEpochDay: Long get() = firstEpochDay + length - 1L

    /** شماره‌ی روز ماه در خانه‌ی (سطر، ستون) یا null برای خانه‌ی خالی. */
    fun dayAt(row: Int, col: Int): Int? {
        val d = row * 7 + col - firstWeekday + 1
        return if (d in 1..length) d else null
    }

    fun epochOf(day: Int): Long = firstEpochDay + day - 1L
}

/** یک نوبت روی تقویم. [projected] یعنی نوبت پیش‌بینی‌شده (هنوز ثبت نشده). */
data class DayEntry(val due: DueEntity, val epochDay: Long, val projected: Boolean)

object CalendarGrid {

    fun build(year: Int, month: Int): MonthGrid {
        val first = JalaliCalendar.toEpochDay(JalaliDate(year, month, 1))
        return MonthGrid(
            year = year,
            month = month,
            firstEpochDay = first,
            length = JalaliCalendar.monthLength(year, month),
            firstWeekday = JalaliCalendar.dayOfWeek(first)
        )
    }

    /** ماه بعد/قبل؛ اگر از بازه‌ی پشتیبانی‌شده بیرون بزند null. */
    fun shift(year: Int, month: Int, delta: Int): Pair<Int, Int>? {
        val total = year * 12 + (month - 1) + delta
        val y = Math.floorDiv(total, 12)
        val m = Math.floorMod(total, 12) + 1
        return if (y in JalaliCalendar.MIN_YEAR..JalaliCalendar.MAX_YEAR) y to m else null
    }

    /** همه‌ی نوبت‌های سررسیدهای فعال در این ماه، به تفکیک روز و با ترتیب ثابت. */
    fun entriesByDay(dues: List<DueEntity>, grid: MonthGrid): Map<Long, List<DayEntry>> {
        val map = HashMap<Long, MutableList<DayEntry>>()
        for (due in dues) {
            for (epoch in DueOccurrences.inRange(due, grid.firstEpochDay, grid.lastEpochDay)) {
                map.getOrPut(epoch) { ArrayList() }.add(DayEntry(due, epoch, epoch != due.dueEpochDay))
            }
        }
        for (list in map.values) list.sortBy { it.due.id }
        return map
    }

    /** جمع مبلغ «پرداختنی»ها (ریال). */
    fun payableTotal(entries: List<DayEntry>): Long =
        entries.filter { it.due.direction == Direction.PAY }.sumOf { it.due.amountRial }

    /** جمع مبلغ «دریافتنی»ها (ریال). */
    fun receivableTotal(entries: List<DayEntry>): Long =
        entries.filter { it.due.direction == Direction.RECEIVE }.sumOf { it.due.amountRial }
}
