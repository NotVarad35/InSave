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
| **Gate 3** | Extractors, sanitizers, preferences, `ShareReceiverActivity` & unit tests | ✅ Complete |
| **Gate 4** | `EngineInitializer`, `MediaStoreHelper`, `GlyphProgressHelper`, `DownloadWorker` | ✅ Complete |
| **Gate 5** | `InSaveApp`, `SettingsActivity`, unit tests & `InSave-v2.0.0.apk` build | ✅ Complete |
| **Gate 6** | Phone (2a) Channel C Glyph fix, APK rename, docs & v2.0.0 release | ✅ Complete |

---

## Session Log

### 2026-12-20 — Docs: Screenshots Added
- Added renamed screenshots to `docs/screenshots/share-sheet.png` and `docs/screenshots/settings.png`.
- Embedded screenshots in `README.md`.

### 2026-12-20 — Gate 6: Glyph Channel C Fix, APK Rename & Release Prep
- Verified on physical Nothing Phone (2a): downloads work and Channel A completion flash fires; Channel C progress bar did not light up using `displayProgress()`.
- Fixed `GlyphProgressHelper.kt` to drive Phone (2a) / (2a) Plus Channel C (`C_1`..`C_24`) directly via `toggle()` (the same verified IPC path as Channel A), show an initial `C_1` segment immediately on service connect, deduplicate unchanged segment counts, and hold `100%` for `200 ms` before flashing Channel A.
- Updated `DownloadWorker.kt` to send unthrottled progress values to `GlyphProgressHelper` and fall back to parsing `%` from yt-dlp output lines when `progress <= 0f`.
- Configured `app/build.gradle.kts` to output `InSave-v2.0.0.apk`.
- Added `README.md`, updated `spec.md` and `progress-state.md`.

### 2026-12-20 — Gate 5: Application, Settings UI & Build Check
- Added `InSaveApp.kt` (notification channel only; no main-thread native extraction).
- Added `SettingsActivity.kt` (subfolder editor + live preview, `POST_NOTIFICATIONS` request on API 33+, `lifecycleScope` + `EngineInitializer` `yt-dlp` updater, last-error display with Copy and Clear buttons).
- Ran static hygiene check: zero `Log.d`/`Log.v`/`println`/`TODO` hits across `app/src`.
- Installed Android SDK command-line tools, `platform-tools`, `platforms;android-34`, and `build-tools;34.0.0` in `D:\andsda` (`local.properties` updated, gitignored).
- Ran `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon`: `BUILD SUCCESSFUL` on first build!
  - `FileNameSanitizerTest`: 7/7 passed
  - `InstagramUrlExtractorTest`: 7/7 passed
  - `ShareIntentParserTest`: 3/3 passed
  - Total: **17/17 passed, 0 failures**
  - Built APK: `app/build/outputs/apk/debug/app-debug.apk` (**61.58 MB**, `arm64-v8a`)

### 2026-12-20 — Gate 4: Engine, MediaStore, Glyph & Worker
- Added `EngineInitializer.kt` (Mutex-guarded lazy `YoutubeDL` + `FFmpeg` init on `Dispatchers.IO`, reports real init failures).
- Added `MediaStoreHelper.kt` (pure API 29+ scoped `MediaStore`, deletes `IS_PENDING = 1` rows on null stream, checks `update()`).
- Added `GlyphProgressHelper.kt` (API-33+ guard, `@Volatile` + `synchronized` state, `delay()` instead of `Thread.sleep()`).
- Added `DownloadWorker.kt` (per-work temp dir and notification ID, throttled progress, monochrome icon, `--no-playlist`, format fallback, real error reporting with `last_error` persistence, proper `CancellationException` rethrow).

### 2026-12-20 — Gate 3: Utilities, Share Receiver & Unit Tests
- Added `InstagramUrlExtractor.kt` (supports `www.`/`m.`, trims trailing prose punctuation, extracts clean shortcode).
- Added `FileNameSanitizer.kt` (case-insensitive `.mp4` stripping before trimming, `NA` placeholder cleanup, traversal-safe subfolder, default `"InSave"`).
- Added `ShareIntentParser.kt` (accepts `text/plain` with optional charset parameters; pure JVM testable).
- Added `SettingsPreferences.kt` (persists subfolder and `last_error`).
- Added `ShareReceiverActivity.kt` (extends platform `Activity` with `Theme.NoDisplay`, safe WorkManager enqueue).
- Added unit tests: `InstagramUrlExtractorTest.kt`, `FileNameSanitizerTest.kt`, `ShareIntentParserTest.kt`.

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
