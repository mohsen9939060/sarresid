plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// نسخه از gradle.properties خوانده می‌شود (تنها منبع حقیقت)
val appVersionName: String = providers.gradleProperty("APP_VERSION_NAME").get()
val appVersionCode: Int = providers.gradleProperty("APP_VERSION_CODE").get().toInt()

// اطلاعات امضا فقط از متغیرهای محیطی می‌آید (در GitHub Actions از Secrets).
// اگر نبود، بیلد debug همچنان با کلید پیش‌فرض کار می‌کند.
val keystorePath: String = System.getenv("KEYSTORE_FILE").orEmpty()
val keystorePassword: String = System.getenv("KEYSTORE_PASSWORD").orEmpty()
val keyAliasName: String = System.getenv("KEY_ALIAS").orEmpty()
val keyPasswordValue: String = System.getenv("KEY_PASSWORD").orEmpty()
val hasReleaseSigning: Boolean =
    keystorePath.isNotBlank() &&
        file(keystorePath).exists() &&
        keystorePassword.isNotBlank() &&
        keyAliasName.isNotBlank() &&
        keyPasswordValue.isNotBlank()

android {
    namespace = "ir.sarresid.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "ir.sarresid.app"
        minSdk = 24
        targetSdk = 35
        versionCode = appVersionCode
        versionName = appVersionName
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = keystorePassword
                keyAlias = keyAliasName
                keyPassword = keyPasswordValue
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            // اگر keystore داریم، debug هم با همان امضا می‌شود تا APK های مختلف روی هم نصب شوند.
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.work.runtime.ktx)

    testImplementation(libs.junit)
}
