package ir.sarresid.app

import android.app.Application
import ir.sarresid.app.alerts.AlertEngine
import ir.sarresid.app.alerts.AlertWork
import ir.sarresid.app.alerts.NotificationHelper
import ir.sarresid.app.data.AppDatabase
import ir.sarresid.app.data.DueRepository
import ir.sarresid.app.data.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** DI دستی: وابستگی‌های مشترک اپ اینجا ساخته می‌شوند (بدون Hilt). */
class SarresidApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.get(this) }
    val repository: DueRepository by lazy { DueRepository(database.dueDao()) }
    val settings: SettingsStore by lazy { SettingsStore(this) }
    val alertEngine: AlertEngine by lazy { AlertEngine(this, repository, settings) }

    /** محدوده‌ی کارهای پس‌زمینه‌ی اپ (مثل بازسازی هشدارها)؛ به عمر پردازش وابسته است. */
    val appScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannel(this)
        AlertWork.ensure(this)
        refreshAlerts(catchUp = true)
    }

    /** هشدارها را از نو برنامه‌ریزی می‌کند؛ بعد از هر تغییر سررسیدها یا تنظیمات صدا زده می‌شود. */
    fun refreshAlerts(catchUp: Boolean = false) {
        appScope.launch { alertEngine.run(catchUp = catchUp) }
    }
}
