package ir.sarresid.app.alerts

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ir.sarresid.app.SarresidApp
import kotlinx.coroutines.launch

/** وقتی آلارم نزدیک‌ترین هشدار زنگ می‌زند، اعلان‌ها را می‌فرستد و آلارم بعدی را می‌گذارد. */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as SarresidApp
        val pending = goAsync()
        app.appScope.launch {
            try {
                app.alertEngine.run(catchUp = true)
            } finally {
                pending.finish()
            }
        }
    }
}
