package ir.sarresid.app.core

import ir.sarresid.app.data.Direction
import ir.sarresid.app.data.DueCategory
import ir.sarresid.app.data.DueType
import ir.sarresid.app.data.Recurrence

/** قالب آماده برای افزودن سریع؛ کاربر فقط مبلغ و تاریخ را پر می‌کند. */
data class DueTemplate(
    val id: String,
    val labelFa: String,
    val title: String,
    val type: DueType,
    val category: DueCategory,
    val recurrence: Recurrence,
    val direction: Direction = Direction.PAY,
    val installmentTotal: Int = 0,
    val remindDaysBefore: Int = 2
)

object DueTemplates {
    val all: List<DueTemplate> = listOf(
        DueTemplate("digipay", "قسط دیجی‌پی", "قسط دیجی‌پی", DueType.INSTALLMENT, DueCategory.LOAN, Recurrence.MONTHLY, installmentTotal = 4),
        DueTemplate("rent", "اجاره‌ی خانه", "اجاره‌ی خانه", DueType.RECURRING, DueCategory.RENT, Recurrence.MONTHLY, remindDaysBefore = 3),
        DueTemplate("building", "شارژ ساختمان", "شارژ ساختمان", DueType.RECURRING, DueCategory.BUILDING_CHARGE, Recurrence.MONTHLY),
        DueTemplate("vpn", "اشتراک VPN", "اشتراک VPN", DueType.SUBSCRIPTION, DueCategory.SUBSCRIPTION, Recurrence.MONTHLY, remindDaysBefore = 1),
        DueTemplate("streaming", "اشتراک فیلیمو / نماوا", "اشتراک فیلیمو", DueType.SUBSCRIPTION, DueCategory.SUBSCRIPTION, Recurrence.MONTHLY, remindDaysBefore = 1),
        DueTemplate("utility", "قبض برق، گاز و آب", "قبض برق", DueType.RECURRING, DueCategory.UTILITY, Recurrence.MONTHLY),
        DueTemplate("insurance", "بیمه", "بیمه", DueType.RECURRING, DueCategory.INSURANCE, Recurrence.YEARLY, remindDaysBefore = 7),
        DueTemplate("check_pay", "چک پرداختی", "چک پرداختی", DueType.CHECK, DueCategory.CHECK, Recurrence.NONE, Direction.PAY, remindDaysBefore = 3),
        DueTemplate("check_receive", "چک دریافتی", "چک دریافتی", DueType.CHECK, DueCategory.CHECK, Recurrence.NONE, Direction.RECEIVE, remindDaysBefore = 1)
    )
}
