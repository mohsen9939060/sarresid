package ir.sarresid.app.alerts

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ir.sarresid.app.SarresidApp
import kotlinx.coroutines.launch

/**
 * بعد از ریبوت، به‌روزرسانی اپ و تغییر ساعت یا منطقه‌ی زمانی، آلارم‌ها از بین می‌روند یا غلط می‌شوند؛
 * اینجا دوباره ساخته می‌شوند.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as SarresidApp
        val pending = goAsync()
        app.appScope.launch {
            try {
                AlertWork.ensure(context)
                app.alertEngine.run(catchUp = true)
            } finally {
                pending.finish()
            }
        }
    }
}
