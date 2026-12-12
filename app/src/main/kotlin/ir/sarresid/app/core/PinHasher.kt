package ir.sarresid.app.core

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * ذخیره‌ی امن پین: PBKDF2 با نمک تصادفی. پین ۴ تا ۸ رقمی با حمله‌ی آفلاین روی گوشی ریشه‌دار‌شده
 * حدس‌زدنی است؛ این قفل جلوی نگاه اتفاقی و دست‌به‌دست‌شدن گوشی را می‌گیرد، نه حمله‌ی حرفه‌ای.
 */
object PinHasher {

    const val ITERATIONS = 20_000
    const val MIN_LENGTH = 4
    const val MAX_LENGTH = 8
    private const val KEY_BITS = 160
    private const val ALGORITHM = "PBKDF2WithHmacSHA1"

    fun isValidPin(pin: String): Boolean =
        pin.length in MIN_LENGTH..MAX_LENGTH && pin.all { it in '0'..'9' }

    fun newSalt(random: SecureRandom = SecureRandom()): String {
        val bytes = ByteArray(16)
        random.nextBytes(bytes)
        return toHex(bytes)
    }

    fun hash(pin: String, saltHex: String, iterations: Int = ITERATIONS): String {
        val spec = PBEKeySpec(pin.toCharArray(), fromHex(saltHex), iterations, KEY_BITS)
        val factory = SecretKeyFactory.getInstance(ALGORITHM)
        return toHex(factory.generateSecret(spec).encoded)
    }

    fun verify(pin: String, saltHex: String, expectedHex: String, iterations: Int = ITERATIONS): Boolean {
        if (!isValidPin(pin) || saltHex.isEmpty() || expectedHex.isEmpty()) return false
        val actual = hash(pin, saltHex, iterations)
        return MessageDigest.isEqual(actual.toByteArray(), expectedHex.toByteArray())
    }

    private fun toHex(bytes: ByteArray): String {
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            val v = b.toInt() and 0xFF
            sb.append(HEX[v shr 4]).append(HEX[v and 0x0F])
        }
        return sb.toString()
    }

    private fun fromHex(hex: String): ByteArray {
        require(hex.length % 2 == 0) { "hex نامعتبر" }
        val out = ByteArray(hex.length / 2)
        for (i in out.indices) {
            out[i] = ((Character.digit(hex[i * 2], 16) shl 4) or Character.digit(hex[i * 2 + 1], 16)).toByte()
        }
        return out
    }

    private val HEX = "0123456789abcdef".toCharArray()
}
