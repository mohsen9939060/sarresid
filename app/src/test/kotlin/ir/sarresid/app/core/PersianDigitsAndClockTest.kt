package ir.sarresid.app.core

import org.junit.Assert.assertEquals
import org.junit.Test

class PersianDigitsAndClockTest {

    @Test
    fun toPersian() {
        assertEquals("۰۱۲۳۴۵۶۷۸۹", PersianDigits.toPersian("0123456789"))
        assertEquals("سال ۱۴۰۵ abc", PersianDigits.toPersian("سال 1405 abc"))
    }

    @Test
    fun toLatin() {
        assertEquals("0123456789", PersianDigits.toLatin("۰۱۲۳۴۵۶۷۸۹"))
        assertEquals("0123456789", PersianDigits.toLatin("٠١٢٣٤٥٦٧٨٩"))
        assertEquals("a1b", PersianDigits.toLatin("a۱b"))
    }

    @Test
    fun todayEpochDayUsesOffset() {
        val noonUtc = 20794L * 86_400_000L + 12L * 3_600_000L
        // ۱۲:۰۰ UTC در تهران (+۳:۳۰) همان روز است
        assertEquals(20794L, Clock.todayEpochDay(noonUtc, 12_600_000))
        // ۲۱:۰۰ UTC در تهران ۰۰:۳۰ روز بعد است
        val nightUtc = 20794L * 86_400_000L + 21L * 3_600_000L
        assertEquals(20795L, Clock.todayEpochDay(nightUtc, 12_600_000))
        // قبل از ۱۹۷۰ هم درست کار می‌کند
        assertEquals(-1L, Clock.todayEpochDay(-1L, 0))
    }
}
