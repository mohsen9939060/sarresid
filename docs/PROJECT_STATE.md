---
version: 0.7.0
stage: v0.7.0 - تم‌ها، تنظیمات، قفل و حریم خصوصی
---

# وضعیت پروژه‌ی «سررسید»

این فایل حافظه‌ی پروژه بین چت‌هاست. در چت تازه اول فقط همین را بخوان، بعد فقط فایل‌های لازم مرحله‌ی بعد را باز کن.

## نسخه و مرحله‌ی فعلی
- نسخه: 0.7.0 (versionCode 700). فرمول: MAJOR*10000 + MINOR*100 + PATCH.
- ساخته‌شده: v0.1.x زیرساخت و CI (روی Actions و گوشی تأیید شد)، v0.2.x هسته (Room، تقویم جلالی، مبلغ، فونت، پالت)، v0.3.0 صفحه‌ی اصلی و فرم، v0.4.0 تقویم ماهانه و جزئیات روز (روی Actions و گوشی تأیید شد)، v0.5.0 هشدارها (الف) (تأیید شد؛ هشدار روی گوشی کاربر آمد)، **v0.5.1 هشدارها (ب) (دکمه‌های اعلان و راهنمای باتری)، **v0.6.0 گزارش و نمودارها (تأیید شد)، **v0.7.0 تم‌ها، تنظیمات، قفل** (کد اندرویدی هنوز گزارش نشده).
- مرحله‌ی بعد: **v0.8.0** پشتیبان‌گیری JSON (خروجی/ورودی سررسیدها و تنظیمات؛ فایل با Storage Access Framework `ACTION_CREATE_DOCUMENT`/`OPEN_DOCUMENT` بدون مجوز ذخیره‌سازی) و ویجت صفحه‌ی اصلی (AppWidgetProvider یا Glance؛ Glance را فقط با نسخه‌ی تأییدشده از منبع رسمی بگیر). ویجت باید به «مخفی‌کردن مبلغ» و قفل احترام بگذارد.
- کاربر: مکالمه فارسی؛ ریپو `https://github.com/mohsen9939060/sarresid.git` (HTTPS با توکن؛ در دستورها همین را بنویس)؛ سیستم Ubuntu؛ فعلاً Secret های امضا گذاشته نشده (عمداً؛ آخر کار) و هر بار اپ را پاک و نصب می‌کند.

## تصمیم‌های معماری و دلیل
- **AGP 8.13.2، نه 9.x:** 9.x معماری Kotlin/DSL را عوض کرده و بدون IDE خطایابی‌اش سخت است. بعد از v1.0.0 ارتقا بررسی شود.
- **Gradle با `setup-gradle` و نسخه‌ی pin‌شده 8.14.3** (بدون wrapper، چون jar باینری است).
- **setup-android حذف شد (0.1.1):** روی ران‌رهای فعلی خطای `Failed to find package 'tools'`؛ SDK از قبل نصب است و فقط `sdkmanager --licenses` اجرا می‌شود.
- **Compose بدون BOM**، نسخه‌ی مستقیم (ui/foundation 1.9.4، material3 1.4.0).
- **DI دستی (بدون Hilt):** `SarresidApp` دیتابیس و Repository را می‌سازد.
- **مبلغ:** همیشه به **ریال** و `Long` در دیتابیس؛ نمایش تومان (÷۱۰) یا ریال فقط در `MoneyFormat`.
- **تاریخ:** در دیتابیس `epochDay` (روز از 1970-01-01) و بدون java.time (minSdk 24). تبدیل جلالی فقط هنگام نمایش.
- **تقویم جلالی:** قاعده‌ی ۳۳ ساله (الگوریتم jalaali-js). با کتابخانه‌ی نجومی مستقل `convertdate` برای نوروز همه‌ی سال‌های ۱۳۰۰–۱۵۰۲ و ۱۵۰۰ روز تصادفی از ۱۳۰۰–۱۵۰۰ مقایسه شد و یکی بود. بازه‌ی تضمین‌شده: ۱۳۰۰–۱۵۰۰. ۱ فروردین ۱۴۰۵ = 2026-03-21؛ امروز نوشتن: دوشنبه ۱۶ آذر ۱۴۰۵ = 2026-12-07.
- **Room 2.8.4 + KSP 2.3.3** (نه kapt). `exportSchema=false` تا v0.8.0؛ از اولین انتشار بازار به بعد باید Migration نوشت.
- **enum های دیتابیس** با نامشان ذخیره می‌شوند؛ نام موجودها را هرگز عوض نکن. `labelFa` برچسب فارسی است (اپ فقط فارسی است، پس در کد مانده).
- **فونت وزیرمتن 33.0.3** ttf از npm (Regular/Medium/Bold) در `res/font` + مجوز OFL در `docs/licenses`.
- **پالت‌ها:** `Palettes.kt` (نیلی روشن، شب تیره)؛ انتخاب کاربر و ۵ پالت در v0.7.0. فعلاً از تم سیستم پیروی می‌کند.
- **کاملاً آفلاین:** مجوز INTERNET نیست؛ `allowBackup=false`.
- **جهت RTL** داخل Compose اجباری است.
- پکیج: `ir.sarresid.app` (debug با پسوند `.debug`). debug هم اگر Secret ها باشند با همان keystore امضا می‌شود.
- **UI بدون Navigation library:** `AppRoot` با `Crossfade` بین `HomeScreen` و `DueFormScreen` عوض می‌کند؛ وجود فرم = `DueViewModel.form != null`. فرم در ViewModel می‌ماند (با چرخش صفحه نمی‌پرد، با kill پردازش می‌پرد). `BackHandler` فرم را می‌بندد.
- **ویجت‌های پایدار:** عمداً `FilterChip/AssistChip/TopAppBar/FlowRow/Card(onClick)` استفاده نشده (آزمایشی یا نامطمئن)؛ `ChoiceChip` و `ClickableCard` خودمان با `clickable` ساخته شده‌اند. آیکن Material نیست (متن ▶ ◀ + −).
- **جمع‌ها:** فقط `PAY` فعال؛ هفته = امروز تا ۶ روز بعد؛ ماه = ماه جلالی؛ فوریت: <0 عقب‌افتاده، 0 امروز، ≤3 SOON، ≤7 هفته، بقیه بعداً.
- **پرداخت شد:** قسط +۱ و ماه بعد (آخرین قسط → PAID)؛ تکراری → نوبت بعد؛ بدون تکرار → PAID. تکرار ماهانه روز ماه را فقط clamp می‌کند (۳۱ شهریور → ۳۰ مهر و می‌ماند ۳۰).
- **نوبت‌های پیش‌بینی‌شده:** فقط نوبت فعلی در دیتابیس است؛ `DueOccurrences.inRange` نوبت‌های بعدی را (تا ۴۰۰ گام) از قاعده‌ی تکرار می‌سازد (قسط: به‌اندازه‌ی باقی‌مانده، ماه‌به‌ماه). تقویم و جمع‌های هفته/ماه هر دو از آن می‌خوانند؛ «عقب‌افتاده» فقط نوبت ثبت‌شده.
- **تب‌ها:** `AppRoot` یک `Scaffold` با `NavigationBar` (خانه/تقویم) و FAB دارد؛ وضعیت تب، ماه و روز انتخابی با `rememberSaveable` می‌ماند؛ دیالوگ «پرداخت شد» در AppRoot مشترک است؛ `HomeScreen` و `CalendarScreen` فقط `contentPadding` می‌گیرند.
- **هشدارها:** `AlertPlanner` (خالص، تست‌شده) برای هر سررسید فعال هشدار «روز سررسید» (مگر remindDaysBefore = -1) و «زودهنگام N روز قبل» (N>0) می‌سازد؛ `AlertEngine` اعلان‌های رسیده را می‌فرستد، کلید هشدار را در SharedPreferences ثبت می‌کند و **یک** آلارم برای نزدیک‌ترین هشدار می‌گذارد (دقیق اگر `canScheduleExactAlarms` وگرنه `setAndAllowWhileIdle`). تور ایمنی `AlertWorker` هر ۶ ساعت، `BootReceiver` برای ریبوت/به‌روزرسانی/تغییر ساعت. `catchUp=true` (آلارم، ریبوت، worker، شروع اپ) هشدارهای ≤۳۶ ساعت گذشته را هم اعلان می‌کند؛ `catchUp=false` (ویرایش کاربر) فقط ثبت می‌کند. بدون اجازه‌ی اعلان، هشدار «انجام‌شده» ثبت نمی‌شود.
- **دکمه‌های اعلان:** `AlertActionReceiver` (exported=false) با دو اکشن `MARK_PAID` و `SNOOZE`؛ PendingIntent با requestCode یکتا (`notificationId*2` و `+1`). snooze = فردا در ساعت ارسال (`AlertPlanner.snoozeTriggerMillis`)؛ بعد از ارسال/پرداخت/حذف پاک می‌شود. «پرداخت شد» از اعلان بدون تأیید است.
- **راهنمای باتری:** `BatteryGuide` (تشخیص برند از `Build.MANUFACTURER` و متن مراحل؛ متن‌ها از دانش عمومی نوشته شده و روی همه‌ی مدل‌ها تأیید نشده) + `AlertPermissions.isIgnoringBatteryOptimizations` و `ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS` (بدون مجوز ویژه).
- **گزارش‌ها:** `Reports` (خالص، تست‌شده) روی سررسیدهای ACTIVE و `DueOccurrences` کار می‌کند؛ فقط PAY؛ «بار مالی» است نه «پرداخت انجام‌شده» (تاریخچه‌ی پرداخت ذخیره نمی‌شود؛ برای آن جدول `payments` و مایگریشن Room لازم است). نمودارها با Canvas در `ui/report/Charts.kt` (`DonutChart`, `BarChart`؛ در RTL میله‌ی اول سمت راست). رنگ دسته‌ها ثابت (`CategoryColors.kt`). تب سوم نوار پایین؛ FAB در تب گزارش پنهان است.
- **تم:** `ThemeSpecs` (خالص؛ ۱۵ رنگ ARGB) ← `Palettes` (ColorScheme؛ secondary*=primary*، surfaceContainer*=surface/surfaceVariant). تست WCAG برای هر تم (onBackground/background ≥7، onSurface/surface ≥7، بقیه ≥4.5، outline ≥3). تنظیم `theme_id` = `auto` یا شناسه؛ auto → نیلی/شب. `SarresidTheme(themeId)`. رنگ‌های فوریت و دسته ثابت‌اند (نه وابسته به تم)؛ روشن/تیره بودن فوریت از luminance پس‌زمینه.
- **قفل:** `PinHasher` (PBKDF2WithHmacSHA1، ۲۰k دور، نمک ۱۶ بایت، hex) + `LockPolicy` (قفل بعد از ۰/۳۰/۶۰/۳۰۰ ثانیه؛ انتظار ۳۰/۶۰/۳۰۰/۹۰۰ ثانیه از پین پنجم؛ شمارنده در SharedPreferences ماندگار). حالت قفل در ViewModel (`locked`)؛ `MainActivity.onStart/onStop` (بدون چرخش صفحه) `onAppReturned/onAppLeft` را صدا می‌زند. اثر انگشت: `android.hardware.biometrics.BiometricPrompt` (API 30+) نه androidx.biometric (به FragmentActivity نیاز دارد و با activity 1.10 تداخل دارد). دکمه‌های اعلان قفل را دور می‌زنند (طراحی آگاهانه، مستند شده).
- **مخفی‌کردن مبلغ:** `LocalHideAmounts` + `amountText/compactAmountText` (در `ui/components/MoneyText.kt`)؛ در UI هرگز `MoneyFormat.format` را مستقیم صدا نزن (به‌جز فرم). اعلان‌ها: `AlertText.build(..., hideAmounts)`.
- **FLAG_SECURE** از تنظیم `block_screenshots` در `SideEffect` MainActivity.
- **بدون Room migration:** `remindDaysBefore = -1` یعنی بدون هشدار (ستون جدید لازم نشد). snooze در SharedPreferences (`"id:millis"`).
- **اجازه‌ها:** POST_NOTIFICATIONS (زمان اجرا، Android 13+)، SCHEDULE_EXACT_ALARM (تنظیمات ویژه)، RECEIVE_BOOT_COMPLETED. صفحه‌ی «هشدارها» با `resumeTick` (MainActivity.onResume) وضعیت را تازه می‌کند.
- **تنظیمات:** `SettingsStore` (SharedPreferences) فقط واحد تومان/ریال را نگه می‌دارد.

## فایل‌های مهم
| فایل | کار |
|---|---|
| `gradle.properties` | تنها منبع نسخه (APP_VERSION_NAME / CODE) |
| `gradle/libs.versions.toml` | نسخه‌ی همه‌ی وابستگی‌ها |
| `app/build.gradle.kts` | تنظیم اپ، امضا، R8، Room/KSP |
| `.github/workflows/build.yml` | verify، debug، release |
| `scripts/check_version.py` | بررسی هم‌نسخه بودن (gradle.properties، Manual، CHANGELOG، این فایل) |
| `app/.../core/` | GregorianMath، JalaliCalendar، PersianDigits، MoneyFormat، Clock، DueTiming، DueLogic، DueSummary، DueTemplates، DueForm، DueOccurrences، CalendarGrid، AlertPlanner، AlertText، BatteryGuide، Reports، ThemeSpecs+Contrast، PinHasher، LockPolicy (بدون Android) |
| `app/.../alerts/` | NotificationHelper، AlarmScheduler، AlertEngine، AlarmReceiver، AlertActionReceiver، BootReceiver، AlertWorker/AlertWork، AlertPermissions |
| `app/.../ui/` | AppRoot، DueViewModel، home/HomeScreen، calendar/CalendarScreen، report/ReportScreen+Charts، settings/SettingsScreen، lock/LockScreen+BiometricHelper، form/DueFormScreen، components/ (ChoiceChip، ClickableCard، JalaliDatePickerDialog، PayConfirmDialog) |
| `app/.../data/` | Enums، DueEntity، DueDao، AppDatabase، DueRepository |
| `app/.../ui/theme/` | Theme، Palettes (از ThemeSpecs)، Type، UrgencyColors، CategoryColors |
| `app/src/test/.../core/` | ۱۰۱ تست واحد (تقویم، مبلغ، ارقام، ساعت، فوریت، جمع‌ها، پرداخت شد، فرم، قالب‌ها، شبکه‌ی ماه، نوبت‌های پیش‌بینی‌شده) |
| `docs/Manual.html` | راهنمای کامل داخل پروژه (با `tools/build_manual` در چت ساخته می‌شود) |

## وابستگی‌ها (نسخه‌ی دقیق)
WorkManager 2.11.2 · AGP 8.13.2 · Gradle 8.14.3 · Kotlin 2.2.21 (+ پلاگین compose) · KSP 2.3.3 · compileSdk 36 · targetSdk 35 · minSdk 24 · JDK 17 (Temurin)
androidx.compose.ui/foundation 1.9.4 · material3 1.4.0 · activity-compose 1.10.1 · core-ktx 1.15.0 · room 2.8.4 · junit 4.13.2
اکشن‌ها: checkout@v4، setup-java@v4، gradle/actions/setup-gradle@v4، upload-artifact@v4، softprops/action-gh-release@v2

## نحوه‌ی کار در چت (برای چت بعدی)
- چت ابزار کد دارد و می‌تواند **کامپایلر Kotlin 2.2.21 را از GitHub Releases دانلود کند** (`kotlin-compiler-2.2.21.zip`) و منطق خالص (`core/`) و تست‌هایش را با stub ی JUnit محلی اجرا کند. Maven/Google مخزن در دسترس نیست، پس Compose/Room/Gradle فقط روی Actions کامپایل می‌شوند.
- کامپایل با kotlinc اول بار ۱ تا ۲ دقیقه طول می‌کشد؛ در پس‌زمینه با `timeout` اجرا شود.
- راهنما با اسکریپت پایتون از الگوی کاربر (`Manual.html` آپلودشده) ساخته می‌شود: رنگ تأکید hsl(252,…)، کلید localStorage `sarresid-manual-v1`، متای `app-version`. در چت تازه اگر الگو دوباره آپلود نشد، `docs/Manual.html` همین پروژه را مستقیم ویرایش کن (فونت base64 داخلش است؛ هنگام خواندن، base64 را حذف کن).

## مشکل‌های شناخته‌شده
- **v0.7.0 هنوز روی Actions/گوشی امتحان نشده** (تا v0.6.0 تأیید شده). ریسک‌ها: ColorScheme با `surfaceContainer*`، `SystemBarStyle`/`enableEdgeToEdge(statusBarStyle=...)`، `BiometricPrompt.Builder` (API 30)، `when(flow)` روی enum nullable در SettingsScreen، و `else Crossfade(...)` در AppRoot. ریسک v0.6.0: `Canvas`/`drawArc`/`drawRoundRect` و `Modifier.align` داخل `ReportCard` (ColumnScope). ریسک‌ها: `Result` در `AlertWorker` (اگر ابهام با kotlin.Result شد، `ListenableWorker.Result` بنویس)، `viewModelScope`، رفتار آلارم دقیق روی Android 14/15، و کشته‌شدن آلارم روی گوشی‌های MIUI/HyperOS/Huawei.
- **v0.3.0 هنوز روی Actions امتحان نشده.** کد Compose/ViewModel در چت کامپایل نمی‌شود. بررسی‌گر ایمپورت دستی (اسکریپت داخل چت) چیزی کم ندید، ولی خطای کامپایل محتمل است؛ لاگ را بخواه.
- ریسک‌های شناخته‌شده: `viewModelScope`/`ViewModel` از وابستگی انتقالی `activity-compose` می‌آیند (اگر `Unresolved reference viewModelScope` آمد، `androidx.lifecycle:lifecycle-viewmodel-ktx` اضافه شود)؛ `ExtendedFloatingActionButton(onClick){}` و `supportingText = if (...) {{...}} else null` اگر خطا دادند اصلاح شود.
- **رفع‌شده در 0.2.2:** فایل تکراری `Palette.kt` در کنار `Palettes.kt` (Redeclaration). `check_version.py` حالا تعریف تکراری نوع را می‌گیرد. KSP/Room و منابع در بیلد قبلی بدون خطا اجرا شدند.
- **رفع‌شده در 0.2.1:** خط `alias(libs.plugins.ksp) apply false` در `build.gradle.kts` ریشه تکراری بود (خطای Gradle: already requested). `check_version.py` حالا چنین تکراری را می‌گیرد.
- درس: بعد از هر ویرایش اسکریپت Gradle با ابزار، فایل کامل را بخوان و تکرار را بررسی کن؛ بیلد در چت اجرا نمی‌شود.
- Room/Compose این نسخه (v0.2.0) هنوز روی Actions کامپایل نشده؛ اولین بیلد واقعی خطای احتمالی را نشان می‌دهد (به‌خصوص KSP 2.3.3 با AGP 8.13.2 و Kotlin 2.2.21).
- تستی برای Room (instrumented) نیست؛ نیاز به شبیه‌ساز دارد. با صفحه‌ی «بررسی هسته» دستی تست می‌شود.
- تعطیلات رسمی در تقویم نیست (بعداً با جدول ثابت).

## کارهای مرحله‌ی بعد (v0.3.0)
صفحه‌ی اصلی (لیست سررسیدها: امروز، این هفته، عقب‌افتاده)، افزودن/ویرایش سررسید با قالب‌ها (چک، قسط، اجاره، شارژ، قبض، بیمه، اشتراک)، انتخاب‌گر تاریخ جلالی، ورودی مبلغ با `MoneyFormat.parseToRial`، علامت‌گذاری پرداخت‌شده، ViewModel + StateFlow (بدون Hilt).
