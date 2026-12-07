package ir.sarresid.app.core

object PersianDigits {
    private const val PERSIAN_ZERO = '\u06F0' // ۰
    private const val ARABIC_ZERO = '\u0660'  // ٠

    /** ارقام لاتین را به فارسی تبدیل می‌کند؛ بقیه‌ی نویسه‌ها دست‌نخورده می‌مانند. */
    fun toPersian(text: String): String {
        val sb = StringBuilder(text.length)
        for (c in text) {
            sb.append(if (c in '0'..'9') PERSIAN_ZERO + (c - '0') else c)
        }
        return sb.toString()
    }

    /** ارقام فارسی و عربی را به لاتین تبدیل می‌کند. */
    fun toLatin(text: String): String {
        val sb = StringBuilder(text.length)
        for (c in text) {
            sb.append(
                when (c) {
                    in '\u06F0'..'\u06F9' -> '0' + (c - PERSIAN_ZERO)
                    in '\u0660'..'\u0669' -> '0' + (c - ARABIC_ZERO)
                    else -> c
                }
            )
        }
        return sb.toString()
    }
}
