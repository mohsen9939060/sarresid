package ir.sarresid.app.alerts

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

/**
 * فقط «یک» آلارم برای نزدیک‌ترین هشدار می‌گذاریم. وقتی زنگ زد، موتور هشدارها اعلان‌ها را می‌فرستد
 * و آلارم بعدی را می‌گذارد. این‌طوری با ده‌ها سررسید هم به سقف تعداد آلارم نمی‌خوریم.
 */
object AlarmScheduler {

    private const val REQUEST_CODE = 4101
    const val ACTION_ALARM = "ir.sarresid.app.action.ALERT_ALARM"

    fun schedule(context: Context, triggerAtMillis: Long?) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = pendingIntent(context)
        manager.cancel(pending)
        if (triggerAtMillis == null) return

        val exactAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || manager.canScheduleExactAlarms()
        try {
            if (exactAllowed) {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
            } else {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
            }
        } catch (e: SecurityException) {
            // اجازه‌ی آلارم دقیق همین الان برداشته شده؛ به آلارم تقریبی برمی‌گردیم.
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
        }
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).setAction(ACTION_ALARM)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
