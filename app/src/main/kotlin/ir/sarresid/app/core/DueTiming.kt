package ir.sarresid.app.core

/** درجه‌ی فوریت یک سررسید نسبت به امروز. ترتیب enum همان ترتیب نمایش در صفحه‌ی اصلی است. */
enum class Urgency(val labelFa: String) {
    OVERDUE("عقب‌افتاده"),
    TODAY("امروز"),
    SOON("تا سه روز آینده"),
    THIS_WEEK("این هفته"),
    LATER("بعداً")
}

object DueTiming {

    /** تعداد روز تا سررسید؛ منفی یعنی گذشته. */
    fun daysUntil(dueEpochDay: Long, todayEpochDay: Long): Long = dueEpochDay - todayEpochDay

    fun urgency(daysUntil: Long): Urgency = when {
        daysUntil < 0L -> Urgency.OVERDUE
        daysUntil == 0L -> Urgency.TODAY
        daysUntil <= 3L -> Urgency.SOON
        daysUntil <= 7L -> Urgency.THIS_WEEK
        else -> Urgency.LATER
    }

    /** متن کوتاه فارسی مثل «امروز»، «فردا»، «۳ روز دیگر» یا «۲ روز گذشته». */
    fun relativeText(daysUntil: Long): String = when {
        daysUntil == 0L -> "امروز"
        daysUntil == 1L -> "فردا"
        daysUntil == -1L -> "دیروز"
        daysUntil > 1L -> PersianDigits.toPersian(daysUntil.toString()) + " روز دیگر"
        else -> PersianDigits.toPersian((-daysUntil).toString()) + " روز گذشته"
    }
}
