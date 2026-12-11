package ir.sarresid.app.core

import ir.sarresid.app.data.Direction
import ir.sarresid.app.data.DueCategory
import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueStatus
import ir.sarresid.app.data.DueType

/** سهم یک دسته از بار مالی یک ماه. */
data class CategorySlice(val category: DueCategory, val amountRial: Long, val count: Int)

/** جمع پرداختنی‌های یک ماه جلالی. */
data class MonthTotal(val year: Int, val month: Int, val amountRial: Long, val count: Int)

/** وضعیت بدهی یک قسط فعال. */
data class InstallmentDebt(
    val due: DueEntity,
    val remainingCount: Int,
    val remainingRial: Long
)

/**
 * گزارش‌ها از «سررسیدهای فعال» ساخته می‌شوند و نوبت‌های پیش‌بینی‌شده‌ی تکراری‌ها و اقساط هم شمرده می‌شوند.
 * یعنی «بار مالی» (آنچه باید پرداخت شود)، نه «پرداخت‌های انجام‌شده» (تاریخچه‌ی پرداخت هنوز ذخیره نمی‌شود).
 */
object Reports {

    fun breakdown(dues: List<DueEntity>, year: Int, month: Int): List<CategorySlice> {
        val grid = CalendarGrid.build(year, month)
        val sums = LinkedHashMap<DueCategory, LongArray>()
        for (due in dues) {
            if (due.status != DueStatus.ACTIVE || due.direction != Direction.PAY) continue
            val n = DueOccurrences.inRange(due, grid.firstEpochDay, grid.lastEpochDay).size
            if (n == 0) continue
            val acc = sums.getOrPut(due.category) { LongArray(2) }
            acc[0] += due.amountRial * n
            acc[1] += n.toLong()
        }
        return sums.map { (category, acc) -> CategorySlice(category, acc[0], acc[1].toInt()) }
            .sortedWith(compareByDescending<CategorySlice> { it.amountRial }.thenBy { it.category.ordinal })
    }

    fun total(slices: List<CategorySlice>): Long = slices.sumOf { it.amountRial }

    /** جمع پرداختنی‌ها در [months] ماه پشت‌سرهم از ماه ([startYear]، [startMonth]). */
    fun forecast(dues: List<DueEntity>, startYear: Int, startMonth: Int, months: Int = 6): List<MonthTotal> {
        val result = ArrayList<MonthTotal>()
        for (i in 0 until months) {
            val (year, month) = CalendarGrid.shift(startYear, startMonth, i) ?: break
            val slices = breakdown(dues, year, month)
            result.add(MonthTotal(year, month, total(slices), slices.sumOf { it.count }))
        }
        return result
    }

    /** اقساط فعالی که هنوز قسط باقی‌مانده دارند؛ بیشترین بدهی اول. */
    fun installmentDebts(dues: List<DueEntity>): List<InstallmentDebt> =
        dues.filter { it.type == DueType.INSTALLMENT && it.status == DueStatus.ACTIVE && it.installmentTotal > it.installmentPaid }
            .map {
                val remaining = it.installmentTotal - it.installmentPaid
                InstallmentDebt(it, remaining, remaining.toLong() * it.amountRial)
            }
            .sortedWith(compareByDescending<InstallmentDebt> { it.remainingRial }.thenBy { it.due.id })

    fun totalInstallmentDebt(dues: List<DueEntity>): Long = installmentDebts(dues).sumOf { it.remainingRial }

    /** درصد (گرد‌شده) سهم [part] از [total]. */
    fun percent(part: Long, total: Long): Int {
        if (total <= 0L) return 0
        return Math.round(part.toDouble() * 100.0 / total.toDouble()).toInt()
    }
}
