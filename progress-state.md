# InSave — Progress State

> Auto-updated at every gate commit. Tracks decisions, changes, and verification status on branch `remake/insave`.

---

## Remake Decisions

| Decision | Value |
|----------|-------|
| App Name | `InSave` (icon preserved from `app_icon_source.png` & mipmaps) |
| Package ID | `com.insave` |
| Min / Target SDK | `29` (Android 10) / `34` (Android 14) |
| ABI | `arm64-v8a` |
| Glyph Support | Included (`app/libs/glyph-matrix-sdk-2.0.aar`), fixed visibility & threading |
| Git Strategy | New branch `remake/insave` (`main` untouched as backup) |
| Primary Bug Addressed | Silent download failures ("not able to download") — real errors now captured & displayed |

---

## Gate Status

| Gate | Description | Status |
|------|-------------|--------|
| **Gate 1** | Docs updated & old `com.instareeelsaver` code removed on `remake/insave` | ✅ Complete |
| **Gate 2** | Gradle config, manifest (`<queries>`), monochrome icon, layouts/strings | ✅ Complete |
| **Gate 3** | Extractors, sanitizers, preferences, `ShareReceiverActivity` & unit tests | ⏳ Pending |
| **Gate 4** | `EngineInitializer`, `MediaStoreHelper`, `GlyphProgressHelper`, `DownloadWorker` | ⏳ Pending |
| **Gate 5** | `InSaveApp`, `SettingsActivity`, unit tests & `app-debug.apk` build | ⏳ Pending |

---

## Session Log

### 2026-12-20 — Gate 2: Gradle, Manifest & Resources
- Configured `settings.gradle.kts`, `gradle/libs.versions.toml`, and `app/build.gradle.kts` (`com.insave`, `minSdk = 29`, `targetSdk = 34`, `arm64-v8a`, `lifecycle-runtime-ktx:2.7.0`, `youtubedl-android:0.18.1`).
- Preserved `gradle.properties` (`D:/gradle-home`).
- Rewrote `AndroidManifest.xml` with `<queries>` for `com.nothing.thirdparty`, no `WRITE_EXTERNAL_STORAGE`, `android:allowBackup="false"`, and `dataSync` foreground service.
- Added monochrome vector notification icon `ic_stat_download.xml` and updated `strings.xml`, `themes.xml`, and `activity_settings.xml`.

### 2026-12-20 — Gate 1: Docs & Branch Reset
- Created branch `remake/insave` from `main`.
- Removed old `com.instareeelsaver` Kotlin source and unit test files.
- Preserved `app_icon_source.png`, launcher mipmaps, and `app/libs/glyph-matrix-sdk-2.0.aar`.
- Rewrote `AGENTS.md`, `spec.md`, and `progress-state.md` for **InSave** (`com.insave`, `minSdk = 29`).
- Verified latest stable `youtubedl-android` on Maven Central is `0.18.1` (`io.github.junkfood02.youtubedl-android`).
