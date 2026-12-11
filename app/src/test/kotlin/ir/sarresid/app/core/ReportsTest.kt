package ir.sarresid.app.core

import ir.sarresid.app.data.Direction
import ir.sarresid.app.data.DueCategory
import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueStatus
import ir.sarresid.app.data.DueType
import ir.sarresid.app.data.Recurrence
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportsTest {

    private fun day(jy: Int, jm: Int, jd: Int) = JalaliCalendar.toEpochDay(JalaliDate(jy, jm, jd))

    private fun due(
        id: Long,
        epoch: Long,
        amount: Long,
        category: DueCategory = DueCategory.OTHER,
        recurrence: Recurrence = Recurrence.NONE,
        type: DueType = DueType.RECURRING,
        total: Int = 0,
        paid: Int = 0,
        direction: Direction = Direction.PAY,
        status: DueStatus = DueStatus.ACTIVE
    ) = DueEntity(
        id = id, title = "d$id", type = type, amountRial = amount, dueEpochDay = epoch, category = category,
        recurrence = recurrence, installmentTotal = total, installmentPaid = paid, direction = direction, status = status
    )

    // ---------- دسته‌ها ----------

    @Test
    fun breakdownGroupsAndSortsByAmount() {
        val dues = listOf(
            due(1, day(1405, 9, 5), 100, DueCategory.RENT),
            due(2, day(1405, 9, 20), 300, DueCategory.UTILITY),
            due(3, day(1405, 9, 21), 50, DueCategory.UTILITY),
            due(4, day(1405, 10, 1), 999, DueCategory.RENT)      // ماه دیگر
        )
        val slices = Reports.breakdown(dues, 1405, 9)
        assertEquals(listOf(DueCategory.UTILITY, DueCategory.RENT), slices.map { it.category })
        assertEquals(listOf(350L, 100L), slices.map { it.amountRial })
        assertEquals(listOf(2, 1), slices.map { it.count })
        assertEquals(450L, Reports.total(slices))
    }

    @Test
    fun breakdownIgnoresReceivablesAndPaid() {
        val dues = listOf(
            due(1, day(1405, 9, 5), 100, DueCategory.CHECK, direction = Direction.RECEIVE),
            due(2, day(1405, 9, 6), 200, DueCategory.RENT, status = DueStatus.PAID),
            due(3, day(1405, 9, 7), 300, DueCategory.LOAN)
        )
        assertEquals(listOf(DueCategory.LOAN), Reports.breakdown(dues, 1405, 9).map { it.category })
    }

    @Test
    fun breakdownIncludesProjectedMonthlyOccurrences() {
        val dues = listOf(due(1, day(1405, 9, 5), 100, DueCategory.RENT, Recurrence.MONTHLY))
        assertEquals(100L, Reports.total(Reports.breakdown(dues, 1405, 9)))
        assertEquals(100L, Reports.total(Reports.breakdown(dues, 1405, 12)))
        // ماه قبل از شروع چیزی ندارد
        assertTrue(Reports.breakdown(dues, 1405, 8).isEmpty())
    }

    @Test
    fun breakdownCountsWeeklyOccurrencesAndTieBreaks() {
        val weekly = due(1, day(1405, 9, 1), 10, DueCategory.SUBSCRIPTION, Recurrence.WEEKLY) // ۱، ۸، ۱۵، ۲۲، ۲۹
        val s = Reports.breakdown(listOf(weekly), 1405, 9).single()
        assertEquals(50L, s.amountRial)
        assertEquals(5, s.count)
        // مبلغ مساوی: ترتیب بر اساس ترتیب enum
        val tie = listOf(due(1, day(1405, 9, 1), 5, DueCategory.OTHER), due(2, day(1405, 9, 2), 5, DueCategory.RENT))
        assertEquals(listOf(DueCategory.RENT, DueCategory.OTHER), Reports.breakdown(tie, 1405, 9).map { it.category })
    }

    // ---------- پیش‌بینی ----------

    @Test
    fun forecastHasSixMonthsAcrossYearBoundary() {
        val dues = listOf(due(1, day(1405, 11, 10), 100, recurrence = Recurrence.MONTHLY))
        val f = Reports.forecast(dues, 1405, 11, 6)
        assertEquals(6, f.size)
        assertEquals(listOf(1405 to 11, 1405 to 12, 1406 to 1, 1406 to 2, 1406 to 3, 1406 to 4), f.map { it.year to it.month })
        assertEquals(List(6) { 100L }, f.map { it.amountRial })
        assertEquals(List(6) { 1 }, f.map { it.count })
    }

    @Test
    fun forecastStopsAtInstallmentEnd() {
        val inst = due(1, day(1405, 9, 15), 200, type = DueType.INSTALLMENT, total = 4, paid = 1)
        val f = Reports.forecast(listOf(inst), 1405, 9, 6)
        assertEquals(listOf(200L, 200L, 200L, 0L, 0L, 0L), f.map { it.amountRial })
    }

    @Test
    fun forecastStopsAtCalendarLimit() {
        val f = Reports.forecast(emptyList(), JalaliCalendar.MAX_YEAR, 11, 6)
        assertEquals(2, f.size)
    }

    // ---------- بدهی اقساط ----------

    @Test
    fun installmentDebtsAreSortedAndFiltered() {
        val dues = listOf(
            due(1, 0, 100, type = DueType.INSTALLMENT, total = 5, paid = 2),   // ۳ × ۱۰۰ = ۳۰۰
            due(2, 0, 1000, type = DueType.INSTALLMENT, total = 2, paid = 1),  // ۱ × ۱۰۰۰ = ۱۰۰۰
            due(3, 0, 50, type = DueType.INSTALLMENT, total = 3, paid = 3),    // تمام‌شده
            due(4, 0, 70, type = DueType.INSTALLMENT, total = 3, paid = 0, status = DueStatus.PAID),
            due(5, 0, 80)                                                       // قسط نیست
        )
        val debts = Reports.installmentDebts(dues)
        assertEquals(listOf(2L, 1L), debts.map { it.due.id })
        assertEquals(listOf(1, 3), debts.map { it.remainingCount })
        assertEquals(1300L, Reports.totalInstallmentDebt(dues))
        assertEquals(0L, Reports.totalInstallmentDebt(emptyList()))
    }

    @Test
    fun percentRounding() {
        assertEquals(0, Reports.percent(5, 0))
        assertEquals(33, Reports.percent(1, 3))
        assertEquals(67, Reports.percent(2, 3))
        assertEquals(100, Reports.percent(7, 7))
        assertEquals(50, Reports.percent(Long.MAX_VALUE / 2, Long.MAX_VALUE))
    }

    // ---------- مبلغ فشرده ----------

    @Test
    fun compactAmounts() {
        assertEquals("۰", MoneyFormat.compact(0, MoneyUnit.TOMAN))
        assertEquals("۹۹۹", MoneyFormat.compact(9_990, MoneyUnit.TOMAN))
        assertEquals("۱٫۵ هزار", MoneyFormat.compact(15_000, MoneyUnit.TOMAN))
        assertEquals("۵۰۰ هزار", MoneyFormat.compact(5_000_000, MoneyUnit.TOMAN))
        assertEquals("۱٫۲۵ میلیون", MoneyFormat.compact(12_500_000, MoneyUnit.TOMAN))
        assertEquals("۱۲٫۵ میلیون", MoneyFormat.compact(12_500_000, MoneyUnit.RIAL))
        assertEquals("۲٫۵ میلیارد", MoneyFormat.compact(25_000_000_000L, MoneyUnit.TOMAN))
        assertEquals("۱ میلیون", MoneyFormat.compact(9_999_990L, MoneyUnit.TOMAN))
        assertEquals("\u2212۱٫۵ هزار", MoneyFormat.compact(-15_000, MoneyUnit.TOMAN))
        assertEquals("۱ میلیارد", MoneyFormat.compact(9_999_999_990L, MoneyUnit.TOMAN))
    }
}
