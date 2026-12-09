package ir.sarresid.app.core

import ir.sarresid.app.data.Direction
import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueStatus
import ir.sarresid.app.data.DueType
import ir.sarresid.app.data.Recurrence
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DueLogicTest {

    private fun day(jy: Int, jm: Int, jd: Int) = JalaliCalendar.toEpochDay(JalaliDate(jy, jm, jd))

    private fun due(
        type: DueType = DueType.RECURRING,
        recurrence: Recurrence = Recurrence.MONTHLY,
        epoch: Long = day(1405, 9, 16),
        total: Int = 0,
        paid: Int = 0,
        every: Int = 0,
        amount: Long = 1_000_000L
    ) = DueEntity(
        id = 1, title = "t", type = type, amountRial = amount, dueEpochDay = epoch,
        installmentTotal = total, installmentPaid = paid,
        recurrence = recurrence, recurrenceEveryDays = every
    )

    @Test
    fun nextDates() {
        val start = day(1405, 6, 31)
        assertEquals(start + 7, DueLogic.nextDueEpochDay(start, Recurrence.WEEKLY, 0))
        assertEquals(day(1405, 7, 30), DueLogic.nextDueEpochDay(start, Recurrence.MONTHLY, 0))
        assertEquals(day(1406, 6, 31), DueLogic.nextDueEpochDay(start, Recurrence.YEARLY, 0))
        assertEquals(start + 45, DueLogic.nextDueEpochDay(start, Recurrence.CUSTOM_DAYS, 45))
        assertNull(DueLogic.nextDueEpochDay(start, Recurrence.CUSTOM_DAYS, 0))
        assertNull(DueLogic.nextDueEpochDay(start, Recurrence.NONE, 0))
    }

    @Test
    fun markPaidRecurringMovesToNextAndStaysActive() {
        val result = DueLogic.markPaid(due(), 5000L)
        assertEquals(DueStatus.ACTIVE, result.status)
        assertEquals(day(1405, 10, 16), result.dueEpochDay)
        assertEquals(5000L, result.paidAtMillis)
    }

    @Test
    fun markPaidOneOffFinishes() {
        val result = DueLogic.markPaid(due(type = DueType.CHECK, recurrence = Recurrence.NONE), 7L)
        assertEquals(DueStatus.PAID, result.status)
        assertEquals(7L, result.paidAtMillis)
    }

    @Test
    fun markPaidInstallmentCountsAndFinishes() {
        val first = DueLogic.markPaid(due(type = DueType.INSTALLMENT, total = 3, paid = 0), 1L)
        assertEquals(1, first.installmentPaid)
        assertEquals(DueStatus.ACTIVE, first.status)
        assertEquals(day(1405, 10, 16), first.dueEpochDay)

        val last = DueLogic.markPaid(first.copy(installmentPaid = 2), 2L)
        assertEquals(3, last.installmentPaid)
        assertEquals(DueStatus.PAID, last.status)
    }

    @Test
    fun remainingInstallments() {
        val d = due(type = DueType.INSTALLMENT, total = 4, paid = 1, amount = 2_000_000L)
        assertEquals(6_000_000L, DueLogic.remainingInstallmentsRial(d))
        assertEquals(0L, DueLogic.remainingInstallmentsRial(due()))
        assertEquals(0L, DueLogic.remainingInstallmentsRial(d.copy(status = DueStatus.PAID)))
    }

    @Test
    fun markPaidNearCalendarEndDoesNotCrash() {
        // سال ۱۵۰۰ + ۱۲ ماه از بازه‌ی پشتیبانی‌شده بیرون می‌زند؛ باید تقریب بدهد نه کرش.
        val result = DueLogic.markPaid(due(recurrence = Recurrence.YEARLY, epoch = day(1500, 12, 20)), 1L)
        assertEquals(day(1500, 12, 20) + 360L, result.dueEpochDay)
    }
}
