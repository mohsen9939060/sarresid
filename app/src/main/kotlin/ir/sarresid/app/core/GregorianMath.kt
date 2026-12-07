package ir.sarresid.app.core

/**
 * محاسبه‌ی «شماره‌ی روز» (epoch day: روز ۰ = ۱ ژانویه‌ی ۱۹۷۰) بدون java.time.
 * دلیل: minSdk ما ۲۴ است و java.time بدون desugaring از API 26 به بعد هست.
 * الگوریتم: Howard Hinnant (civil_from_days / days_from_civil).
 */
object GregorianMath {

    fun toEpochDay(year: Int, month: Int, day: Int): Long {
        require(month in 1..12) { "ماه میلادی نامعتبر: $month" }
        val y = if (month <= 2) year - 1 else year
        val era = Math.floorDiv(y, 400)
        val yoe = y - era * 400
        val mp = (month + 9) % 12 // مارس = ۰
        val doy = (153 * mp + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era.toLong() * 146097L + doe - 719468L
    }

    /** خروجی: سال، ماه، روز میلادی. */
    fun fromEpochDay(epochDay: Long): Triple<Int, Int, Int> {
        val z = epochDay + 719468L
        val era = Math.floorDiv(z, 146097L)
        val doe = (z - era * 146097L).toInt()
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val d = doy - (153 * mp + 2) / 5 + 1
        val m = if (mp < 10) mp + 3 else mp - 9
        val y = (yoe + era * 400).toInt() + if (m <= 2) 1 else 0
        return Triple(y, m, d)
    }
}
