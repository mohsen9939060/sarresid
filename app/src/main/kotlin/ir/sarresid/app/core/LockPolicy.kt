package ir.sarresid.app.core

/** قواعد قفل برنامه: چه وقت قفل شود و بعد از پین اشتباه چقدر صبر کند. */
object LockPolicy {

    /** گزینه‌های «قفل شدن بعد از ...» به ثانیه؛ ۰ یعنی همان لحظه که از برنامه بیرون رفتی. */
    val TIMEOUT_OPTIONS_SECONDS: List<Int> = listOf(0, 30, 60, 300)
    const val DEFAULT_TIMEOUT_SECONDS = 30

    /** تعداد حدس بدون تأخیر. */
    const val FREE_ATTEMPTS = 5

    fun timeoutLabel(seconds: Int): String = when (seconds) {
        0 -> "فوری"
        30 -> "۳۰ ثانیه"
        60 -> "۱ دقیقه"
        300 -> "۵ دقیقه"
        else -> PersianDigits.toPersian(seconds.toString()) + " ثانیه"
    }

    /**
     * وقتی برنامه به پیش‌زمینه برمی‌گردد: آیا باید قفل شود؟
     * اگر ساعت گوشی عقب رفته باشد (فاصله منفی) هم قفل می‌شود.
     */
    fun shouldLock(enabled: Boolean, lastLeftAtMillis: Long?, nowMillis: Long, timeoutSeconds: Int): Boolean {
        if (!enabled) return false
        val left = lastLeftAtMillis ?: return false
        val away = nowMillis - left
        return away < 0L || away >= timeoutSeconds * 1000L
    }

    /** مدت انتظار بعد از [failedCount] پین اشتباه پشت‌سرهم (ثانیه). */
    fun lockoutSeconds(failedCount: Int): Int = when {
        failedCount < FREE_ATTEMPTS -> 0
        failedCount == FREE_ATTEMPTS -> 30
        failedCount == FREE_ATTEMPTS + 1 -> 60
        failedCount == FREE_ATTEMPTS + 2 -> 300
        else -> 900
    }

    fun remainingLockoutMillis(failedCount: Int, lastFailAtMillis: Long, nowMillis: Long): Long {
        val total = lockoutSeconds(failedCount) * 1000L
        if (total == 0L) return 0L
        return (lastFailAtMillis + total - nowMillis).coerceIn(0L, total)
    }
}
