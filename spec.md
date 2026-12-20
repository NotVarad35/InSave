# spec.md — InSave: Full Project Specification

> Source of truth for all gates. No gate may be implemented without user approval.

---

## Project Overview

**App Name:** InSave  
**Package ID:** `com.insave`  
**Type:** Zero-UI Android share-sheet receiver + minimal Settings launcher  
**Purpose:** When a user shares an Instagram Reel, Post, or TV URL from the Instagram app, InSave silently downloads the highest-quality `.mp4` on-device to `Movies/InSave` (or a user-configured subfolder) — no window steals focus from Instagram.

---

## Technical Stack

| Concern | Technology |
|---------|-----------|
| Language | Kotlin (100%) |
| Min SDK | 29 (Android 10) |
| Target SDK | 34 (Android 14) |
| ABI | `arm64-v8a` (slim APK) |
| Build System | Gradle (Kotlin DSL `.kts`) |
| Extraction Engine | `youtubedl-android` `0.18.1` (`library` + `ffmpeg`, Maven Central, Apache-2.0) |
| Background Execution | WorkManager `CoroutineWorker` + `dataSync` Foreground Service |
| Storage | Scoped `MediaStore.Video.Media` → `Movies/<subfolder>` (default `InSave`) |
| Share UI | Zero — `Activity` with `@android:style/Theme.NoDisplay` + Toasts only |
| Settings UI | Minimal launcher Activity (subfolder, notification permission, yt-dlp updater, last error viewer + copy) |
| Notifications | Silent channel `download_progress` (`IMPORTANCE_LOW`), monochrome small icon |
| Glyph Interface | Optional Nothing Phone (2a) Channel C progress & Channel A flash (`glyph-matrix-sdk-2.0.aar`) |

---

## Architecture Flow

```
Instagram App
     │  (Share → InSave)
     ▼
ShareReceiverActivity   [Activity, Theme.NoDisplay]
     │  1. Validates ACTION_SEND + text/plain (including charset params)
     │  2. Extracts first valid Instagram URL (/reel/, /reels/, /p/, /tv/)
     │  3. Shows Toast ("Downloading Reel…" or "Invalid Instagram link")
     │  4. Enqueues DownloadWorker via WorkManager
     │  5. finish() immediately
     ▼
DownloadWorker          [CoroutineWorker / dataSync ForegroundService]
     │  1. Uses isolated temp dir (cacheDir/downloads/<workId>) & unique notification ID
     │  2. Lazily initializes YoutubeDL + FFmpeg on Dispatchers.IO via Mutex
     │  3. Runs yt-dlp with --no-playlist, -f "bestvideo+bestaudio/best" --merge-output-format mp4
     │     (falls back to -f "best[ext=mp4]/best" if merge fails)
     │  4. Throttled notification progress + Nothing Glyph Channel C progress
     │  5. Sanitizes filename & saves via MediaStore to Movies/<subfolder>
     │  6. On success: Glyph Channel A flash, clears last error, "Saved to gallery ✓"
     │  7. On failure: saves exact error to SettingsPreferences, shows real reason in notification
     │  8. Rethrows CancellationException; always cleans temp dir + Glyph session in finally
     ▼
Device Gallery (Movies/InSave/*.mp4)
```

---

## Phased Gates

### Gate 1 — Docs & Branch Reset
- [x] Create branch `remake/insave` (preserving `main` and git history).
- [x] Remove old `com.instareeelsaver` source and test files (keep `app_icon_source.png`, mipmaps, `glyph-matrix-sdk-2.0.aar`).
- [x] Update `AGENTS.md`, `spec.md`, and `progress-state.md` for `InSave` (`com.insave`, `minSdk = 29`).

### Gate 2 — Gradle, Manifest & Resources
- [x] Configure `settings.gradle.kts` (`rootProject.name = "InSave"`) and `app/build.gradle.kts` (`namespace`/`applicationId = "com.insave"`, `minSdk = 29`, `targetSdk = 34`, `arm64-v8a`, `useLegacyPackaging = true`, pinned `youtubedl-android 0.18.1`).
- [x] Configure `AndroidManifest.xml` with `INTERNET`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_DATA_SYNC`, `POST_NOTIFICATIONS`, `com.nothing.ketchum.permission.ENABLE`, `<queries>` for `com.nothing.thirdparty`, `tools:overrideLibrary`, `SettingsActivity`, `ShareReceiverActivity` (`Theme.NoDisplay`), and `SystemForegroundService` (`dataSync`). No `WRITE_EXTERNAL_STORAGE`.
- [x] Add monochrome vector icon `res/drawable/ic_stat_download.xml`.
- [x] Update `strings.xml`, `themes.xml`, and `activity_settings.xml` (including conditional last-error card + Copy button).

### Gate 3 — Utilities, ShareReceiverActivity & Unit Tests
- [x] `InstagramUrlExtractor.kt`: matches `http(s)://(www.|m.)?instagram.com/(reel|reels|p|tv)/<id>`, preserves query params, strips trailing prose punctuation.
- [x] `FileNameSanitizer.kt`: strips `.mp4` case-insensitively before trimming punctuation, cleans `NA` segments, supports clean shortcode fallback without query strings, default folder `"InSave"`.
- [x] `SettingsPreferences.kt`: stores subfolder (`InSave`) and `last_error` string.
- [x] `ShareReceiverActivity.kt`: extends `android.app.Activity` (`Theme.NoDisplay`), accepts `text/plain` with optional parameters, enqueues `DownloadWorker`, finishes immediately.
- [x] Unit tests: `InstagramUrlExtractorTest.kt`, `FileNameSanitizerTest.kt`, `ShareIntentParserTest.kt`.

### Gate 4 — Download Engine, MediaStore, Glyph & Worker
- [x] `EngineInitializer.kt`: thread-safe (`Mutex`) lazy `YoutubeDL` + `FFmpeg` initialization on `Dispatchers.IO`.
- [x] `MediaStoreHelper.kt`: pure API 29+ `MediaStore.Video.Media` writer; cleans up `IS_PENDING = 1` rows on null stream or exception; verifies `update()` result.
- [x] `GlyphProgressHelper.kt`: API 33+ guard, `@Volatile` state across threads, `delay()` instead of `Thread.sleep()`, Phone (2a) (`23111`/`23113`) Channel C progress via `toggle()` per segment + Channel A flash, graceful no-op on non-Nothing devices.
- [x] `DownloadWorker.kt`: per-work temp dir and notification ID, safe `setForeground`, throttled notification progress, unthrottled Glyph segment updates with `line` percent fallback, `--no-playlist`, format fallback, real error reporting + `last_error` storage, proper `CancellationException` handling.

### Gate 5 — Application, Settings UI, Test Suite & APK Build
- [x] `InSaveApp.kt`: creates `download_progress` notification channel only (no main-thread native extraction).
- [x] `SettingsActivity.kt`: subfolder editor + live preview, `POST_NOTIFICATIONS` request (API 33+), safe `yt-dlp` updater (initializes engine first, runs off main thread via `lifecycleScope`), last-error viewer + Copy/Clear.
- [x] Rename output APK to `InSave-v2.0.0.apk`.
- [x] Run `./gradlew testDebugUnitTest assembleDebug` and publish GitHub release `v2.0.0` on `main`.

---

## Notification Channel Spec

| Field | Value |
|-------|-------|
| Channel ID | `download_progress` |
| Channel Name | `Reel Downloads` |
| Importance | `IMPORTANCE_LOW` (silent, no sound) |
| Small Icon | `ic_stat_download` (monochrome vector) |
| Ongoing | `true` during download |
| Auto-cancel | `true` on completion / failure |

---

## Explicitly Out of Scope

- No Instagram login / authentication
- No Stories or Live downloads (Reels, Posts, and TV videos only)
- No download history UI
- No playlist or batch downloads
- No web API or cloud backend
