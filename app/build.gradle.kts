plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.instareeelsaver"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.instareeelsaver"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"

        // Only ship ARM64 (devices); strips unused ABIs to keep APK lean for physical Nothing Phone (2a).
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
    }

    // Required so the embedded Python interpreter and FFmpeg binaries are extracted to disk
    // and can be executed at runtime (they cannot run from a compressed zip entry).
    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false // ProGuard rules added only when a build error requires them
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    // AndroidX core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)

    // Background execution
    implementation(libs.androidx.work.runtime.ktx)

    // On-device video extraction engine — v0.18.1 (Maven Central, Apache-2.0)
    // No lighter alternative: youtubedl-android is the only on-device yt-dlp wrapper for Android.
    implementation(libs.youtubedl.android.library)
    implementation(libs.youtubedl.android.ffmpeg)

    // Nothing Phone Glyph SDK
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar", "*.aar"))))

    // Unit testing — pure JVM, no Android framework needed for InstagramUrlExtractor
    testImplementation(libs.junit)
}
