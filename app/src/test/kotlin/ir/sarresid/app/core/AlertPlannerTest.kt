package ir.sarresid.app.core

import ir.sarresid.app.data.Direction
import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueStatus
import ir.sarresid.app.data.DueType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertPlannerTest {

    private val tz = 3 * 3_600_000 + 30 * 60_000 // +03:30
    private val day = 86_400_000L
    private val hour = 3_600_000L

    private fun at(epochDay: Long, h: Int, m: Int = 0) = AlertPlanner.triggerMillis(epochDay, h, m, tz)

    private fun due(
        id: Long = 1,
        epoch: Long = 20800,
        remind: Int = 2,
        status: DueStatus = DueStatus.ACTIVE,
        direction: Direction = Direction.PAY,
        amount: Long = 12_500_000L
    ) = DueEntity(
        id = id, title = "اجاره", type = DueType.RECURRING, amountRial = amount, dueEpochDay = epoch,
        remindDaysBefore = remind, status = status, direction = direction
    )

    @Test
    fun triggerMillisIsLocalTime() {
        // ۹ صبح به وقت تهران = ۵:۳۰ UTC
        assertEquals(20800L * day + 5 * hour + 30 * 60_000L, at(20800, 9))
        assertEquals(20800L * day, AlertPlanner.triggerMillis(20800, 0, 0, 0))
    }

    @Test
    fun planHasEarlyAndDueDay() {
        val plan = AlertPlanner.plan(listOf(due(remind = 2)), 9, 0, tz)
        assertEquals(listOf(AlertKind.EARLY, AlertKind.DUE_DAY), plan.map { it.kind })
        assertEquals(at(20798, 9), plan[0].triggerAtMillis)
        assertEquals(at(20800, 9), plan[1].triggerAtMillis)
    }

    @Test
    fun remindZeroGivesOnlyDueDay() {
        val plan = AlertPlanner.plan(listOf(due(remind = 0)), 9, 0, tz)
        assertEquals(listOf(AlertKind.DUE_DAY), plan.map { it.kind })
    }

    @Test
    fun noReminderOrPaidGivesNothing() {
        assertTrue(AlertPlanner.plan(listOf(due(remind = AlertPlanner.NO_REMINDER)), 9, 0, tz).isEmpty())
        assertTrue(AlertPlanner.plan(listOf(due(status = DueStatus.PAID)), 9, 0, tz).isEmpty())
    }

    @Test
    fun planIsSortedAcrossDues() {
        val plan = AlertPlanner.plan(listOf(due(id = 1, epoch = 20810, remind = 0), due(id = 2, epoch = 20801, remind = 3)), 9, 0, tz)
        assertEquals(listOf(2L, 2L, 1L), plan.map { it.dueId })
        assertEquals(plan.map { it.triggerAtMillis }.sorted(), plan.map { it.triggerAtMillis })
    }

    @Test
    fun snoozeIsPlanned() {
        val s = at(20799, 18)
        val plan = AlertPlanner.plan(listOf(due(remind = 2)), 9, 0, tz, mapOf(1L to s))
        assertEquals(3, plan.size)
        assertEquals(AlertKind.SNOOZE, plan.first { it.triggerAtMillis == s }.kind)
        // یک سررسید بدون هشدار، یادآوری دوباره هم ندارد
        assertTrue(AlertPlanner.plan(listOf(due(remind = -1)), 9, 0, tz, mapOf(1L to s)).isEmpty())
    }

    @Test
    fun keysAreUniquePerOccurrenceAndKind() {
        val a = AlertPlanner.plan(listOf(due(epoch = 20800)), 9, 0, tz)
        val b = AlertPlanner.plan(listOf(due(epoch = 20830)), 9, 0, tz)
        val keys = (a + b).map { it.key }
        assertEquals(keys.size, keys.toSet().size)
        assertEquals("1_20800_DUE_DAY", a.first { it.kind == AlertKind.DUE_DAY }.key)
    }

    // ---------- decide ----------

    @Test
    fun deliversDueAlertsAndFindsNext() {
        val plan = AlertPlanner.plan(listOf(due(remind = 2)), 9, 0, tz)
        val now = at(20798, 9) + 60_000L // کمی بعد از هشدار زودهنگام
        val d = AlertPlanner.decide(plan, emptySet(), now, catchUp = true)
        assertEquals(listOf(AlertKind.EARLY), d.deliver.map { it.kind })
        assertTrue(d.markOnly.isEmpty())
        assertEquals(at(20800, 9), d.nextTriggerMillis)
        assertEquals(1L, d.nextDueId)
    }

    @Test
    fun alreadyDeliveredIsSkipped() {
        val plan = AlertPlanner.plan(listOf(due(remind = 2)), 9, 0, tz)
        val now = at(20798, 9) + 60_000L
        val delivered = setOf(plan[0].key)
        val d = AlertPlanner.decide(plan, delivered, now, catchUp = true)
        assertTrue(d.deliver.isEmpty())
        assertTrue(d.markOnly.isEmpty())
    }

    @Test
    fun silentModeMarksInsteadOfDelivering() {
        val plan = AlertPlanner.plan(listOf(due(remind = 2)), 9, 0, tz)
        val now = at(20798, 9) + 60_000L
        val d = AlertPlanner.decide(plan, emptySet(), now, catchUp = false)
        assertTrue(d.deliver.isEmpty())
        assertEquals(1, d.markOnly.size)
        assertEquals(at(20800, 9), d.nextTriggerMillis)
    }

    @Test
    fun oldAlertsAreMarkedNotDelivered() {
        val plan = AlertPlanner.plan(listOf(due(remind = 2)), 9, 0, tz)
        val now = at(20800, 9) + AlertPlanner.GRACE_MILLIS + 60_000L
        val d = AlertPlanner.decide(plan, emptySet(), now, catchUp = true)
        assertTrue(d.deliver.isEmpty())
        assertEquals(2, d.markOnly.size)
        assertNull(d.nextTriggerMillis)
        assertNull(d.nextDueId)
    }

    @Test
    fun withinGraceCatchUpDeliversBoth() {
        val plan = AlertPlanner.plan(listOf(due(remind = 2)), 9, 0, tz)
        val now = at(20800, 9) + 2 * hour // گوشی بعد از ساعت ۹ روشن شده
        val d = AlertPlanner.decide(plan, emptySet(), now, catchUp = true)
        // هشدار زودهنگام ۲ روز پیش از دوره‌ی مهلت بیرون است، هشدار امروز تازه است
        assertEquals(listOf(AlertKind.DUE_DAY), d.deliver.map { it.kind })
        assertEquals(listOf(AlertKind.EARLY), d.markOnly.map { it.kind })
    }

    @Test
    fun pruneDropsObsoleteKeys() {
        val plan = AlertPlanner.plan(listOf(due(epoch = 20800)), 9, 0, tz)
        val delivered = setOf(plan[0].key, "7_20700_DUE_DAY", "1_20770_DUE_DAY")
        assertEquals(setOf(plan[0].key), AlertPlanner.pruneDelivered(delivered, plan))
    }

    // ---------- متن ----------

    @Test
    fun textForToday() {
        val (title, body) = AlertText.build(due(epoch = 20800), AlertKind.DUE_DAY, 20800, MoneyUnit.TOMAN)
        assertEquals("اجاره", title)
        assertTrue(body, body.startsWith("امروز سررسید است · ۱٬۲۵۰٬۰۰۰ تومان · "))
    }

    @Test
    fun textForOtherDays() {
        assertTrue(AlertText.build(due(epoch = 20801), AlertKind.EARLY, 20800, MoneyUnit.TOMAN).second.startsWith("فردا · "))
        assertTrue(AlertText.build(due(epoch = 20803), AlertKind.EARLY, 20800, MoneyUnit.TOMAN).second.startsWith("۳ روز دیگر · "))
        assertTrue(AlertText.build(due(epoch = 20800), AlertKind.DUE_DAY, 20802, MoneyUnit.TOMAN).second.startsWith("از سررسید ۲ روز گذشته · "))
        assertTrue(AlertText.build(due(epoch = 20800), AlertKind.SNOOZE, 20800, MoneyUnit.TOMAN).second.startsWith("یادآوری دوباره · "))
        assertTrue(AlertText.build(due(epoch = 20800, direction = Direction.RECEIVE), AlertKind.DUE_DAY, 20800, MoneyUnit.TOMAN).second.startsWith("امروز موعد دریافت است"))
    }

    @Test
    fun timeFormatting() {
        assertEquals("۰۹:۰۰", AlertText.formatTime(9, 0))
        assertEquals("۲۱:۳۵", AlertText.formatTime(21, 35))
        // ۱۶ آذر ۱۴۰۵ ساعت ۹ به وقت تهران
        val trigger = AlertPlanner.triggerMillis(20794, 9, 0, tz)
        assertEquals("دوشنبه ۱۶ آذر ۱۴۰۵ · ساعت ۰۹:۰۰", AlertText.formatTrigger(trigger, tz))
        assertFalse(AlertText.formatTrigger(trigger, tz).contains("0"))
    }

    @Test
    fun formKeepsNoReminder() {
        val form = DueFormLogic.newForm(20794, MoneyUnit.TOMAN).copy(title = "x", amountText = "100", remindDaysBefore = -1)
        assertEquals(-1, DueFormLogic.toEntity(form, 1L)!!.remindDaysBefore)
        assertEquals(-1, DueFormLogic.toEntity(form.copy(remindDaysBefore = -9), 1L)!!.remindDaysBefore)
        assertEquals(14, DueFormLogic.toEntity(form.copy(remindDaysBefore = 99), 1L)!!.remindDaysBefore)
    }
}
