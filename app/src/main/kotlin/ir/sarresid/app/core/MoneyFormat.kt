package ir.sarresid.app.core

/**
 * واحد نمایش مبلغ. داخل دیتابیس همیشه «ریال» ذخیره می‌شود تا ابهام نباشد.
 * یک تومان = ۱۰ ریال.
 */
enum class MoneyUnit(val labelFa: String, val rialPerUnit: Long) {
    TOMAN("تومان", 10L),
    RIAL("ریال", 1L)
}

object MoneyFormat {

    /** جداکننده‌ی هزارگان فارسی (٬). */
    const val THOUSANDS_SEPARATOR = '\u066C'

    private val IGNORED_CHARS = setOf(',', '\u066C', '\u060C', ' ', '\u00A0', '\u200c')

    /** مبلغ ریالی را برای نمایش آماده می‌کند، مثل «۱٬۲۳۴ تومان». ریال اضافه (کمتر از یک تومان) گرد به پایین می‌شود. */
    fun format(amountRial: Long, unit: MoneyUnit, withUnit: Boolean = true): String {
        val negative = amountRial < 0
        val safe = if (amountRial == Long.MIN_VALUE) Long.MAX_VALUE else Math.abs(amountRial)
        val value = safe / unit.rialPerUnit
        val digits = group(value.toString())
        val text = PersianDigits.toPersian(digits)
        val signed = if (negative) "\u2212$text" else text
        return if (withUnit) "$signed ${unit.labelFa}" else signed
    }

    /**
     * مبلغ فشرده برای برچسب نمودار، بدون برچسب واحد: «۵۰۰ هزار»، «۱٫۲۵ میلیون»، «۲٫۵ میلیارد».
     * کوچک‌تر از ۱۰۰۰ همان عدد کامل است. تا دو رقم اعشار و بدون صفرهای آخر.
     */
    fun compact(amountRial: Long, unit: MoneyUnit): String {
        val negative = amountRial < 0
        val safe = if (amountRial == Long.MIN_VALUE) Long.MAX_VALUE else Math.abs(amountRial)
        val value = (safe / unit.rialPerUnit).toDouble()
        val (number, label) = when {
            value >= 999_995_000.0 -> (value / 1e9) to " میلیارد"
            value >= 999_995.0 -> (value / 1e6) to " میلیون"
            value >= 1_000.0 -> (value / 1e3) to " هزار"
            else -> value to ""
        }
        val rounded = Math.round(number * 100.0) / 100.0
        val text = if (rounded == Math.floor(rounded)) {
            rounded.toLong().toString()
        } else {
            "%.2f".format(java.util.Locale.ROOT, rounded).trimEnd('0').trimEnd('.')
        }
        val decimal = PersianDigits.toPersian(text).replace('.', '\u066B')
        return (if (negative) "\u2212" else "") + decimal + label
    }

    private fun group(digits: String): String {
        if (digits.length <= 3) return digits
        val sb = StringBuilder()
        val first = digits.length % 3
        if (first > 0) sb.append(digits, 0, first)
        var i = first
        while (i < digits.length) {
            if (sb.isNotEmpty()) sb.append(THOUSANDS_SEPARATOR)
            sb.append(digits, i, i + 3)
            i += 3
        }
        return sb.toString()
    }

    /**
     * متن ورودی کاربر (ارقام فارسی/عربی/لاتین، با یا بدون جداکننده) را به ریال تبدیل می‌کند.
     * اگر خالی، نامعتبر یا بزرگ‌تر از حد Long باشد، null برمی‌گرداند.
     */
    fun parseToRial(input: String, unit: MoneyUnit): Long? {
        val cleaned = PersianDigits.toLatin(input).filter { it !in IGNORED_CHARS }
        if (cleaned.isEmpty() || cleaned.length > 18) return null
        if (!cleaned.all { it in '0'..'9' }) return null
        val value = cleaned.toLongOrNull() ?: return null
        return try {
            Math.multiplyExact(value, unit.rialPerUnit)
        } catch (e: ArithmeticException) {
            null
        }
    }
}
