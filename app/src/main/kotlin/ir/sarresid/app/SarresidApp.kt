package ir.sarresid.app

import android.app.Application
import ir.sarresid.app.data.AppDatabase
import ir.sarresid.app.data.DueRepository
import ir.sarresid.app.data.SettingsStore

/** DI دستی: وابستگی‌های مشترک اپ اینجا ساخته می‌شوند (بدون Hilt). */
class SarresidApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.get(this) }
    val repository: DueRepository by lazy { DueRepository(database.dueDao()) }
    val settings: SettingsStore by lazy { SettingsStore(this) }
}
