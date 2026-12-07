package ir.sarresid.app

import org.junit.Assert.assertEquals
import org.junit.Test

class SmokeTest {
    // فقط برای اطمینان از اینکه زنجیره‌ی تست واحد در Actions کار می‌کند.
    @Test
    fun versionCodeFormula() {
        val (major, minor, patch) = listOf(0, 1, 0)
        assertEquals(100, major * 10000 + minor * 100 + patch)
    }
}
