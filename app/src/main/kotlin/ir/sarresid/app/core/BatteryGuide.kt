package ir.sarresid.app.core

/** برند گوشی برای راهنمای باتری؛ هر سازنده روش مخصوص خودش را برای کشتن برنامه‌های پس‌زمینه دارد. */
enum class Brand(val labelFa: String) {
    XIAOMI("شیائومی / ردمی / پوکو"),
    SAMSUNG("سامسونگ"),
    HUAWEI("هوآوی / آنر"),
    OPPO("اوپو / ریلمی / وان‌پلاس"),
    VIVO("ویوو / آی‌کیو"),
    OTHER("سایر (پیکسل، موتورولا، نوکیا ...)")
}

object BatteryGuide {

    /** یادآوری عمومی: نام منوها در هر نسخه‌ی سیستم‌عامل کمی فرق می‌کند. */
    const val NAMING_NOTE =
        "نام منوها بسته به مدل و نسخه‌ی سیستم‌عامل کمی فرق می‌کند. اگر گزینه‌ای را پیدا نکردی، در جست‌وجوی تنظیمات «Battery» یا «Autostart» یا نام اپ («سررسید») را بزن."

    fun brandFor(manufacturer: String?): Brand {
        val m = (manufacturer ?: "").lowercase()
        return when {
            m.contains("xiaomi") || m.contains("redmi") || m.contains("poco") -> Brand.XIAOMI
            m.contains("samsung") -> Brand.SAMSUNG
            m.contains("huawei") || m.contains("honor") -> Brand.HUAWEI
            m.contains("oppo") || m.contains("realme") || m.contains("oneplus") -> Brand.OPPO
            m.contains("vivo") || m.contains("iqoo") -> Brand.VIVO
            else -> Brand.OTHER
        }
    }

    /** مراحلی که در اغلب نسخه‌های هر برند هشدار را پایدار می‌کند. */
    fun steps(brand: Brand): List<String> = when (brand) {
        Brand.XIAOMI -> listOf(
            "Settings ← Apps ← Manage apps ← «سررسید» ← گزینه‌ی «Autostart» را روشن کن.",
            "در همان صفحه، «Battery saver» را روی «No restrictions» (بدون محدودیت) بگذار.",
            "اپ را در Recents قفل کن: کارت «سررسید» را نگه دار (یا منوی ⋮ کارت) و «Lock» را بزن، تا با پاک‌کردن همه‌ی برنامه‌ها بسته نشود.",
            "Settings ← Notifications ← «سررسید»: اعلان‌ها روشن و «Lock screen» و «Pop-up» فعال باشند."
        )
        Brand.SAMSUNG -> listOf(
            "Settings ← Apps ← «سررسید» ← Battery ← «Unrestricted» را انتخاب کن.",
            "Settings ← Battery (یا Battery and device care) ← Background usage limits ← «Never sleeping apps» ← سررسید را اضافه کن.",
            "همان‌جا مطمئن شو «سررسید» در فهرست «Sleeping apps» و «Deep sleeping apps» نیست.",
            "«Put unused apps to sleep» را خاموش کن یا سررسید را از آن مستثنا کن."
        )
        Brand.HUAWEI -> listOf(
            "Settings ← Apps ← App launch (یا Battery ← App launch) ← «سررسید» را از حالت Manage automatically درآور و «Manage manually» کن.",
            "در پنجره‌ی باز‌شده «Auto-launch»، «Secondary launch» و «Run in background» را هر سه روشن کن.",
            "Settings ← Battery ← «سررسید» را از محدودیت‌های «Power-intensive prompt» و بهینه‌سازی مستثنا کن.",
            "اپ را در Recents قفل کن (کارت را به پایین بکش یا قفل را بزن)."
        )
        Brand.OPPO -> listOf(
            "Settings ← Apps ← App management ← «سررسید» ← Battery usage ← «Allow background activity» را روشن کن.",
            "در همان صفحه «Allow auto launch» (Startup manager) را روشن کن.",
            "Settings ← Battery ← «سررسید» را روی «Don't optimize» / «Allow» بگذار.",
            "اپ را در Recents قفل کن (کارت را بکش پایین یا دکمه‌ی قفل را بزن)."
        )
        Brand.VIVO -> listOf(
            "Settings ← Battery ← Background power consumption management ← «سررسید» ← «Allow high background power consumption» را انتخاب کن.",
            "iManager (یا Settings) ← App manager ← Autostart ← «سررسید» را روشن کن.",
            "Settings ← Apps ← «سررسید» ← Battery ← «Unrestricted» (اگر هست) را انتخاب کن.",
            "اپ را در Recents قفل کن."
        )
        Brand.OTHER -> listOf(
            "Settings ← Apps ← «سررسید» ← Battery ← «Unrestricted» (یا «Not optimized») را انتخاب کن.",
            "اگر گزینه‌ی «Allow background activity» یا «Autostart» داشت، روشنش کن.",
            "اپ را در Recents قفل کن (اگر سیستم‌عاملت این قابلیت را دارد)."
        )
    }
}
