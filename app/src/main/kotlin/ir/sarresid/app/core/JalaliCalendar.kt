package ir.sarresid.app.core

/** یک تاریخ جلالی. ماه ۱..۱۲ و روز ۱..۳۱. */
data class JalaliDate(val year: Int, val month: Int, val day: Int) {

    /** مثل ۱۴۰۵/۰۹/۱۶ با ارقام فارسی. */
    fun formatShort(): String =
        PersianDigits.toPersian(
            "%04d/%02d/%02d".format(java.util.Locale.ROOT, year, month, day)
        )

    /** مثل «۱۶ آذر ۱۴۰۵» با ارقام فارسی. */
    fun formatLong(): String =
        PersianDigits.toPersian("$day ${JalaliCalendar.monthName(month)} $year")
}

/**
 * تقویم جلالی (هجری شمسی) بر پایه‌ی الگوریتم حسابی ۳۳ ساله (jalaali-js).
 * با محاسبه‌ی نجومی برای سال‌های ۱۳۰۰ تا ۱۵۰۲ یکی است و همین بازه تست شده است.
 * روز با «epoch day» (روز ۰ = ۱ ژانویه‌ی ۱۹۷۰ میلادی) ذخیره می‌شود.
 */
object JalaliCalendar {

    const val MIN_YEAR = 1300
    const val MAX_YEAR = 1500

    private val BREAKS = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
        1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
    )

    private val MONTH_NAMES = arrayOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    // شنبه اولین روز هفته است. \u200c = نیم‌فاصله
    private val WEEKDAY_NAMES = arrayOf(
        "شنبه", "یکشنبه", "دوشنبه", "سه\u200cشنبه", "چهارشنبه", "پنجشنبه", "جمعه"
    )

    fun monthName(month: Int): String = MONTH_NAMES[month - 1]

    /** نام روز هفته؛ شاخص ۰ = شنبه تا ۶ = جمعه. */
    fun weekdayName(weekday: Int): String = WEEKDAY_NAMES[weekday]

    /** شاخص روز هفته: ۰ = شنبه ... ۶ = جمعه. (۱ ژانویه‌ی ۱۹۷۰ پنجشنبه بود.) */
    fun dayOfWeek(epochDay: Long): Int = Math.floorMod(epochDay + 5L, 7L).toInt()

    /** شماره‌ی روز ۱ فروردین سال [jy]. */
    private fun nowruzEpochDay(jy: Int): Long {
        require(jy >= BREAKS.first() && jy < BREAKS.last()) { "سال جلالی خارج از بازه: $jy" }
        val gy = jy + 621
        var leapJ = -14
        var jp = BREAKS[0]
        var jump = 0
        for (i in 1 until BREAKS.size) {
            val jm = BREAKS[i]
            jump = jm - jp
            if (jy < jm) break
            leapJ += (jump / 33) * 8 + (jump % 33) / 4
            jp = jm
        }
        val n = jy - jp
        leapJ += (n / 33) * 8 + (n % 33 + 3) / 4
        if (jump % 33 == 4 && jump - n == 4) leapJ += 1
        val leapG = gy / 4 - ((gy / 100 + 1) * 3) / 4 - 150
        val march = 20 + leapJ - leapG
        return GregorianMath.toEpochDay(gy, 3, march)
    }

    fun isLeap(year: Int): Boolean = nowruzEpochDay(year + 1) - nowruzEpochDay(year) == 366L

    fun monthLength(year: Int, month: Int): Int = when {
        month in 1..6 -> 31
        month in 7..11 -> 30
        month == 12 -> if (isLeap(year)) 30 else 29
        else -> throw IllegalArgumentException("ماه نامعتبر: $month")
    }

    fun isValid(year: Int, month: Int, day: Int): Boolean =
        year in MIN_YEAR..MAX_YEAR && month in 1..12 && day in 1..monthLength(year, month)

    private fun monthStartOffset(month: Int): Int =
        if (month <= 7) (month - 1) * 31 else 6 * 31 + (month - 7) * 30

    fun toEpochDay(date: JalaliDate): Long {
        require(isValid(date.year, date.month, date.day)) { "تاریخ جلالی نامعتبر: $date" }
        return nowruzEpochDay(date.year) + monthStartOffset(date.month) + (date.day - 1)
    }

    fun fromEpochDay(epochDay: Long): JalaliDate {
        val gy = GregorianMath.fromEpochDay(epochDay).first
        var jy = gy - 621
        if (epochDay < nowruzEpochDay(jy)) jy -= 1
        var k = (epochDay - nowruzEpochDay(jy)).toInt()
        var month = 1
        while (month < 12) {
            val len = monthLength(jy, month)
            if (k < len) break
            k -= len
            month += 1
        }
        return JalaliDate(jy, month, k + 1)
    }

    /** جمع ماه؛ اگر روز در ماه مقصد نباشد (مثل ۳۱ ام) به آخرین روز همان ماه می‌رود. */
    fun addMonths(date: JalaliDate, months: Int): JalaliDate {
        val total = date.year * 12 + (date.month - 1) + months
        val y = Math.floorDiv(total, 12)
        val m = Math.floorMod(total, 12) + 1
        val d = minOf(date.day, monthLength(y, m))
        return JalaliDate(y, m, d)
    }
}
