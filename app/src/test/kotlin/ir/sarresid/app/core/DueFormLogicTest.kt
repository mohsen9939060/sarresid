package ir.sarresid.app.core

import ir.sarresid.app.data.Direction
import ir.sarresid.app.data.DueCategory
import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueType
import ir.sarresid.app.data.Recurrence
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DueFormLogicTest {

    private val today = 20794L

    private fun valid() = DueFormLogic.newForm(today, MoneyUnit.TOMAN).copy(title = "اجاره", amountText = "۱٬۲۵۰٬۰۰۰")

    @Test
    fun newFormDefaults() {
        val f = DueFormLogic.newForm(today, MoneyUnit.RIAL)
        assertEquals(today, f.dueEpochDay)
        assertEquals(MoneyUnit.RIAL, f.unit)
        assertEquals(DueType.RECURRING, f.type)
        assertEquals(Recurrence.MONTHLY, f.recurrence)
    }

    @Test
    fun validFormHasNoErrorsAndMakesEntity() {
        val e = DueFormLogic.toEntity(valid(), 99L)!!
        assertEquals("اجاره", e.title)
        assertEquals(12_500_000L, e.amountRial)
        assertEquals(99L, e.createdAtMillis)
        assertEquals(0L, e.id)
    }

    @Test
    fun titleAndAmountErrors() {
        val bad = DueFormLogic.newForm(today, MoneyUnit.TOMAN)
        assertEquals(listOf(FormError.TITLE_EMPTY, FormError.AMOUNT_INVALID), DueFormLogic.validate(bad))
        assertEquals(listOf(FormError.AMOUNT_INVALID), DueFormLogic.validate(valid().copy(amountText = "0")))
        assertEquals(listOf(FormError.AMOUNT_INVALID), DueFormLogic.validate(valid().copy(amountText = "abc")))
        assertEquals(listOf(FormError.TITLE_EMPTY), DueFormLogic.validate(valid().copy(title = "   ")))
        assertNull(DueFormLogic.toEntity(bad, 1L))
    }

    @Test
    fun installmentRules() {
        val base = DueFormLogic.changeType(valid(), DueType.INSTALLMENT)
        assertEquals(listOf(FormError.INSTALLMENT_TOTAL_INVALID), DueFormLogic.validate(base))
        val ok = base.copy(installmentTotalText = "۱۲", installmentPaidText = "۳")
        assertTrue(DueFormLogic.validate(ok).isEmpty())
        val e = DueFormLogic.toEntity(ok, 1L)!!
        assertEquals(12, e.installmentTotal)
        assertEquals(3, e.installmentPaid)
        assertEquals(Recurrence.MONTHLY, e.recurrence)
        assertEquals(listOf(FormError.INSTALLMENT_PAID_INVALID), DueFormLogic.validate(ok.copy(installmentPaidText = "12")))
        assertEquals(listOf(FormError.INSTALLMENT_TOTAL_INVALID), DueFormLogic.validate(ok.copy(installmentTotalText = "0")))
        assertEquals(listOf(FormError.INSTALLMENT_PAID_INVALID), DueFormLogic.validate(ok.copy(installmentPaidText = "-1")))
    }

    @Test
    fun customDaysRule() {
        val f = valid().copy(recurrence = Recurrence.CUSTOM_DAYS)
        assertEquals(listOf(FormError.EVERY_DAYS_INVALID), DueFormLogic.validate(f))
        val ok = f.copy(recurrenceEveryDaysText = "۴۵")
        assertEquals(45, DueFormLogic.toEntity(ok, 1L)!!.recurrenceEveryDays)
        assertEquals(listOf(FormError.EVERY_DAYS_INVALID), DueFormLogic.validate(f.copy(recurrenceEveryDaysText = "4000")))
    }

    @Test
    fun checkFieldsOnlyForChecks() {
        val check = DueFormLogic.changeType(valid(), DueType.CHECK).copy(
            direction = Direction.RECEIVE, checkNumber = " 123 ", bankName = "ملی", accountOwner = "علی"
        )
        val e = DueFormLogic.toEntity(check, 1L)!!
        assertEquals(Direction.RECEIVE, e.direction)
        assertEquals("123", e.checkNumber)
        assertEquals(Recurrence.NONE, e.recurrence)
        // اگر نوع عوض شود، فیلدهای چک ذخیره نمی‌شوند و جهت به پرداختنی برمی‌گردد
        val notCheck = DueFormLogic.changeType(check, DueType.SUBSCRIPTION)
        val e2 = DueFormLogic.toEntity(notCheck, 1L)!!
        assertEquals("", e2.checkNumber)
        assertEquals(Direction.PAY, e2.direction)
    }

    @Test
    fun changeTypeSetsDefaults() {
        assertEquals(DueCategory.LOAN, DueFormLogic.changeType(valid(), DueType.INSTALLMENT).category)
        assertEquals(DueCategory.SUBSCRIPTION, DueFormLogic.changeType(valid(), DueType.SUBSCRIPTION).category)
        assertEquals(Recurrence.NONE, DueFormLogic.changeType(valid(), DueType.CHECK).recurrence)
    }

    @Test
    fun templatesApply() {
        for (t in DueTemplates.all) {
            val f = DueFormLogic.applyTemplate(DueFormLogic.newForm(today, MoneyUnit.TOMAN), t).copy(amountText = "100")
            assertEquals(t.type, f.type)
            assertTrue("${t.id}: ${DueFormLogic.validate(f)}", DueFormLogic.validate(f).isEmpty())
        }
        val ids = DueTemplates.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        val digipay = DueFormLogic.applyTemplate(DueFormLogic.newForm(today, MoneyUnit.TOMAN), DueTemplates.all.first { it.id == "digipay" })
        assertEquals("۴", digipay.installmentTotalText)
    }

    @Test
    fun editRoundTripKeepsFields() {
        val original = DueEntity(
            id = 7, title = "قسط", type = DueType.INSTALLMENT, amountRial = 25_000_000L, dueEpochDay = today,
            installmentTotal = 10, installmentPaid = 4, createdAtMillis = 123L, remindDaysBefore = 5
        )
        val form = DueFormLogic.fromEntity(original, MoneyUnit.TOMAN)
        assertEquals(MoneyUnit.TOMAN, form.unit)
        val back = DueFormLogic.toEntity(form, 999L)!!
        assertEquals(original.copy(recurrence = Recurrence.MONTHLY), back)
    }

    @Test
    fun editKeepsRialPrecisionByChoosingRialUnit() {
        val odd = DueEntity(id = 1, title = "x", type = DueType.CHECK, amountRial = 12_345L, dueEpochDay = today)
        val form = DueFormLogic.fromEntity(odd, MoneyUnit.TOMAN)
        assertEquals(MoneyUnit.RIAL, form.unit)
        assertEquals(12_345L, DueFormLogic.toEntity(form, 1L)!!.amountRial)
    }

    @Test
    fun longTitleIsTrimmedToLimit() {
        val e = DueFormLogic.toEntity(valid().copy(title = "ا".repeat(100)), 1L)!!
        assertEquals(DueFormLogic.MAX_TITLE, e.title.length)
    }
}
