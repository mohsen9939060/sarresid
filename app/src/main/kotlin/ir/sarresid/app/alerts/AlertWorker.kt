package ir.sarresid.app.alerts

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import ir.sarresid.app.SarresidApp
import java.util.concurrent.TimeUnit

/** تور ایمنی: اگر سازنده‌ی گوشی آلارم را کشته باشد، هر چند ساعت یک بار هشدارها را دوباره بررسی می‌کند. */
class AlertWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as SarresidApp
        app.alertEngine.run(catchUp = true)
        return Result.success()
    }
}

object AlertWork {
    private const val UNIQUE_NAME = "alerts_periodic"

    fun ensure(context: Context) {
        val request = PeriodicWorkRequestBuilder<AlertWorker>(6, TimeUnit.HOURS).build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(UNIQUE_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }
}
