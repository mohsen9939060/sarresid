package ir.sarresid.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * یک سررسید. مبلغ همیشه به «ریال» و تاریخ به «شماره‌ی روز میلادی» (epoch day) ذخیره می‌شود.
 * تبدیل به تومان و تاریخ جلالی فقط هنگام نمایش انجام می‌شود.
 */
@Entity(
    tableName = "dues",
    indices = [Index("dueEpochDay"), Index("status")]
)
data class DueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: DueType,
    val direction: Direction = Direction.PAY,
    val amountRial: Long,
    val dueEpochDay: Long,
    val category: DueCategory = DueCategory.OTHER,
    val note: String = "",
    val checkNumber: String = "",
    val bankName: String = "",
    val accountOwner: String = "",
    val installmentTotal: Int = 0,
    val installmentPaid: Int = 0,
    val recurrence: Recurrence = Recurrence.NONE,
    val recurrenceEveryDays: Int = 0,
    val remindDaysBefore: Int = 1,
    val status: DueStatus = DueStatus.ACTIVE,
    val createdAtMillis: Long = 0,
    val paidAtMillis: Long = 0
)
