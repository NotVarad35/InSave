# spec.md — InstaReelSaver: Full Project Specification

> Source of truth for all gates. No gate may be implemented without user approval.

---

## Project Overview

**App Name:** InstaReelSaver  
**Type:** Zero-UI Android share-sheet receiver  
**Purpose:** When a user shares an Instagram Reel or Post URL from the Instagram app, InstaReelSaver silently downloads the highest-quality `.mp4` to the device gallery — no window, no interaction required.

---

## Technical Stack

| Concern | Technology |
|---------|-----------|
| Language | Kotlin (100%) |
| Min SDK | 26 (Android 8.0 Oreo) |
| Target SDK | 34 (Android 14) |
| Build System | Gradle (Kotlin DSL `.kts`) |
| Extraction Engine | `youtubedl-android` (`library` + `ffmpeg` packages) |
| Background Execution | WorkManager + Foreground Service |
| Storage | MediaStore API → `Movies/InstaReelSaver` |
| UI | Zero — `Theme.NoDisplay` only; Toasts for status |
| Notifications | Android Notification Channel (`download_progress`) |

---

## Architecture Diagram

```
Instagram App
     │  (Share → Copy Link → InstaReelSaver)
     ▼
ShareReceiverActivity   [Theme.NoDisplay]
     │  1. Extracts URL from Intent
     │  2. Validates Instagram URL
     │  3. Shows Toast "Downloading Reel..."
     │  4. Enqueues WorkManager request
     │  5. finish() immediately
     ▼
DownloadWorker          [WorkManager / ForegroundService]
     │  1. Promotes to Foreground (progress notification)
     │  2. Calls YoutubeDL.getInstance().execute(request)
     │      └─ format: bestvideo+bestaudio/best
     │      └─ merge: mp4
     │  3. Saves output to MediaStore (Movies/InstaReelSaver)
     │  4. Updates notification → "Saved to gallery ✓"
     ▼
Device Gallery (Movies/InstaReelSaver/*.mp4)
```

---

## Phased Gates

---

### Gate 1 — Project Scaffolding ✅
**Deliverables:**
- [x] `AGENTS.md` — vibe coding rules for all AI agents
- [x] `GEMINI.md` — Gemini-specific conventions
- [x] `spec.md` — this document
- [x] `progress-state.md` — living progress log
- [x] Initial git commit

**Exit Criteria:** All four files exist, are committed, and user has approved Gate 2.

---

### Gate 2 — Gradle & Manifest Setup ✅
**Deliverables:**
- [x] Android project structure initialized (`app/` module)
- [x] `app/build.gradle.kts` with:
  - `youtubedl-android:library:<version>`
  - `youtubedl-android:ffmpeg:<version>`
  - `abiFilters`: `arm64-v8a`, `armeabi-v7a`, `x86_64`
  - WorkManager dependency
  - Core KTX, AppCompat
- [x] `AndroidManifest.xml` with:
  - `INTERNET` permission
  - `FOREGROUND_SERVICE` permission
  - `POST_NOTIFICATIONS` permission (SDK 33+)
  - `ShareReceiverActivity` with `intent-filter` for `ACTION_SEND` / `text/plain`
  - `DownloadWorker` service declaration
  - `FileProvider` for internal file access

**Exit Criteria:** Gradle setup and dependencies configured.

---

### Gate 3 — ShareReceiverActivity ✅
**Deliverables:**
- [x] `ShareReceiverActivity.kt`:
  - Applies `Theme.NoDisplay`
  - Reads `Intent.EXTRA_TEXT`
  - Validates URL matches `instagram.com/(reel|p)/`
  - Shows Toast `"Downloading Reel..."` (valid) or `"Not an Instagram link"` (invalid)
  - Enqueues `DownloadWorker` via WorkManager with URL as input data
  - Calls `finish()` with no layout inflation
- [x] Unit test `ShareReceiverActivityTest.kt`:
  - Test: valid Instagram Reel URL → worker enqueued
  - Test: non-Instagram URL → worker NOT enqueued
  - Test: null intent extra → no crash

**Exit Criteria:** Tests pass; manual share from Instagram triggers Toast and returns to Instagram instantly.

---

### Gate 4 — DownloadWorker + Gallery Save ✅
**Deliverables:**
- [x] `InstaReelSaverApp.kt` (Application class):
  - Calls `YoutubeDL.getInstance().init(this)` on startup
  - Creates notification channel `download_progress`
- [x] `DownloadWorker.kt`:
  - Extends `CoroutineWorker`
  - Promotes to foreground with progress notification
  - Builds `YoutubeDLRequest` with:
    - `--format "bestvideo+bestaudio/best"`
    - `--merge-output-format mp4`
    - Output template to app cache dir
  - On success: copies file to MediaStore `Movies/InstaReelSaver`
  - On failure: shows error notification with reason
  - No debug logs in final code
- [x] `MediaStoreHelper.kt`:
  - `fun saveToGallery(context: Context, file: File): Uri?`
  - Uses `ContentResolver` + `MediaStore.Video.Media` API
  - Handles SDK < 29 fallback (direct file + media scan)

**Exit Criteria:**
- Share a real Instagram Reel URL → `.mp4` appears in `Movies/InstaReelSaver` within gallery app.
- Notification shows progress then "Saved to gallery ✓".
- `adb shell ls /sdcard/Movies/InstaReelSaver/` shows the file.

---

### Gate 5 — Custom Filenames & Configurable Download Folder ✅
**Deliverables:**
- [x] `FileNameSanitizer.kt`:
  - Sanitizes filename: removes illegal path chars (`/`, `\`, `:`, `*`, `?`, `"`, `<`, `>`, `|`) and newlines (`\r`, `\n`)
  - Trims and falls back to `<id>-<uploader>.mp4` if title/caption is empty
  - Sanitizes subfolder path: strips leading/trailing slashes, falls back to `InstaReelSaver`
- [x] `SettingsPreferences.kt`:
  - Manages `SharedPreferences` storage for target subfolder name
- [x] `SettingsActivity.kt` + `activity_settings.xml`:
  - Visible launcher Activity (`ACTION_MAIN` / `CATEGORY_LAUNCHER`)
  - Edit and save custom subfolder name in `Movies/`
- [x] `MediaStoreHelper.kt`:
  - Dynamically reads configured subfolder from `SettingsPreferences`
- [x] `DownloadWorker.kt`:
  - Updated output template `%(title).50B-%(uploader,uploader_id)s.%(ext)s`
  - Sanitizes downloaded filename before passing to `MediaStoreHelper`
- [x] `FileNameSanitizerTest.kt`:
  - Unit tests covering illegal chars, newlines, empty fallbacks, and subfolder trimming

**Exit Criteria:**
- Unit tests for filename/subfolder sanitizer pass.
- `SettingsActivity` allows changing subfolder.
- Downloads land in `Movies/<custom_folder>/<title>-<account>.mp4`.

---

### Gate 6 — Final Polish & APK Build ✅
**Deliverables:**
- [x] `SettingsActivity.kt`:
  - Request `POST_NOTIFICATIONS` runtime permission on Android 13+ (API 33+)
  - Add "Update Extractor (yt-dlp)" button running `YoutubeDL.getInstance().updateYoutubeDL(context, STABLE)` in background coroutine with Toast feedback
- [x] Gradle & SDK Configuration:
  - Valid `gradle-wrapper.jar` and Gradle distribution
  - Run `./gradlew testDebugUnitTest assembleDebug`
- [x] Production Artifact:
  - Generate `app-debug.apk` and provide 3-step verification for installation via ADB or file transfer

**Exit Criteria:**
- `./gradlew testDebugUnitTest` passes all unit tests.
- `./gradlew assembleDebug` successfully produces `app-debug.apk`.

---

### Gate 7 — Nothing Phone (2a) Glyph Interface & APK Slimming ✅
**Deliverables:**
- [x] APK Slimming (`app/build.gradle.kts`):
  - Strip `x86_64` from `ndk.abiFilters`, retaining `arm64-v8a` for physical Nothing Phone (2a).
- [x] Glyph Developer Kit SDK Integration:
  - Local `glyph-matrix-sdk-2.0.aar` installed in `app/libs/` and integrated via `fileTree`.
  - Added `com.nothing.ketchum.permission.ENABLE` and test `NothingKey` metadata in `AndroidManifest.xml`.
- [x] Glyph Progress Controller (`GlyphProgressHelper.kt`):
  - Service lifecycle management (`init`, `onServiceConnected`, `openSession`, `closeSession`, `unInit`).
  - Device registration for Phone (2a) models (`Glyph.DEVICE_23111` / `DEVICE_23113`).
  - Channel C dynamic progress bar mapping (`0% - 100%`).
  - Channel A completion flash.
  - Fully resilient with `runCatching` fallback for non-Nothing devices.
- [x] Worker Integration (`DownloadWorker.kt`):
  - Real-time progress updates linked to `YoutubeDL.getInstance().execute()`.
  - Flash on success, clean resource release in `finally` block.

**Exit Criteria:**
- `testDebugUnitTest` passes without regressions.
- `assembleDebug` builds slim arm64 APK (~53 MB).
- 3-step manual verification check provided.

---

## URL Validation Regex

```kotlin
private val INSTAGRAM_URL_REGEX =
    Regex("""https?://(www\.)?instagram\.com/(reel|p)/[\w-]+/?""")
```

---

## Notification Channel Spec

| Field | Value |
|-------|-------|
| Channel ID | `download_progress` |
| Channel Name | `Reel Downloads` |
| Importance | `IMPORTANCE_LOW` (silent, no sound) |
| Ongoing | `true` during download |
| Auto-cancel | `true` on completion |

---

## Non-Goals (Explicitly Out of Scope)

- No login / Instagram authentication
- No Stories or Live downloads (Reels + Posts only)
- No download history UI
- No settings screen
- No playlist/batch downloads
- No web API or cloud backend of any kind
