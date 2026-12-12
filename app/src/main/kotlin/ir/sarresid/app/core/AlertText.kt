package ir.sarresid.app.core

import ir.sarresid.app.data.Direction
import ir.sarresid.app.data.DueEntity

/** متن اعلان‌ها و نمایش زمان هشدار. */
object AlertText {

    private const val DAY_MILLIS = 86_400_000L

    /** عنوان و متن اعلان؛ [todayEpochDay] روزِ لحظه‌ی ارسال است. */
    fun build(
        due: DueEntity,
        kind: AlertKind,
        todayEpochDay: Long,
        unit: MoneyUnit,
        hideAmounts: Boolean = false
    ): Pair<String, String> {
        val days = DueTiming.daysUntil(due.dueEpochDay, todayEpochDay)
        val receive = due.direction == Direction.RECEIVE
        val when_ = when {
            days == 0L -> if (receive) "امروز موعد دریافت است" else "امروز سررسید است"
            days == 1L -> "فردا"
            days > 1L -> DueTiming.relativeText(days)
            days == -1L -> "از سررسید یک روز گذشته"
            else -> "از سررسید " + PersianDigits.toPersian((-days).toString()) + " روز گذشته"
        }
        val prefix = if (kind == AlertKind.SNOOZE) "یادآوری دوباره · " else ""
        val amount = if (hideAmounts) "" else MoneyFormat.format(due.amountRial, unit) + " · "
        val body = prefix + when_ + " · " + amount + JalaliCalendar.fromEpochDay(due.dueEpochDay).formatLong()
        return due.title to body
    }

    /** مثل «۰۹:۰۰». */
    fun formatTime(hour: Int, minute: Int): String =
        PersianDigits.toPersian("%02d:%02d".format(java.util.Locale.ROOT, hour, minute))

    /** مثل «دوشنبه ۱۶ آذر ۱۴۰۵ · ساعت ۰۹:۰۰» برای لحظه‌ی [millis]. */
    fun formatTrigger(millis: Long, tzOffsetMillis: Int): String {
        val local = millis + tzOffsetMillis
        val epochDay = Math.floorDiv(local, DAY_MILLIS)
        val minutesOfDay = (Math.floorMod(local, DAY_MILLIS) / 60_000L).toInt()
        val date = JalaliCalendar.fromEpochDay(epochDay)
        val weekday = JalaliCalendar.weekdayName(JalaliCalendar.dayOfWeek(epochDay))
        return weekday + " " + date.formatLong() + " · ساعت " + formatTime(minutesOfDay / 60, minutesOfDay % 60)
    }
}
