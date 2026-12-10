package ir.sarresid.app.core

import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueStatus

enum class AlertKind { EARLY, DUE_DAY, SNOOZE }

/** یک هشدار برنامه‌ریزی‌شده برای یک سررسید. */
data class PlannedAlert(
    val dueId: Long,
    val dueEpochDay: Long,
    val kind: AlertKind,
    val triggerAtMillis: Long
) {
    /**
     * کلید یکتا برای جلوگیری از ارسال دوباره‌ی یک هشدار. تاریخ سررسید داخل کلید است،
     * پس وقتی سررسید با «پرداخت شد» جلو می‌رود هشدارهای نوبت تازه از نو ساخته می‌شوند.
     */
    val key: String
        get() = if (kind == AlertKind.SNOOZE) "${dueId}_${dueEpochDay}_SNOOZE_$triggerAtMillis" else "${dueId}_${dueEpochDay}_${kind.name}"
}

data class AlertDecision(
    /** باید همین الان اعلان شوند. */
    val deliver: List<PlannedAlert>,
    /** گذشته‌اند ولی اعلان نمی‌شوند (قدیمی یا حالت بی‌صدا)؛ فقط «انجام‌شده» ثبت می‌شوند. */
    val markOnly: List<PlannedAlert>,
    /** زمان نزدیک‌ترین هشدار آینده یا null. */
    val nextTriggerMillis: Long?,
    val nextDueId: Long?
)

object AlertPlanner {

    /** مقدار «بدون هشدار» در فیلد remindDaysBefore. */
    const val NO_REMINDER = -1

    /** هشدارِ گذشته‌تر از این مدت دیگر اعلان نمی‌شود (مثلاً وقتی گوشی چند روز خاموش بوده). */
    const val GRACE_MILLIS = 36L * 3_600_000L

    private const val DAY_MILLIS = 86_400_000L
    private const val HOUR_MILLIS = 3_600_000L
    private const val MINUTE_MILLIS = 60_000L

    /** لحظه‌ی (میلی‌ثانیه‌ی UTC) ساعت [hour]:[minute] به وقت محلی در روز [epochDay]. */
    fun triggerMillis(epochDay: Long, hour: Int, minute: Int, tzOffsetMillis: Int): Long =
        epochDay * DAY_MILLIS + hour * HOUR_MILLIS + minute * MINUTE_MILLIS - tzOffsetMillis

    /**
     * زمان «یک روز بعد یادآوری کن»: فردا (به وقت محلی) در همان ساعت پیش‌فرض هشدارها.
     */
    fun snoozeTriggerMillis(nowMillis: Long, tzOffsetMillis: Int, hour: Int, minute: Int): Long {
        val localDay = Math.floorDiv(nowMillis + tzOffsetMillis, DAY_MILLIS)
        return triggerMillis(localDay + 1L, hour, minute, tzOffsetMillis)
    }

    /**
     * همه‌ی هشدارهای سررسیدهای فعال، مرتب بر اساس زمان:
     * - روز سررسید (همیشه)، به‌جز وقتی remindDaysBefore = «بدون هشدار».
     * - هشدار زودهنگام N روز قبل (اگر N > 0).
     * - «یک روز بعد یادآوری کن» از [snoozes] (شناسه‌ی سررسید ← زمان).
     */
    fun plan(
        dues: List<DueEntity>,
        hour: Int,
        minute: Int,
        tzOffsetMillis: Int,
        snoozes: Map<Long, Long> = emptyMap()
    ): List<PlannedAlert> {
        val result = ArrayList<PlannedAlert>()
        for (due in dues) {
            if (due.status != DueStatus.ACTIVE || due.remindDaysBefore < 0) continue
            result.add(
                PlannedAlert(due.id, due.dueEpochDay, AlertKind.DUE_DAY, triggerMillis(due.dueEpochDay, hour, minute, tzOffsetMillis))
            )
            if (due.remindDaysBefore > 0) {
                val earlyDay = due.dueEpochDay - due.remindDaysBefore
                result.add(
                    PlannedAlert(due.id, due.dueEpochDay, AlertKind.EARLY, triggerMillis(earlyDay, hour, minute, tzOffsetMillis))
                )
            }
            val snooze = snoozes[due.id]
            if (snooze != null) {
                result.add(PlannedAlert(due.id, due.dueEpochDay, AlertKind.SNOOZE, snooze))
            }
        }
        return result.sortedWith(compareBy({ it.triggerAtMillis }, { it.dueId }))
    }

    /**
     * تصمیم برای «همین الان»: کدام هشدار اعلان شود، کدام فقط ثبت شود و هشدار بعدی کی است.
     * [catchUp] = false یعنی تغییر دستی کاربر در اپ بوده و هشدارهای گذشته نباید یک‌باره ظاهر شوند.
     */
    fun decide(
        plan: List<PlannedAlert>,
        delivered: Set<String>,
        nowMillis: Long,
        catchUp: Boolean
    ): AlertDecision {
        val deliver = ArrayList<PlannedAlert>()
        val markOnly = ArrayList<PlannedAlert>()
        var next: PlannedAlert? = null
        for (alert in plan) {
            if (alert.key in delivered) continue
            if (alert.triggerAtMillis <= nowMillis) {
                val fresh = alert.triggerAtMillis > nowMillis - GRACE_MILLIS
                if (fresh && catchUp) deliver.add(alert) else markOnly.add(alert)
            } else {
                val current = next
                if (current == null || alert.triggerAtMillis < current.triggerAtMillis) next = alert
            }
        }
        return AlertDecision(deliver, markOnly, next?.triggerAtMillis, next?.dueId)
    }

    /** از مجموعه‌ی «انجام‌شده‌ها» کلیدهایی را که دیگر در برنامه نیستند (حذف یا جلوافتاده) پاک می‌کند. */
    fun pruneDelivered(delivered: Set<String>, plan: List<PlannedAlert>): Set<String> {
        val keys = plan.map { it.key }.toSet()
        return delivered.filter { it in keys }.toSet()
    }
}
