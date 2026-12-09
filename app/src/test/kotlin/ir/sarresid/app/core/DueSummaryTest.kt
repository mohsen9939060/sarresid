package ir.sarresid.app.core

import ir.sarresid.app.data.Direction
import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueStatus
import ir.sarresid.app.data.DueType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DueSummaryTest {

    private fun day(jy: Int, jm: Int, jd: Int) = JalaliCalendar.toEpochDay(JalaliDate(jy, jm, jd))

    // امروز: ۱۶ آذر ۱۴۰۵ (آذر ۳۰ روز دارد؛ ماه بعد دی)
    private val today = day(1405, 9, 16)

    private fun due(id: Long, epoch: Long, amount: Long, direction: Direction = Direction.PAY, status: DueStatus = DueStatus.ACTIVE) =
        DueEntity(id = id, title = "d$id", type = DueType.RECURRING, amountRial = amount, dueEpochDay = epoch, direction = direction, status = status)

    @Test
    fun totalsSplitCorrectly() {
        val dues = listOf(
            due(1, today - 3, 100),                    // عقب‌افتاده، ماه جاری
            due(2, today, 200),                        // امروز
            due(3, today + 6, 400),                    // آخر هفته (روز هفتم)
            due(4, today + 7, 800),                    // هفته‌ی بعد ولی هنوز آذر: ۲۳ آذر
            due(5, day(1405, 9, 30), 1_600),           // آخر آذر
            due(6, day(1405, 10, 1), 3_200),           // دی
            due(7, day(1405, 11, 1), 6_400),           // بهمن (نه ماه جاری نه بعد)
            due(8, today + 1, 12_800, Direction.RECEIVE), // دریافتی: حساب نمی‌شود
            due(9, today + 1, 25_600, status = DueStatus.PAID) // پرداخت‌شده: حساب نمی‌شود
        )
        val t = DueSummary.totals(dues, today)
        assertEquals(200L + 400L, t.weekRial)
        assertEquals(100L + 200L + 400L + 800L + 1_600L, t.thisMonthRial)
        assertEquals(3_200L, t.nextMonthRial)
        assertEquals(100L, t.overdueRial)
        assertEquals(1, t.overdueCount)
    }

    @Test
    fun emptyTotals() {
        val t = DueSummary.totals(emptyList(), today)
        assertEquals(0L, t.weekRial + t.thisMonthRial + t.nextMonthRial + t.overdueRial)
    }

    @Test
    fun yearBoundaryNextMonth() {
        // ۲۰ اسفند ۱۴۰۵؛ ماه بعد فروردین ۱۴۰۶
        val esfand = day(1405, 12, 20)
        val t = DueSummary.totals(listOf(due(1, day(1406, 1, 5), 500)), esfand)
        assertEquals(500L, t.nextMonthRial)
    }

    @Test
    fun groupingOrderAndEmptyGroupsSkipped() {
        val dues = listOf(
            due(1, today + 20, 1),
            due(2, today - 1, 1),
            due(3, today + 2, 1),
            due(4, today, 1),
            due(5, today + 5, 1),
            due(6, today + 2, 1)
        )
        val groups = DueSummary.groupByUrgency(dues, today)
        assertEquals(
            listOf(Urgency.OVERDUE, Urgency.TODAY, Urgency.SOON, Urgency.THIS_WEEK, Urgency.LATER),
            groups.map { it.first }
        )
        assertEquals(listOf(3L, 6L), groups[2].second.map { it.id })
        assertTrue(DueSummary.groupByUrgency(emptyList(), today).isEmpty())
        assertEquals(listOf(Urgency.TODAY), DueSummary.groupByUrgency(listOf(due(1, today, 1)), today).map { it.first })
    }

    @Test
    fun urgencyThresholds() {
        assertEquals(Urgency.OVERDUE, DueTiming.urgency(-1))
        assertEquals(Urgency.TODAY, DueTiming.urgency(0))
        assertEquals(Urgency.SOON, DueTiming.urgency(1))
        assertEquals(Urgency.SOON, DueTiming.urgency(3))
        assertEquals(Urgency.THIS_WEEK, DueTiming.urgency(4))
        assertEquals(Urgency.THIS_WEEK, DueTiming.urgency(7))
        assertEquals(Urgency.LATER, DueTiming.urgency(8))
    }

    @Test
    fun relativeTexts() {
        assertEquals("امروز", DueTiming.relativeText(0))
        assertEquals("فردا", DueTiming.relativeText(1))
        assertEquals("دیروز", DueTiming.relativeText(-1))
        assertEquals("۳ روز دیگر", DueTiming.relativeText(3))
        assertEquals("۱۲ روز گذشته", DueTiming.relativeText(-12))
        assertEquals(5L, DueTiming.daysUntil(today + 5, today))
    }
}
