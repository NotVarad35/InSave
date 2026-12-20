plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.insave"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.insave"
        minSdk = 29
        targetSdk = 34
        versionCode = 1
        versionName = "2.0.0"

        // Ship ARM64 only to keep APK slim for modern physical devices (Nothing Phone 2a).
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
    }

    // Embedded Python interpreter and FFmpeg binaries must be extracted to disk to execute.
    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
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

    applicationVariants.all {
        val variantName = name
        val version = versionName
        outputs.all {
            val output = this as com.android.build.gradle.internal.api.BaseVariantOutputImpl
            output.outputFileName = if (variantName == "debug") {
                "InSave-v${version}.apk"
            } else {
                "InSave-v${version}-${variantName}.apk"
            }
        }
    }
}

dependencies {
    // AndroidX core & UI (versions pinned in gradle/libs.versions.toml, Apache-2.0)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Background execution (Apache-2.0)
    implementation(libs.androidx.work.runtime.ktx)

    // On-device video extraction — v0.18.1 (Maven Central, Apache-2.0)
    // Only maintained on-device yt-dlp + FFmpeg wrapper for Android.
    implementation(libs.youtubedl.android.library)
    implementation(libs.youtubedl.android.ffmpeg)

    // Nothing Phone Glyph SDK (local AAR in app/libs/)
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar", "*.aar"))))

    // Unit testing — pure JVM (EPL-1.0)
    testImplementation(libs.junit)
}
