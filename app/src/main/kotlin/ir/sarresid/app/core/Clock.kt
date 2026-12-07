package ir.sarresid.app.core

import java.util.TimeZone

object Clock {
    private const val DAY_MILLIS = 86_400_000L

    /** شماره‌ی روز «امروز» به وقت محلی گوشی. پارامترها فقط برای تست‌اند. */
    fun todayEpochDay(
        nowMillis: Long = System.currentTimeMillis(),
        tzOffsetMillis: Int = TimeZone.getDefault().getOffset(nowMillis)
    ): Long = Math.floorDiv(nowMillis + tzOffsetMillis, DAY_MILLIS)
}
