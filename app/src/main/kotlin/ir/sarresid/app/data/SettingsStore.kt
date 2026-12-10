package ir.sarresid.app.data

import android.content.Context
import ir.sarresid.app.core.MoneyUnit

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
        const val KEY_UNIT = "money_unit"
        const val KEY_ALERT_HOUR = "alert_hour"
        const val KEY_ALERT_MINUTE = "alert_minute"
        const val KEY_DELIVERED = "alerts_delivered"
        const val KEY_SNOOZES = "alerts_snoozes"
    }
}
