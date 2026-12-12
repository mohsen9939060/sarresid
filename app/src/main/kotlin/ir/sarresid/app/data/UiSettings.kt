package ir.sarresid.app.data

/** همه‌ی تنظیمات ظاهری و امنیتی که رابط باید از آن‌ها خبر داشته باشد. */
data class UiSettings(
    val themeId: String,
    val hideAmounts: Boolean,
    val blockScreenshots: Boolean,
    val lockEnabled: Boolean,
    val biometricEnabled: Boolean,
    val lockTimeoutSeconds: Int,
    val pinLength: Int
)

fun SettingsStore.readUiSettings(): UiSettings = UiSettings(
    themeId = getThemeId(),
    hideAmounts = getHideAmounts(),
    blockScreenshots = getBlockScreenshots(),
    lockEnabled = isLockEnabled(),
    biometricEnabled = isBiometricEnabled(),
    lockTimeoutSeconds = getLockTimeoutSeconds(),
    pinLength = getPinLength()
)
