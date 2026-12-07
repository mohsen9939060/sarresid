package ir.sarresid.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyFormatTest {

    private val sep = MoneyFormat.THOUSANDS_SEPARATOR

    @Test
    fun formatToman() {
        assertEquals("۱${sep}۲۵۰${sep}۰۰۰ تومان", MoneyFormat.format(12_500_000L, MoneyUnit.TOMAN))
        assertEquals("۰ تومان", MoneyFormat.format(0L, MoneyUnit.TOMAN))
        assertEquals("۹۹۹", MoneyFormat.format(9_990L, MoneyUnit.TOMAN, withUnit = false))
        assertEquals("۱${sep}۰۰۰", MoneyFormat.format(10_000L, MoneyUnit.TOMAN, withUnit = false))
    }

    @Test
    fun formatRial() {
        assertEquals("۱${sep}۲۳۴${sep}۵۶۷ ریال", MoneyFormat.format(1_234_567L, MoneyUnit.RIAL))
        assertEquals("۱۲۳ ریال", MoneyFormat.format(123L, MoneyUnit.RIAL))
    }

    @Test
    fun formatRoundsDownBelowOneToman() {
        assertEquals("۱ تومان", MoneyFormat.format(19L, MoneyUnit.TOMAN))
    }

    @Test
    fun formatNegative() {
        assertEquals("\u2212۱۰۰ تومان", MoneyFormat.format(-1_000L, MoneyUnit.TOMAN))
    }

    @Test
    fun parsePersianAndLatin() {
        assertEquals(12_500_000L, MoneyFormat.parseToRial("۱٬۲۵۰٬۰۰۰", MoneyUnit.TOMAN))
        assertEquals(12_500_000L, MoneyFormat.parseToRial("1,250,000", MoneyUnit.TOMAN))
        assertEquals(12_500_000L, MoneyFormat.parseToRial("۱،۲۵۰،۰۰۰", MoneyUnit.TOMAN))
        assertEquals(12_500_000L, MoneyFormat.parseToRial("12500000", MoneyUnit.RIAL))
        assertEquals(0L, MoneyFormat.parseToRial("0", MoneyUnit.TOMAN))
    }

    @Test
    fun parseRejectsBadInput() {
        assertNull(MoneyFormat.parseToRial("", MoneyUnit.TOMAN))
        assertNull(MoneyFormat.parseToRial("   ", MoneyUnit.TOMAN))
        assertNull(MoneyFormat.parseToRial("12a", MoneyUnit.TOMAN))
        assertNull(MoneyFormat.parseToRial("-5", MoneyUnit.TOMAN))
        assertNull(MoneyFormat.parseToRial("1.5", MoneyUnit.TOMAN))
        assertNull(MoneyFormat.parseToRial("9".repeat(19), MoneyUnit.TOMAN))
        // ضرب در ۱۰ از حد Long بیشتر می‌شود
        assertNull(MoneyFormat.parseToRial("999999999999999999", MoneyUnit.TOMAN))
    }

    @Test
    fun digitsRoundTrip() {
        assertEquals("۰۱۲۳۴۵۶۷۸۹", PersianDigits.toPersian("0123456789"))
        assertEquals("0123456789", PersianDigits.toLatin("۰۱۲۳۴۵۶۷۸۹"))
        assertEquals("0123456789", PersianDigits.toLatin("٠١٢٣٤٥٦٧٨٩"))
        assertEquals("abc ۱", PersianDigits.toPersian("abc 1"))
    }

    @Test
    fun todayEpochDayUsesTimezone() {
        // ۲۰۲۶-۱۲-۰۷ ساعت ۲۱:۰۰ UTC = ۲۰۲۶-۱۲-۰۸ ساعت ۰۰:۳۰ به وقت تهران (UTC+3:30)
        val utc = 20794L * 86_400_000L + 21 * 3_600_000L
        assertEquals(20794L, Clock.todayEpochDay(utc, 0))
        assertEquals(20795L, Clock.todayEpochDay(utc, 3 * 3_600_000 + 30 * 60_000))
    }
}
