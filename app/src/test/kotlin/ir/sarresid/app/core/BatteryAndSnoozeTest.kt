package ir.sarresid.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BatteryAndSnoozeTest {

    private val tz = 3 * 3_600_000 + 30 * 60_000

    @Test
    fun brandDetection() {
        assertEquals(Brand.XIAOMI, BatteryGuide.brandFor("Xiaomi"))
        assertEquals(Brand.XIAOMI, BatteryGuide.brandFor("POCO"))
        assertEquals(Brand.XIAOMI, BatteryGuide.brandFor("Redmi"))
        assertEquals(Brand.SAMSUNG, BatteryGuide.brandFor("samsung"))
        assertEquals(Brand.HUAWEI, BatteryGuide.brandFor("HUAWEI"))
        assertEquals(Brand.HUAWEI, BatteryGuide.brandFor("HONOR"))
        assertEquals(Brand.OPPO, BatteryGuide.brandFor("OPPO"))
        assertEquals(Brand.OPPO, BatteryGuide.brandFor("realme"))
        assertEquals(Brand.OPPO, BatteryGuide.brandFor("OnePlus"))
        assertEquals(Brand.VIVO, BatteryGuide.brandFor("vivo"))
        assertEquals(Brand.OTHER, BatteryGuide.brandFor("Google"))
        assertEquals(Brand.OTHER, BatteryGuide.brandFor(null))
        assertEquals(Brand.OTHER, BatteryGuide.brandFor(""))
    }

    @Test
    fun everyBrandHasSteps() {
        for (brand in Brand.values()) {
            val steps = BatteryGuide.steps(brand)
            assertTrue(brand.name, steps.size >= 3)
            assertTrue(brand.name, steps.all { it.isNotBlank() })
            assertTrue(brand.labelFa.isNotBlank())
        }
        assertTrue(BatteryGuide.NAMING_NOTE.contains("Battery"))
    }

    @Test
    fun snoozeIsTomorrowAtAlertTime() {
        // امروز ۱۶ آذر ۱۴۰۵ (روز ۲۰۷۹۴) ساعت ۲۱:۰۰ به وقت تهران
        val now = AlertPlanner.triggerMillis(20794, 21, 0, tz)
        assertEquals(AlertPlanner.triggerMillis(20795, 9, 0, tz), AlertPlanner.snoozeTriggerMillis(now, tz, 9, 0))
        // اول بامداد هم «فردا» است
        val early = AlertPlanner.triggerMillis(20794, 0, 5, tz)
        assertEquals(AlertPlanner.triggerMillis(20795, 9, 30, tz), AlertPlanner.snoozeTriggerMillis(early, tz, 9, 30))
        // ساعت ۲۳:۵۹ هم به فردا همان روز تقویمی می‌رود
        val late = AlertPlanner.triggerMillis(20794, 23, 59, tz)
        assertEquals(AlertPlanner.triggerMillis(20795, 9, 0, tz), AlertPlanner.snoozeTriggerMillis(late, tz, 9, 0))
    }

    @Test
    fun snoozeAlertIsDeliveredOnce() {
        val due = ir.sarresid.app.data.DueEntity(
            id = 5, title = "قسط", type = ir.sarresid.app.data.DueType.INSTALLMENT, amountRial = 1000, dueEpochDay = 20794,
            remindDaysBefore = 0
        )
        val now = AlertPlanner.triggerMillis(20794, 9, 1, tz)
        val snoozeAt = AlertPlanner.snoozeTriggerMillis(now, tz, 9, 0)
        val plan = AlertPlanner.plan(listOf(due), 9, 0, tz, mapOf(5L to snoozeAt))
        // امروز ساعت ۹ روز سررسید رسیده؛ فردا ساعت ۹ یادآوری دوباره
        val d1 = AlertPlanner.decide(plan, emptySet(), now, true)
        assertEquals(listOf(AlertKind.DUE_DAY), d1.deliver.map { it.kind })
        assertEquals(snoozeAt, d1.nextTriggerMillis)
        val delivered = d1.deliver.map { it.key }.toSet()
        val tomorrow = snoozeAt + 60_000L
        val d2 = AlertPlanner.decide(plan, delivered, tomorrow, true)
        assertEquals(listOf(AlertKind.SNOOZE), d2.deliver.map { it.kind })
        val d3 = AlertPlanner.decide(plan, delivered + d2.deliver.map { it.key }, tomorrow, true)
        assertTrue(d3.deliver.isEmpty())
    }
}
