# InstaReelSaver — Progress State

> Auto-updated at every gate commit. Tracks every action taken, decision made, and file created.

---

## Session Log

### 2026-11-13 — App Rebranding & Custom Icon (InSave)

| # | Action | Status |
|---|--------|--------|
| 1 | Saved source icon image to project root `app_icon_source.png` | ✅ Done |
| 2 | Updated app label and settings title to `InSave` in `strings.xml` | ✅ Done |
| 3 | Generated high-resolution square `ic_launcher.png` and circular `ic_launcher_round.png` across all densities (`mdpi`, `hdpi`, `xhdpi`, `xxhdpi`, `xxxhdpi`) | ✅ Done |
| 4 | Rebuilt and verified with `testDebugUnitTest` and `assembleDebug` | ✅ Done |
| 5 | Stream-installed updated `app-debug.apk` directly to Nothing Phone (2a) via ADB | ✅ Done |

---

### 2026-11-13 — Gate 7: Nothing Phone (2a) Glyph Interface & APK Slimming

| # | Action | Status |
|---|--------|--------|
| 1 | Updated `app/build.gradle.kts` — Restricted `abiFilters` to `["arm64-v8a"]`, dropping `x86_64` to halve APK size | ✅ Done |
| 2 | Added Nothing `glyph-matrix-sdk-2.0.aar` to `app/libs/` and added fileTree dependency in `app/build.gradle.kts` | ✅ Done |
| 3 | Added `com.nothing.ketchum.permission.ENABLE` and test `NothingKey` metadata to `AndroidManifest.xml` | ✅ Done |
| 4 | Created `GlyphProgressHelper.kt` — Manages GlyphManager session, Phone (2a) registration (`DEVICE_23111`/`DEVICE_23113`), Channel C progress updates, Channel A flash, and safe shutdown wrapped in `runCatching` | ✅ Done |
| 5 | Updated `DownloadWorker.kt` — Integrated `GlyphProgressHelper` progress updates, Channel A completion flash, and cleanup in `finally` | ✅ Done |
| 6 | Verified zero debug logs (`Log.d`/`Log.v`/`println`) across merged code | ✅ Done |

---

### 2026-11-13 — Gate 6: Final Polish & APK Build

| # | Action | Status |
|---|--------|--------|
| 1 | Updated `SettingsActivity.kt` — Request `Manifest.permission.POST_NOTIFICATIONS` runtime permission on Android 13+ (API 33+) | ✅ Done |
| 2 | Added "Update Extractor (yt-dlp)" button to `SettingsActivity` & `activity_settings.xml` running `updateYoutubeDL(STABLE)` in background coroutine with Toast status | ✅ Done |
| 3 | Added extractor update string resources to `strings.xml` | ✅ Done |
| 4 | Installed Android SDK Platform 34, Build-Tools 34, and accepted all licenses in `D:\android-sdk` | ✅ Done |
| 5 | Relocated all Gradle caches and daemons to `D:\gradle-home` (44+ GB free space) | ✅ Done |
| 6 | Executed `./gradlew testDebugUnitTest` — 33 tests passed across 3 test suites, 0 failures | ✅ Done |
| 7 | Executed `./gradlew assembleDebug` — `BUILD SUCCESSFUL`, produced `app-debug.apk` (106 MB) | ✅ Done |
| 8 | Committed `feat: Gate 6 — final polish, passing test suite & app-debug.apk generation` | ✅ Done |

---

### 2026-11-13 — Gate 5: Custom Filenames & Configurable Download Folder

| # | Action | Status |
|---|--------|--------|
| 1 | Created `FileNameSanitizer.kt` — Sanitizes illegal filesystem chars, newlines, handles blank caption fallbacks (`<id>-<uploader>.mp4`), strips subfolder slashes | ✅ Done |
| 2 | Created `SettingsPreferences.kt` — Manages subfolder preference via `SharedPreferences` (default `InstaReelSaver`) | ✅ Done |
| 3 | Created `SettingsActivity.kt` + `activity_settings.xml` — Launcher activity allowing user to view and edit target Movies/ subfolder | ✅ Done |
| 4 | Registered `SettingsActivity` with `MAIN` / `LAUNCHER` in `AndroidManifest.xml` | ✅ Done |
| 5 | Updated `DownloadWorker.kt` — Updated `-o` template to `%(title).50B-%(uploader,uploader_id)s.%(ext)s` and applied `FileNameSanitizer` before gallery save | ✅ Done |
| 6 | Updated `MediaStoreHelper.kt` — Dynamically reads configured subfolder from `SettingsPreferences` | ✅ Done |
| 7 | Created `FileNameSanitizerTest.kt` — 10 unit tests covering illegal chars, newlines, empty fallbacks, and folder trimming | ✅ Done |
| 8 | Committed `feat: Gate 5 — custom filenames and configurable download folder` | ✅ Done |

---

### 2026-11-13 — Gate 4: Background DownloadWorker & MediaStore Gallery Saving

| # | Action | Status |
|---|--------|--------|
| 1 | Created `InstaReelSaverApp.kt` — Application class initializing `YoutubeDL`, `FFmpeg`, and `download_progress` NotificationChannel | ✅ Done |
| 2 | Created `MediaStoreHelper.kt` — Public gallery video persistence using `MediaStore.Video.Media` (`Movies/InstaReelSaver`) with `IS_PENDING` and legacy fallback | ✅ Done |
| 3 | Created `DownloadWorker.kt` — `CoroutineWorker` running in Foreground Service (`DATA_SYNC`), executes yt-dlp `-f "bestvideo+bestaudio/best" --merge-output-format mp4`, shows progress notifications, saves to gallery, cleans temp cache | ✅ Done |
| 4 | Updated `ShareReceiverActivity.kt` — Wired to enqueue `DownloadWorker` with `extra_download_url` via WorkManager, removed TODOs | ✅ Done |
| 5 | Updated `strings.xml` — Added notification string resources | ✅ Done |
| 6 | Verified zero debug logs (`Log.d`/`Log.v`/`println`) and verified spec alignment | ✅ Done |
| 7 | Committed `feat: Gate 4 — DownloadWorker with yt-dlp & MediaStore gallery storage` | ✅ Done |

---

### 2026-11-13 — Gate 3: Invisible ShareReceiverActivity & URL Validation

| # | Action | Status |
|---|--------|--------|
| 1 | Created `InstagramUrlExtractor.kt` — pure Kotlin helper parsing `/reel/`, `/reels/`, `/p/`, `/tv/` URLs | ✅ Done |
| 2 | Created `ShareReceiverActivity.kt` — zero-UI receiver with `Theme.NoDisplay`, Toast feedback, finish() | ✅ Done |
| 3 | Created `InstagramUrlExtractorTest.kt` — 18 unit tests covering all URL formats, captions, edge cases | ✅ Done |
| 4 | Created `ShareReceiverActivityTest.kt` — URL extraction and intent edge cases | ✅ Done |
| 5 | Added `junit:4.13.2` to `libs.versions.toml` and `app/build.gradle.kts` | ✅ Done |
| 6 | Verified regex and extraction across 15 test assertions | ✅ Done |
| 7 | Committed `feat: Gate 3 — ShareReceiverActivity & URL extraction unit tests` | ✅ Done |

---

### 2026-11-13 — Gate 2: Gradle & Manifest Setup

| # | Action | Status |
|---|--------|--------|
| 1 | Discovered `youtubedl-android` v0.16.0+ is on **Maven Central** (not JitPack) | ✅ Done |
| 2 | Pinned to `0.18.1` (latest stable, Maven Central, Apache-2.0) | ✅ Done |
| 3 | Created `settings.gradle.kts` — mavenCentral + JitPack (transitive) + google | ✅ Done |
| 4 | Created `build.gradle.kts` (root) — plugin declarations only | ✅ Done |
| 5 | Created `gradle/libs.versions.toml` — version catalog | ✅ Done |
| 6 | Created `app/build.gradle.kts` — abiFilters (arm64-v8a + x86_64), `jniLibs { useLegacyPackaging = true }` | ✅ Done |
| 7 | Created `gradle/wrapper/gradle-wrapper.properties` — Gradle 8.6 | ✅ Done |
| 8 | Created `gradle.properties` — JVM heap, parallel, config-cache | ✅ Done |
| 9 | Created `app/src/main/AndroidManifest.xml` — permissions + intent-filter + `extractNativeLibs=true` | ✅ Done |
| 10 | Created `app/src/main/res/values/strings.xml` + `themes.xml` | ✅ Done |
| 11 | Created `.gitignore` | ✅ Done |
| 12 | Committed `feat: Gate 2 — Gradle deps, abiFilters, AndroidManifest` | ✅ Done |

---

### 2026-11-13 — Project Bootstrap

| # | Action | Status |
|---|--------|--------|
| 1 | `git init` in `d:\Adobe_Premiere_Pro_v23.2.0.69\New folder\i` | ✅ Done |
| 2 | Created `progress-state.md` (this file) | ✅ Done |
| 3 | Created `AGENTS.md` — core vibe-coding rules for all AI agents | ✅ Done |
| 4 | Created `GEMINI.md` — Gemini-specific coding conventions | ✅ Done |
| 5 | Created `spec.md` — full phased gate specification | ✅ Done |
| 6 | Initial commit `chore: Gate 1 — project scaffolding` | ✅ Done |

---

## Gate Status

| Gate | Description | Status |
|------|-------------|--------|
| **Gate 1** | AGENTS.md, GEMINI.md, spec.md created | ✅ **COMPLETE** |
| **Gate 2** | Gradle deps, abiFilters, Manifest permissions/intent-filter | ✅ **COMPLETE** |
| **Gate 3** | Invisible ShareReceiverActivity + URL validation test | ✅ **COMPLETE** |
| **Gate 4** | DownloadWorker (yt-dlp) + MediaStore gallery saving | ✅ **COMPLETE** |
| **Gate 5** | Custom filenames ({title}-{account}) + Configurable folder UI | ✅ **COMPLETE** |
| **Gate 6** | Notification permissions, yt-dlp updater button & APK build | ✅ **COMPLETE** |
| **Gate 7** | Nothing Phone 2a Glyph interface progress bar & arm64 APK slim | ✅ **COMPLETE** |

---

## Files Created This Session

```
i/
├── progress-state.md   ← this file
├── AGENTS.md           ← AI agent rules
├── GEMINI.md           ← Gemini-specific conventions
└── spec.md             ← phased gate specification
```

---

## Decisions & Rationale

- **Min SDK 26** — required for foreground service improvements and MediaStore API stability.
- **youtubedl-android** — 100% on-device extraction; no external API keys needed.
- **NoDisplay theme** — zero UI; app is invisible to the user, no window steals focus from Instagram.
- **WorkManager + ForegroundService** — survives process death, shows progress notification.
- **MediaStore API** — scoped storage compliant; writes directly to `Movies/InstaReelSaver`.
