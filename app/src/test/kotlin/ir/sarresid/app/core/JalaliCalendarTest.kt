package ir.sarresid.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JalaliCalendarTest {

    private fun epoch(y: Int, m: Int, d: Int) = GregorianMath.toEpochDay(y, m, d)

    @Test
    fun gregorianEpochAnchors() {
        assertEquals(0L, epoch(1970, 1, 1))
        assertEquals(20533L, epoch(2026, 3, 21))
        assertEquals(20794L, epoch(2026, 12, 7))
        assertEquals(Triple(2026, 12, 7), GregorianMath.fromEpochDay(20794L))
        assertEquals(Triple(1969, 12, 31), GregorianMath.fromEpochDay(-1L))
    }

    @Test
    fun nowruzAnchors() {
        assertEquals(JalaliDate(1405, 1, 1), JalaliCalendar.fromEpochDay(epoch(2026, 3, 21)))
        assertEquals(JalaliDate(1404, 1, 1), JalaliCalendar.fromEpochDay(epoch(2025, 3, 21)))
        assertEquals(JalaliDate(1403, 1, 1), JalaliCalendar.fromEpochDay(epoch(2024, 3, 20)))
        assertEquals(epoch(2026, 3, 21), JalaliCalendar.toEpochDay(JalaliDate(1405, 1, 1)))
    }

    @Test
    fun knownDates() {
        assertEquals(JalaliDate(1405, 9, 16), JalaliCalendar.fromEpochDay(epoch(2026, 12, 7)))
        assertEquals(epoch(2026, 12, 7), JalaliCalendar.toEpochDay(JalaliDate(1405, 9, 16)))
        // آخرین روز سال کبیسه‌ی ۱۴۰۳
        assertEquals(epoch(2025, 3, 20), JalaliCalendar.toEpochDay(JalaliDate(1403, 12, 30)))
    }

    @Test
    fun leapYears() {
        for (y in listOf(1399, 1403, 1408, 1412, 1416)) assertTrue("$y", JalaliCalendar.isLeap(y))
        for (y in listOf(1400, 1401, 1402, 1404, 1405, 1406, 1407)) assertFalse("$y", JalaliCalendar.isLeap(y))
        assertEquals(30, JalaliCalendar.monthLength(1403, 12))
        assertEquals(29, JalaliCalendar.monthLength(1404, 12))
    }

    @Test
    fun monthLengths() {
        for (m in 1..6) assertEquals(31, JalaliCalendar.monthLength(1405, m))
        for (m in 7..11) assertEquals(30, JalaliCalendar.monthLength(1405, m))
    }

    @Test
    fun weekdays() {
        // ۱۶ آذر ۱۴۰۵ دوشنبه است (شنبه = ۰)
        assertEquals(2, JalaliCalendar.dayOfWeek(epoch(2026, 12, 7)))
        assertEquals("دوشنبه", JalaliCalendar.weekdayName(2))
        // ۱ ژانویه‌ی ۱۹۷۰ پنجشنبه
        assertEquals(5, JalaliCalendar.dayOfWeek(0L))
    }

    @Test
    fun roundTripEveryDay() {
        val start = JalaliCalendar.toEpochDay(JalaliDate(JalaliCalendar.MIN_YEAR, 1, 1))
        val end = JalaliCalendar.toEpochDay(JalaliDate(JalaliCalendar.MAX_YEAR, 12, 29))
        var previous = start - 1
        var day = start
        while (day <= end) {
            val j = JalaliCalendar.fromEpochDay(day)
            assertTrue("$j", JalaliCalendar.isValid(j.year, j.month, j.day))
            assertEquals(day, JalaliCalendar.toEpochDay(j))
            assertEquals(previous + 1, day)
            previous = day
            day += 1
        }
    }

    @Test
    fun addMonthsClampsDay() {
        // ۳۱ شهریور + ۱ ماه = ۳۰ مهر
        assertEquals(JalaliDate(1405, 7, 30), JalaliCalendar.addMonths(JalaliDate(1405, 6, 31), 1))
        // ۳۰ بهمن + ۱ ماه در سال غیرکبیسه = ۲۹ اسفند
        assertEquals(JalaliDate(1404, 12, 29), JalaliCalendar.addMonths(JalaliDate(1404, 11, 30), 1))
        // عبور از مرز سال و عدد منفی
        assertEquals(JalaliDate(1406, 1, 15), JalaliCalendar.addMonths(JalaliDate(1405, 12, 15), 1))
        assertEquals(JalaliDate(1404, 12, 15), JalaliCalendar.addMonths(JalaliDate(1405, 1, 15), -1))
    }

    @Test
    fun validation() {
        assertTrue(JalaliCalendar.isValid(1403, 12, 30))
        assertFalse(JalaliCalendar.isValid(1404, 12, 30))
        assertFalse(JalaliCalendar.isValid(1405, 7, 31))
        assertFalse(JalaliCalendar.isValid(1405, 13, 1))
        assertFalse(JalaliCalendar.isValid(1405, 1, 0))
    }

    @Test
    fun formatting() {
        val d = JalaliDate(1405, 9, 16)
        assertEquals("۱۴۰۵/۰۹/۱۶", d.formatShort())
        assertEquals("۱۶ آذر ۱۴۰۵", d.formatLong())
    }
}
