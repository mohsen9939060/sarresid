package ir.sarresid.app.core

import ir.sarresid.app.data.Direction
import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueStatus
import ir.sarresid.app.data.DueType
import ir.sarresid.app.data.Recurrence
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarTest {

    private fun day(jy: Int, jm: Int, jd: Int) = JalaliCalendar.toEpochDay(JalaliDate(jy, jm, jd))

    private fun due(
        id: Long = 1,
        epoch: Long,
        recurrence: Recurrence = Recurrence.NONE,
        type: DueType = DueType.RECURRING,
        total: Int = 0,
        paid: Int = 0,
        every: Int = 0,
        amount: Long = 100L,
        direction: Direction = Direction.PAY,
        status: DueStatus = DueStatus.ACTIVE
    ) = DueEntity(
        id = id, title = "d$id", type = type, amountRial = amount, dueEpochDay = epoch,
        recurrence = recurrence, installmentTotal = total, installmentPaid = paid,
        recurrenceEveryDays = every, direction = direction, status = status
    )

    // ---------- MonthGrid ----------

    @Test
    fun gridForAzar1405() {
        val g = CalendarGrid.build(1405, 9)
        assertEquals(day(1405, 9, 1), g.firstEpochDay)
        assertEquals(30, g.length)
        assertEquals(1, g.firstWeekday) // ۱ آذر ۱۴۰۵ = یکشنبه
        assertEquals(5, g.rows)
        assertEquals(day(1405, 9, 30), g.lastEpochDay)
        assertNull(g.dayAt(0, 0))
        assertEquals(1, g.dayAt(0, 1))
        assertEquals(6, g.dayAt(0, 6)) // جمعه‌ی هفته‌ی اول
        assertEquals(7, g.dayAt(1, 0)) // شنبه‌ی هفته‌ی دوم
        assertEquals(30, g.dayAt(4, 2))
        assertNull(g.dayAt(4, 3))
        assertEquals(day(1405, 9, 16), g.epochOf(16))
    }

    @Test
    fun gridCoversEveryDayExactlyOnce() {
        for (m in 1..12) {
            val g = CalendarGrid.build(1403, m)
            val seen = ArrayList<Int>()
            for (r in 0 until g.rows) for (c in 0 until 7) g.dayAt(r, c)?.let { seen.add(it) }
            assertEquals((1..g.length).toList(), seen)
        }
    }

    @Test
    fun gridWeekdayMatchesEpoch() {
        for (m in 1..12) {
            val g = CalendarGrid.build(1405, m)
            assertEquals(JalaliCalendar.dayOfWeek(g.firstEpochDay), g.firstWeekday)
        }
        assertEquals(30, CalendarGrid.build(1403, 12).length)
        assertEquals(29, CalendarGrid.build(1404, 12).length)
    }

    @Test
    fun shiftMonths() {
        assertEquals(1406 to 1, CalendarGrid.shift(1405, 12, 1))
        assertEquals(1404 to 12, CalendarGrid.shift(1405, 1, -1))
        assertEquals(1405 to 10, CalendarGrid.shift(1405, 9, 1))
        assertNull(CalendarGrid.shift(JalaliCalendar.MIN_YEAR, 1, -1))
        assertNull(CalendarGrid.shift(JalaliCalendar.MAX_YEAR, 12, 1))
    }

    // ---------- DueOccurrences ----------

    @Test
    fun monthlyProjectsEveryMonth() {
        val d = due(epoch = day(1405, 9, 16), recurrence = Recurrence.MONTHLY)
        val list = DueOccurrences.inRange(d, day(1405, 9, 1), day(1405, 11, 30))
        assertEquals(listOf(day(1405, 9, 16), day(1405, 10, 16), day(1405, 11, 16)), list)
    }

    @Test
    fun rangeBeforeStartIsEmptyAndPastStartsAreSkipped() {
        val d = due(epoch = day(1405, 9, 16), recurrence = Recurrence.MONTHLY)
        assertTrue(DueOccurrences.inRange(d, day(1405, 8, 1), day(1405, 8, 30)).isEmpty())
        val overdue = due(epoch = day(1405, 1, 1), recurrence = Recurrence.MONTHLY)
        assertEquals(listOf(day(1405, 9, 1)), DueOccurrences.inRange(overdue, day(1405, 9, 1), day(1405, 9, 30)))
    }

    @Test
    fun weeklyAndCustomDays() {
        val w = due(epoch = day(1405, 9, 16), recurrence = Recurrence.WEEKLY)
        assertEquals(
            listOf(day(1405, 9, 16), day(1405, 9, 23), day(1405, 9, 30)),
            DueOccurrences.inRange(w, day(1405, 9, 1), day(1405, 9, 30))
        )
        val c = due(epoch = day(1405, 9, 1), recurrence = Recurrence.CUSTOM_DAYS, every = 10)
        assertEquals(
            listOf(day(1405, 9, 1), day(1405, 9, 11), day(1405, 9, 21)),
            DueOccurrences.inRange(c, day(1405, 9, 1), day(1405, 9, 30))
        )
        // تعداد روز نامعتبر → فقط نوبت فعلی
        val bad = due(epoch = day(1405, 9, 1), recurrence = Recurrence.CUSTOM_DAYS, every = 0)
        assertEquals(1, DueOccurrences.inRange(bad, day(1405, 9, 1), day(1405, 12, 29)).size)
    }

    @Test
    fun oneOffAndPaidAndYearly() {
        val once = due(epoch = day(1405, 9, 16))
        assertEquals(1, DueOccurrences.inRange(once, day(1405, 1, 1), day(1406, 12, 29)).size)
        val paid = due(epoch = day(1405, 9, 16), recurrence = Recurrence.MONTHLY, status = DueStatus.PAID)
        assertTrue(DueOccurrences.inRange(paid, day(1405, 1, 1), day(1406, 12, 29)).isEmpty())
        val yearly = due(epoch = day(1405, 9, 16), recurrence = Recurrence.YEARLY)
        assertEquals(listOf(day(1405, 9, 16), day(1406, 9, 16)), DueOccurrences.inRange(yearly, day(1405, 1, 1), day(1406, 12, 29)))
    }

    @Test
    fun installmentsStopAfterRemainingCount() {
        val d = due(epoch = day(1405, 9, 16), type = DueType.INSTALLMENT, total = 4, paid = 2)
        val list = DueOccurrences.inRange(d, day(1405, 9, 1), day(1406, 6, 31))
        assertEquals(listOf(day(1405, 9, 16), day(1405, 10, 16)), list)
        val last = due(epoch = day(1405, 9, 16), type = DueType.INSTALLMENT, total = 4, paid = 3)
        assertEquals(1, DueOccurrences.inRange(last, day(1405, 9, 1), day(1406, 6, 31)).size)
    }

    @Test
    fun farPastWeeklyStillTerminates() {
        val d = due(epoch = day(1400, 1, 1), recurrence = Recurrence.WEEKLY)
        // بیش از ۴۰۰ گام تا بازه فاصله دارد؛ مهم این است که متوقف می‌شود و کرش نمی‌کند.
        val list = DueOccurrences.inRange(d, day(1405, 9, 1), day(1405, 9, 30))
        assertTrue(list.size <= 5)
    }

    // ---------- entriesByDay و جمع‌ها ----------

    @Test
    fun entriesByDayMarksProjected() {
        val monthly = due(id = 1, epoch = day(1405, 9, 16), recurrence = Recurrence.MONTHLY)
        val weekly = due(id = 2, epoch = day(1405, 9, 16), recurrence = Recurrence.WEEKLY)
        val map = CalendarGrid.entriesByDay(listOf(monthly, weekly), CalendarGrid.build(1405, 9))
        val d16 = map[day(1405, 9, 16)]!!
        assertEquals(listOf(1L, 2L), d16.map { it.due.id })
        assertFalse(d16.any { it.projected })
        val d23 = map[day(1405, 9, 23)]!!
        assertEquals(1, d23.size)
        assertTrue(d23[0].projected)
        assertNull(map[day(1405, 9, 17)])
    }

    @Test
    fun dayTotalsSplitDirections() {
        val e1 = DayEntry(due(id = 1, epoch = 0, amount = 300), 0, false)
        val e2 = DayEntry(due(id = 2, epoch = 0, amount = 50, direction = Direction.RECEIVE), 0, false)
        assertEquals(300L, CalendarGrid.payableTotal(listOf(e1, e2)))
        assertEquals(50L, CalendarGrid.receivableTotal(listOf(e1, e2)))
    }

    @Test
    fun summaryIncludesProjectedOccurrences() {
        val today = day(1405, 9, 16)
        val monthly = due(id = 1, epoch = day(1405, 9, 20), recurrence = Recurrence.MONTHLY, amount = 100)
        val weekly = due(id = 2, epoch = today, recurrence = Recurrence.WEEKLY, amount = 10)
        val t = DueSummary.totals(listOf(monthly, weekly), today)
        assertEquals(100L + 10L, t.weekRial)                 // ۲۰ آذر و ۱۶ آذر (۲۳ آذر خارج از هفته)
        assertEquals(100L + 30L, t.thisMonthRial)            // ۲۰ آذر + (۱۶، ۲۳، ۳۰ آذر)
        assertEquals(100L + 40L, t.nextMonthRial)            // ۲۰ دی + (۷، ۱۴، ۲۱، ۲۸ دی)
        assertEquals(0L, t.overdueRial)
    }

    @Test
    fun summaryInstallmentsLimitedToRemaining() {
        val today = day(1405, 9, 16)
        val inst = due(epoch = day(1405, 9, 20), type = DueType.INSTALLMENT, total = 2, paid = 1, amount = 100)
        val t = DueSummary.totals(listOf(inst), today)
        assertEquals(100L, t.thisMonthRial)
        assertEquals(0L, t.nextMonthRial) // فقط یک قسط مانده
    }
}
