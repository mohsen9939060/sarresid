// پلاگین‌ها فقط اینجا اعلام می‌شوند و در ماژول app فعال می‌شوند.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.ksp) apply false
}
