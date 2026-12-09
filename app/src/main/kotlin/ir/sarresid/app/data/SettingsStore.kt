package ir.sarresid.app.data

import android.content.Context
import ir.sarresid.app.core.MoneyUnit

/** تنظیمات ساده‌ی اپ روی SharedPreferences (بدون وابستگی اضافه). */
class SettingsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("sarresid_settings", Context.MODE_PRIVATE)

    fun getUnit(): MoneyUnit {
        val name = prefs.getString(KEY_UNIT, null) ?: return MoneyUnit.TOMAN
        return MoneyUnit.values().firstOrNull { it.name == name } ?: MoneyUnit.TOMAN
    }

    fun setUnit(unit: MoneyUnit) {
        prefs.edit().putString(KEY_UNIT, unit.name).apply()
    }

    private companion object {
        const val KEY_UNIT = "money_unit"
    }
}
