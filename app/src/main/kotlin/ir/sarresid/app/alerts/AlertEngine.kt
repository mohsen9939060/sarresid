package ir.sarresid.app.alerts

import android.content.Context
import ir.sarresid.app.core.AlertKind
import ir.sarresid.app.core.AlertPlanner
import ir.sarresid.app.core.AlertText
import ir.sarresid.app.core.Clock
import ir.sarresid.app.core.PlannedAlert
import ir.sarresid.app.data.Direction
import ir.sarresid.app.data.DueRepository
import ir.sarresid.app.data.SettingsStore
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.TimeZone

/**
 * مغز هشدارها: سررسیدهای فعال را می‌خواند، برنامه می‌سازد، اعلان‌های موعد رسیده را می‌فرستد
 * و آلارم بعدی را می‌گذارد. از آلارم، WorkManager، ریبوت و خود اپ صدا زده می‌شود.
 */
class AlertEngine(
    private val context: Context,
    private val repository: DueRepository,
    private val settings: SettingsStore
) {
    private val mutex = Mutex()

    /**
     * [catchUp] = true: هشدارهای تازه‌ی از‌دست‌رفته (تا ۳۶ ساعت) هم اعلان می‌شوند (آلارم، ریبوت، WorkManager، شروع اپ).
     * [catchUp] = false: بعد از ویرایش دستیِ کاربر؛ هشدارهای گذشته فقط «انجام‌شده» ثبت می‌شوند.
     */
    suspend fun run(catchUp: Boolean = true, nowMillis: Long = System.currentTimeMillis()) {
        mutex.withLock {
            NotificationHelper.ensureChannel(context)

            val dues = repository.getActive()
            val tz = TimeZone.getDefault().getOffset(nowMillis)
            val (hour, minute) = settings.getAlertTime()
            val plan = AlertPlanner.plan(dues, hour, minute, tz, settings.getSnoozes())
            val delivered = settings.getDeliveredKeys()
            val decision = AlertPlanner.decide(plan, delivered, nowMillis, catchUp)

            // اگر اجازه‌ی اعلان نیست، هشدارها را «انجام‌شده» ثبت نمی‌کنیم تا بعد از دادن اجازه برسند.
            val posted = ArrayList<PlannedAlert>()
            if (NotificationHelper.canPost(context)) {
                val byId = dues.associateBy { it.id }
                val today = Clock.todayEpochDay(nowMillis, tz)
                val unit = settings.getUnit()
                for (alert in decision.deliver) {
                    val due = byId[alert.dueId] ?: continue
                    val (title, body) = AlertText.build(due, alert.kind, today, unit, settings.getHideAmounts())
                    NotificationHelper.post(
                        context,
                        notificationId(alert.dueId),
                        title,
                        body,
                        dueId = due.id,
                        receive = due.direction == Direction.RECEIVE
                    )
                    posted.add(alert)
                }
            }

            val handledKeys = (posted + decision.markOnly).map { it.key }
            settings.setDeliveredKeys(AlertPlanner.pruneDelivered(delivered + handledKeys, plan))
            for (alert in posted + decision.markOnly) {
                if (alert.kind == AlertKind.SNOOZE) settings.clearSnooze(alert.dueId)
            }

            AlarmScheduler.schedule(context, decision.nextTriggerMillis)
        }
    }

    private fun notificationId(dueId: Long): Int = notificationIdFor(dueId)

    companion object {
        /** شناسه‌ی اعلان هر سررسید؛ همان برای لغو اعلان بعد از زدن دکمه‌ها به کار می‌رود. */
        fun notificationIdFor(dueId: Long): Int = (dueId % 1_000_000L).toInt() + 1000
    }
}
