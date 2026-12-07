# تاریخچه‌ی نسخه‌ها

قالب بر اساس Semantic Versioning است. جدیدترین نسخه همیشه بالا می‌آید.

## [0.1.1] - 2026-12-07

### رفع شد
- ساخت روی Actions با خطای `Failed to find package 'tools'` در مرحله‌ی `setup-android` متوقف می‌شد. این مرحله حذف شد و فقط مجوزهای SDK پذیرفته می‌شوند.
- آدرس ریپو در راهنما و دستورها به HTTPS تغییر کرد.

## [0.1.0] - 2026-12-07

### اضافه شد
- پروژه‌ی Gradle قابل‌بیلد فقط با خط فرمان (AGP 8.13.2، Gradle 8.14.3، Kotlin 2.2.21، JDK 17).
- workflow گیت‌هاب: بررسی هم‌نسخه بودن، ساخت Debug، ساخت Release امضاشده (APK و AAB) و ساخت خودکار GitHub Release با tag.
- امضای اپ با Secret ها (`KEYSTORE_BASE64`، `KEYSTORE_PASSWORD`، `KEY_ALIAS`، `KEY_PASSWORD`)؛ بدون آن‌ها Debug همچنان ساخته می‌شود.
- اسکلت اپ: صفحه‌ی «سلام» با Compose و Material 3، راست‌به‌چپ، تم روشن و تیره.
- آیکون تطبیقی برداری (XML) با نسخه‌ی تک‌رنگ برای Android 13+ و آیکون جایگزین برای Android 7.
- راهنمای داخلی `docs/Manual.html` (از الگوی راهنمای قبلی) و `docs/PROJECT_STATE.md`.
- اسکریپت `scripts/check_version.py` که اگر نسخه‌ها یکی نباشند بیلد را قرمز می‌کند.
