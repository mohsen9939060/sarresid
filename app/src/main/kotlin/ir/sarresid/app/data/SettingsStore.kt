package ir.sarresid.app.data

import android.content.Context
import ir.sarresid.app.core.LockPolicy
import ir.sarresid.app.core.MoneyUnit
import ir.sarresid.app.core.ThemeSpecs

/** تنظیمات ساده‌ی اپ و وضعیت هشدارها روی SharedPreferences (بدون وابستگی اضافه). */
class SettingsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("sarresid_settings", Context.MODE_PRIVATE)

    // ----- واحد مبلغ -----

    fun getUnit(): MoneyUnit {
        val name = prefs.getString(KEY_UNIT, null) ?: return MoneyUnit.TOMAN
        return MoneyUnit.values().firstOrNull { it.name == name } ?: MoneyUnit.TOMAN
    }

    fun setUnit(unit: MoneyUnit) {
        prefs.edit().putString(KEY_UNIT, unit.name).apply()
    }

    // ----- ظاهر و حریم خصوصی -----

    /** «auto» یا شناسه‌ی یکی از تم‌ها. */
    fun getThemeId(): String = prefs.getString(KEY_THEME, ThemeSpecs.AUTO) ?: ThemeSpecs.AUTO

    fun setThemeId(id: String) {
        prefs.edit().putString(KEY_THEME, id).apply()
    }

    fun getHideAmounts(): Boolean = prefs.getBoolean(KEY_HIDE_AMOUNTS, false)

    fun setHideAmounts(hide: Boolean) {
        prefs.edit().putBoolean(KEY_HIDE_AMOUNTS, hide).apply()
    }

    /** جلوگیری از اسکرین‌شات و نمایش محتوا در پیش‌نمایش برنامه‌های اخیر (FLAG_SECURE). */
    fun getBlockScreenshots(): Boolean = prefs.getBoolean(KEY_BLOCK_SHOTS, false)

    fun setBlockScreenshots(block: Boolean) {
        prefs.edit().putBoolean(KEY_BLOCK_SHOTS, block).apply()
    }

    // ----- قفل برنامه -----

    fun isLockEnabled(): Boolean = prefs.getBoolean(KEY_LOCK_ENABLED, false) && getPinHash().isNotEmpty()

    fun getPinHash(): String = prefs.getString(KEY_PIN_HASH, "") ?: ""

    fun getPinSalt(): String = prefs.getString(KEY_PIN_SALT, "") ?: ""

    fun getPinLength(): Int = prefs.getInt(KEY_PIN_LENGTH, 0)

    /** پین (فقط هش و نمک) را ذخیره و قفل را روشن می‌کند و شمارنده‌ی حدس‌های اشتباه را صفر می‌کند. */
    fun savePin(hashHex: String, saltHex: String, length: Int) {
        prefs.edit()
            .putString(KEY_PIN_HASH, hashHex)
            .putString(KEY_PIN_SALT, saltHex)
            .putInt(KEY_PIN_LENGTH, length)
            .putBoolean(KEY_LOCK_ENABLED, true)
            .putInt(KEY_FAILED_COUNT, 0)
            .putLong(KEY_LAST_FAIL, 0L)
            .apply()
    }

    fun clearPin() {
        prefs.edit()
            .remove(KEY_PIN_HASH)
            .remove(KEY_PIN_SALT)
            .remove(KEY_PIN_LENGTH)
            .putBoolean(KEY_LOCK_ENABLED, false)
            .putBoolean(KEY_BIOMETRIC, false)
            .putInt(KEY_FAILED_COUNT, 0)
            .putLong(KEY_LAST_FAIL, 0L)
            .apply()
    }

    fun isBiometricEnabled(): Boolean = prefs.getBoolean(KEY_BIOMETRIC, false)

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC, enabled).apply()
    }

    /** بعد از چند ثانیه دوری از برنامه قفل شود؛ ۰ یعنی فوری. */
    fun getLockTimeoutSeconds(): Int = prefs.getInt(KEY_LOCK_TIMEOUT, LockPolicy.DEFAULT_TIMEOUT_SECONDS)

    fun setLockTimeoutSeconds(seconds: Int) {
        prefs.edit().putInt(KEY_LOCK_TIMEOUT, seconds).apply()
    }

    fun getFailedPinCount(): Int = prefs.getInt(KEY_FAILED_COUNT, 0)

    fun getLastFailAtMillis(): Long = prefs.getLong(KEY_LAST_FAIL, 0L)

    fun recordFailedPin(nowMillis: Long) {
        prefs.edit()
            .putInt(KEY_FAILED_COUNT, getFailedPinCount() + 1)
            .putLong(KEY_LAST_FAIL, nowMillis)
            .apply()
    }

    fun resetFailedPins() {
        prefs.edit().putInt(KEY_FAILED_COUNT, 0).putLong(KEY_LAST_FAIL, 0L).apply()
    }

    // ----- ساعت پیش‌فرض هشدار -----

    /** ساعت و دقیقه‌ی ارسال هشدارها؛ پیش‌فرض ۰۹:۰۰. */
    fun getAlertTime(): Pair<Int, Int> {
        val hour = prefs.getInt(KEY_ALERT_HOUR, 9).coerceIn(0, 23)
        val minute = prefs.getInt(KEY_ALERT_MINUTE, 0).coerceIn(0, 59)
        return hour to minute
    }

    fun setAlertTime(hour: Int, minute: Int) {
        prefs.edit()
            .putInt(KEY_ALERT_HOUR, hour.coerceIn(0, 23))
            .putInt(KEY_ALERT_MINUTE, minute.coerceIn(0, 59))
            .apply()
    }

    // ----- هشدارهای ارسال‌شده (برای جلوگیری از تکرار) -----

    fun getDeliveredKeys(): Set<String> =
        prefs.getStringSet(KEY_DELIVERED, null)?.toSet() ?: emptySet()

    fun setDeliveredKeys(keys: Set<String>) {
        prefs.edit().putStringSet(KEY_DELIVERED, HashSet(keys)).apply()
    }

    // ----- «یک روز بعد یادآوری کن»: شناسه‌ی سررسید ← زمان -----

    fun getSnoozes(): Map<Long, Long> {
        val raw = prefs.getStringSet(KEY_SNOOZES, null) ?: return emptyMap()
        val result = HashMap<Long, Long>()
        for (entry in raw) {
            val parts = entry.split(":")
            if (parts.size != 2) continue
            val id = parts[0].toLongOrNull() ?: continue
            val at = parts[1].toLongOrNull() ?: continue
            result[id] = at
        }
        return result
    }

    fun setSnooze(dueId: Long, triggerAtMillis: Long) {
        val next = HashSet<String>()
        for ((id, at) in getSnoozes()) {
            if (id != dueId) next.add("$id:$at")
        }
        next.add("$dueId:$triggerAtMillis")
        prefs.edit().putStringSet(KEY_SNOOZES, next).apply()
    }

    fun clearSnooze(dueId: Long) {
        val next = HashSet<String>()
        for ((id, at) in getSnoozes()) {
            if (id != dueId) next.add("$id:$at")
        }
        prefs.edit().putStringSet(KEY_SNOOZES, next).apply()
    }

    private companion object {
        const val KEY_THEME = "theme_id"
        const val KEY_HIDE_AMOUNTS = "hide_amounts"
        const val KEY_BLOCK_SHOTS = "block_screenshots"
        const val KEY_LOCK_ENABLED = "lock_enabled"
        const val KEY_PIN_HASH = "pin_hash"
        const val KEY_PIN_SALT = "pin_salt"
        const val KEY_PIN_LENGTH = "pin_length"
        const val KEY_BIOMETRIC = "biometric_enabled"
        const val KEY_LOCK_TIMEOUT = "lock_timeout_seconds"
        const val KEY_FAILED_COUNT = "pin_failed_count"
        const val KEY_LAST_FAIL = "pin_last_fail"
        const val KEY_UNIT = "money_unit"
        const val KEY_ALERT_HOUR = "alert_hour"
        const val KEY_ALERT_MINUTE = "alert_minute"
        const val KEY_DELIVERED = "alerts_delivered"
        const val KEY_SNOOZES = "alerts_snoozes"
    }
}
