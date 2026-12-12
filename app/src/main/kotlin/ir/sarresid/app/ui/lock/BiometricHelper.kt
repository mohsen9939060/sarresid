package ir.sarresid.app.ui.lock

import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat

/**
 * اثر انگشت/چهره با API خود اندروید (از Android 11 به بالا)، بدون کتابخانه.
 * کتابخانه‌ی androidx.biometric به FragmentActivity نیاز دارد که با نسخه‌ی activity پروژه تداخل می‌کند.
 * روی گوشی‌های قدیمی‌تر فقط پین کار می‌کند.
 */
object BiometricHelper {

    private const val AUTHENTICATORS =
        BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK

    fun isAvailable(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return false
        val manager = context.getSystemService(BiometricManager::class.java) ?: return false
        return manager.canAuthenticate(AUTHENTICATORS) == BiometricManager.BIOMETRIC_SUCCESS
    }

    /** پنجره‌ی اثر انگشت را نشان می‌دهد؛ فقط در صورت موفقیت [onSuccess] صدا زده می‌شود. */
    fun authenticate(context: Context, onSuccess: () -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        val executor = ContextCompat.getMainExecutor(context)
        val prompt = BiometricPrompt.Builder(context)
            .setTitle("ورود به سررسید")
            .setSubtitle("اثر انگشت یا چهره‌ات را تأیید کن")
            .setAllowedAuthenticators(AUTHENTICATORS)
            .setNegativeButton("استفاده از پین", executor) { _, _ -> }
            .build()
        prompt.authenticate(
            CancellationSignal(),
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                    onSuccess()
                }
            }
        )
    }
}
