package ir.sarresid.app.data

/** نوع سررسید. */
enum class DueType(val labelFa: String) {
    CHECK("چک"),
    INSTALLMENT("قسط"),
    RECURRING("پرداخت تکراری"),
    SUBSCRIPTION("اشتراک")
}

/** پرداختنی است یا دریافتنی (مثلاً چک دریافتی). */
enum class Direction(val labelFa: String) {
    PAY("پرداختنی"),
    RECEIVE("دریافتنی")
}

enum class DueCategory(val labelFa: String) {
    RENT("اجاره"),
    BUILDING_CHARGE("شارژ ساختمان"),
    UTILITY("قبض"),
    INSURANCE("بیمه"),
    SUBSCRIPTION("اشتراک"),
    LOAN("وام و قسط"),
    CHECK("چک"),
    OTHER("سایر")
}

enum class Recurrence(val labelFa: String) {
    NONE("بدون تکرار"),
    WEEKLY("هفتگی"),
    MONTHLY("ماهانه"),
    YEARLY("سالانه"),
    CUSTOM_DAYS("هر چند روز")
}

enum class DueStatus {
    ACTIVE,
    PAID,
    ARCHIVED
}
