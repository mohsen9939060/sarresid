package ir.sarresid.app.alerts

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import ir.sarresid.app.SarresidApp
import ir.sarresid.app.core.AlertPlanner
import ir.sarresid.app.core.DueLogic
import kotlinx.coroutines.launch
import java.util.TimeZone

object AlertActions {
    const val ACTION_MARK_PAID = "ir.sarresid.app.action.MARK_PAID"
    const val ACTION_SNOOZE = "ir.sarresid.app.action.SNOOZE"
    const val EXTRA_DUE_ID = "due_id"
    const val EXTRA_NOTIFICATION_ID = "notification_id"
}

/** دکمه‌های روی اعلان: «پرداخت شد / دریافت شد» و «یک روز بعد». */
class AlertActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val dueId = intent.getLongExtra(AlertActions.EXTRA_DUE_ID, -1L)
        if (dueId < 0L) return
        val notificationId = intent.getIntExtra(AlertActions.EXTRA_NOTIFICATION_ID, -1)
        val action = intent.action
        val app = context.applicationContext as SarresidApp
        val pending = goAsync()
        app.appScope.launch {
            try {
                val now = System.currentTimeMillis()
                when (action) {
                    AlertActions.ACTION_MARK_PAID -> {
                        val due = app.repository.getById(dueId)
                        if (due != null) {
                            app.repository.update(DueLogic.markPaid(due, now))
                        }
                        app.settings.clearSnooze(dueId)
                    }
                    AlertActions.ACTION_SNOOZE -> {
                        val tz = TimeZone.getDefault().getOffset(now)
                        val (hour, minute) = app.settings.getAlertTime()
                        app.settings.setSnooze(dueId, AlertPlanner.snoozeTriggerMillis(now, tz, hour, minute))
                    }
                }
                if (notificationId >= 0) {
                    NotificationManagerCompat.from(context).cancel(notificationId)
                }
                app.alertEngine.run(catchUp = false)
            } finally {
                pending.finish()
            }
        }
    }
}
