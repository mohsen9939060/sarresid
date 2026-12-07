---
version: 0.1.1
stage: v0.1.1 - زیرساخت (رفع خطای setup-android)
---

# وضعیت پروژه‌ی «سررسید»

این فایل حافظه‌ی پروژه بین چت‌هاست. در چت تازه اول فقط همین را بخوان، بعد فقط فایل‌های لازم مرحله‌ی بعد را باز کن.

## نسخه و مرحله‌ی فعلی
- نسخه: 0.1.1 (versionCode 101). فرمول: MAJOR*10000 + MINOR*100 + PATCH.
- مرحله: v0.1.0 زیرساخت. ساخته شد: پروژه‌ی Gradle، workflow، امضا، اسکلت «سلام»، راهنما، Changelog.
- مرحله‌ی بعد: v0.2.0 هسته (Room، مدل‌ها، تقویم شمسی با تست، قالب مبلغ، فونت وزیرمتن، تم‌های پایه).

## تصمیم‌های معماری و دلیل
- **AGP 8.13.2، نه 9.x:** آخرین AGP منتشرشده 9.5 است، ولی 9.x معماری Kotlin و DSL را عوض کرده و بدون IDE خطایابی‌اش سخت است. 8.13.2 شناخته‌شده‌تر است. بعد از v1.0.0 ارتقا بررسی شود.
- **Gradle با `setup-gradle` و نسخه‌ی pin‌شده (8.14.3)** به‌جای wrapper، چون `gradle-wrapper.jar` باینری است و از چت ساخته نمی‌شود. راهنما دستور ساخت wrapper را دارد.
- **Compose بدون BOM:** نسخه‌ها مستقیم و تأییدشده از جدول رسمی Android (ui/foundation 1.9.4، material3 1.4.0).
- **DI دستی (بدون Hilt):** کاهش خطای kapt/KSP و حجم؛ برای اپ کوچک کافی است.
- **کاملاً آفلاین:** مجوز INTERNET اضافه نشده و `allowBackup=false`.
- **debug هم با keystore امضا می‌شود (اگر Secret ها باشند)** تا APK های مختلف روی هم نصب شوند. بدون Secret ها، هر ران کلید debug جدید می‌سازد.
- **جهت RTL اجباری** داخل Compose، مستقل از زبان گوشی.
- پکیج: `ir.sarresid.app` (debug با پسوند `.debug`).

## فایل‌های مهم
| فایل | کار |
|---|---|
| `gradle.properties` | تنها منبع نسخه (APP_VERSION_NAME / CODE) |
| `gradle/libs.versions.toml` | نسخه‌ی همه‌ی وابستگی‌ها |
| `app/build.gradle.kts` | تنظیم اپ، امضا، R8 |
| `.github/workflows/build.yml` | verify، debug، release |
| `scripts/check_version.py` | بررسی هم‌نسخه بودن |
| `scripts/setup_keystore.sh` | بازسازی keystore از Secret |
| `docs/Manual.html` | راهنمای کامل داخل پروژه |

## وابستگی‌ها (نسخه‌ی دقیق)
AGP 8.13.2 · Gradle 8.14.3 · Kotlin 2.2.21 (+ پلاگین compose) · compileSdk 36 · targetSdk 35 · minSdk 24 · JDK 17 (Temurin)
androidx.compose.ui/foundation 1.9.4 · material3 1.4.0 · activity-compose 1.10.1 · core-ktx 1.15.0 · junit 4.13.2
اکشن‌ها: checkout@v4، setup-java@v4، gradle/actions/setup-gradle@v4، upload-artifact@v4، softprops/action-gh-release@v2

## مشکل‌های شناخته‌شده
- **رفع‌شده در 0.1.1:** `android-actions/setup-android@v3` روی ران‌ر خطای `Failed to find package 'tools'` می‌داد. حذف شد؛ SDK روی ران‌ر از قبل هست و فقط مجوزها پذیرفته می‌شوند.
- ریپوی کاربر: `https://github.com/mohsen9939060/sarresid.git` (با HTTPS و توکن؛ در همه‌ی دستورها همین را بنویس).
- بیلد در محیط توسعه‌ی چت اجرا نشده (دسترسی به Maven ندارد)؛ اولین بیلد واقعی روی Actions انجام می‌شود.
- نسخه‌های Kotlin 2.2.21 و major اکشن‌ها از منبع رسمی تأیید نشده‌اند؛ اگر Actions ایراد گرفت لاگ را بفرست.
- فونت وزیرمتن هنوز داخل اپ نیست (Android به ttf نیاز دارد، نه woff2) و در v0.2.0 اضافه می‌شود.

## کارهای مرحله‌ی بعد (v0.2.0)
Room + مدل‌ها، تقویم جلالی با تست واحد، قالب مبلغ (تومان/ریال)، فونت، تم‌های پایه.
