package ir.sarresid.app.core

import ir.sarresid.app.data.DueEntity
import ir.sarresid.app.data.DueType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeAndLockTest {

    // ---------- تم‌ها ----------

    @Test
    fun fiveThemesWithUniqueIdsAndNames() {
        assertEquals(5, ThemeSpecs.all.size)
        assertEquals(5, ThemeSpecs.all.map { it.id }.toSet().size)
        assertEquals(5, ThemeSpecs.all.map { it.nameFa }.toSet().size)
        assertEquals(3, ThemeSpecs.all.count { !it.isDark })
        assertEquals(2, ThemeSpecs.all.count { it.isDark })
        assertTrue(ThemeSpecs.all.all { it.nameFa.isNotBlank() })
    }

    @Test
    fun everyThemeMeetsContrastTargets() {
        for (t in ThemeSpecs.all) {
            fun check(label: String, fg: Long, bg: Long, min: Double) {
                val r = Contrast.ratio(fg, bg)
                assertTrue("${t.id} $label = $r (باید حداقل $min باشد)", r >= min)
            }
            check("onPrimary/primary", t.onPrimary, t.primary, 4.5)
            check("onPrimaryContainer/primaryContainer", t.onPrimaryContainer, t.primaryContainer, 4.5)
            check("onBackground/background", t.onBackground, t.background, 7.0)
            check("onSurface/surface", t.onSurface, t.surface, 7.0)
            check("onSurfaceVariant/surfaceVariant", t.onSurfaceVariant, t.surfaceVariant, 4.5)
            check("onSurfaceVariant/surface", t.onSurfaceVariant, t.surface, 4.5)
            check("onSurfaceVariant/background", t.onSurfaceVariant, t.background, 4.5)
            check("primary/background", t.primary, t.background, 4.5)
            check("primary/surface", t.primary, t.surface, 4.5)
            check("error/background", t.error, t.background, 4.5)
            check("onError/error", t.onError, t.error, 4.5)
            check("outline/surface", t.outline, t.surface, 3.0)
        }
    }

    @Test
    fun resolveThemes() {
        assertEquals("indigo", ThemeSpecs.resolve(ThemeSpecs.AUTO, false).id)
        assertEquals("night", ThemeSpecs.resolve(ThemeSpecs.AUTO, true).id)
        assertEquals("ocean", ThemeSpecs.resolve("ocean", false).id)
        assertEquals("mint", ThemeSpecs.resolve("mint", true).id)
        assertEquals("indigo", ThemeSpecs.resolve("نامعتبر", false).id)
        assertNull(ThemeSpecs.byId("x"))
    }

    @Test
    fun contrastMath() {
        assertEquals(21.0, Contrast.ratio(0xFFFFFFFF, 0xFF000000), 0.01)
        assertEquals(1.0, Contrast.ratio(0xFF808080, 0xFF808080), 0.0001)
        assertEquals(Contrast.ratio(0xFF112233, 0xFFEEDDCC), Contrast.ratio(0xFFEEDDCC, 0xFF112233), 1e-9)
    }

    // ---------- پین ----------

    @Test
    fun pinValidation() {
        assertTrue(PinHasher.isValidPin("1234"))
        assertTrue(PinHasher.isValidPin("12345678"))
        assertFalse(PinHasher.isValidPin("123"))
        assertFalse(PinHasher.isValidPin("123456789"))
        assertFalse(PinHasher.isValidPin("12a4"))
        assertFalse(PinHasher.isValidPin("۱۲۳۴"))
        assertFalse(PinHasher.isValidPin(""))
    }

    @Test
    fun pinHashVerifies() {
        val salt = PinHasher.newSalt()
        assertEquals(32, salt.length)
        val hash = PinHasher.hash("2468", salt)
        assertEquals(40, hash.length)
        assertTrue(PinHasher.verify("2468", salt, hash))
        assertFalse(PinHasher.verify("2469", salt, hash))
        assertFalse(PinHasher.verify("2468", PinHasher.newSalt(), hash))
        assertFalse(PinHasher.verify("2468", salt, ""))
        assertFalse(PinHasher.verify("abcd", salt, hash))
    }

    @Test
    fun pinHashIsDeterministicAndSaltDependent() {
        val salt = "00112233445566778899aabbccddeeff"
        assertEquals(PinHasher.hash("1357", salt, 1000), PinHasher.hash("1357", salt, 1000))
        assertTrue(PinHasher.hash("1357", salt, 1000) != PinHasher.hash("1357", salt, 1001))
        assertTrue(PinHasher.hash("1357", salt) != PinHasher.hash("1357", "ffeeddccbbaa99887766554433221100"))
        // دو نمک تازه یکسان نیستند
        assertTrue(PinHasher.newSalt() != PinHasher.newSalt())
    }

    // ---------- قفل ----------

    @Test
    fun shouldLockRules() {
        val t0 = 1_000_000L
        assertFalse(LockPolicy.shouldLock(false, t0, t0 + 999_999, 30))
        assertFalse(LockPolicy.shouldLock(true, null, t0, 30))              // هنوز از برنامه بیرون نرفته
        assertFalse(LockPolicy.shouldLock(true, t0, t0 + 29_000, 30))
        assertTrue(LockPolicy.shouldLock(true, t0, t0 + 30_000, 30))
        assertTrue(LockPolicy.shouldLock(true, t0, t0, 0))                  // فوری
        assertTrue(LockPolicy.shouldLock(true, t0, t0 - 5, 300))            // ساعت عقب رفته
        assertFalse(LockPolicy.shouldLock(true, t0, t0 + 299_999, 300))
    }

    @Test
    fun lockoutSchedule() {
        for (n in 0..4) assertEquals(0, LockPolicy.lockoutSeconds(n))
        assertEquals(30, LockPolicy.lockoutSeconds(5))
        assertEquals(60, LockPolicy.lockoutSeconds(6))
        assertEquals(300, LockPolicy.lockoutSeconds(7))
        assertEquals(900, LockPolicy.lockoutSeconds(8))
        assertEquals(900, LockPolicy.lockoutSeconds(50))
    }

    @Test
    fun remainingLockout() {
        assertEquals(0L, LockPolicy.remainingLockoutMillis(3, 0, 0))
        assertEquals(30_000L, LockPolicy.remainingLockoutMillis(5, 1_000, 1_000))
        assertEquals(10_000L, LockPolicy.remainingLockoutMillis(5, 1_000, 21_000))
        assertEquals(0L, LockPolicy.remainingLockoutMillis(5, 1_000, 40_000))
        // ساعت عقب رفته: بیش از مدت اصلی صبر نمی‌کنیم
        assertEquals(30_000L, LockPolicy.remainingLockoutMillis(5, 100_000, 0))
    }

    @Test
    fun timeoutLabelsAndOptions() {
        assertEquals(listOf(0, 30, 60, 300), LockPolicy.TIMEOUT_OPTIONS_SECONDS)
        assertEquals("فوری", LockPolicy.timeoutLabel(0))
        assertEquals("۵ دقیقه", LockPolicy.timeoutLabel(300))
        assertEquals("۴۵ ثانیه", LockPolicy.timeoutLabel(45))
    }

    // ---------- اعلان بدون مبلغ ----------

    @Test
    fun alertTextCanHideAmount() {
        val due = DueEntity(id = 1, title = "اجاره", type = DueType.RECURRING, amountRial = 12_500_000, dueEpochDay = 20800)
        val shown = AlertText.build(due, AlertKind.DUE_DAY, 20800, MoneyUnit.TOMAN).second
        val hidden = AlertText.build(due, AlertKind.DUE_DAY, 20800, MoneyUnit.TOMAN, hideAmounts = true).second
        assertTrue(shown.contains("تومان"))
        assertFalse(hidden.contains("تومان"))
        assertFalse(hidden.contains("٬"))
        assertTrue(hidden.startsWith("امروز سررسید است · "))
    }
}
