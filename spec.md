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
- [ ] `AGENTS.md` — vibe coding rules for all AI agents
- [ ] `GEMINI.md` — Gemini-specific conventions
- [ ] `spec.md` — this document
- [ ] `progress-state.md` — living progress log
- [ ] Initial git commit

**Exit Criteria:** All four files exist, are committed, and user has approved Gate 2.

---

### Gate 2 — Gradle & Manifest Setup
**Deliverables:**
- [ ] Android project structure initialized (`app/` module)
- [ ] `app/build.gradle.kts` with:
  - `youtubedl-android:library:<version>`
  - `youtubedl-android:ffmpeg:<version>`
  - `abiFilters`: `arm64-v8a`, `armeabi-v7a`, `x86_64`
  - WorkManager dependency
  - Core KTX, AppCompat
- [ ] `AndroidManifest.xml` with:
  - `INTERNET` permission
  - `FOREGROUND_SERVICE` permission
  - `POST_NOTIFICATIONS` permission (SDK 33+)
  - `ShareReceiverActivity` with `intent-filter` for `ACTION_SEND` / `text/plain`
  - `DownloadWorker` service declaration
  - `FileProvider` for internal file access

**Exit Criteria:** `./gradlew assembleDebug` succeeds with zero errors.

---

### Gate 3 — ShareReceiverActivity
**Deliverables:**
- [ ] `ShareReceiverActivity.kt`:
  - Applies `Theme.NoDisplay`
  - Reads `Intent.EXTRA_TEXT`
  - Validates URL matches `instagram.com/(reel|p)/`
  - Shows Toast `"Downloading Reel..."` (valid) or `"Not an Instagram link"` (invalid)
  - Enqueues `DownloadWorker` via WorkManager with URL as input data
  - Calls `finish()` with no layout inflation
- [ ] Unit test `ShareReceiverActivityTest.kt`:
  - Test: valid Instagram Reel URL → worker enqueued
  - Test: non-Instagram URL → worker NOT enqueued
  - Test: null intent extra → no crash

**Exit Criteria:** Tests pass; manual share from Instagram triggers Toast and returns to Instagram instantly.

---

### Gate 4 — DownloadWorker + Gallery Save
**Deliverables:**
- [ ] `InstaReelSaverApp.kt` (Application class):
  - Calls `YoutubeDL.getInstance().init(this)` on startup
  - Creates notification channel `download_progress`
- [ ] `DownloadWorker.kt`:
  - Extends `CoroutineWorker`
  - Promotes to foreground with progress notification
  - Builds `YoutubeDLRequest` with:
    - `--format "bestvideo+bestaudio/best"`
    - `--merge-output-format mp4`
    - Output template to app cache dir
  - On success: copies file to MediaStore `Movies/InstaReelSaver`
  - On failure: shows error notification with reason
  - No debug logs in final code
- [ ] `MediaStoreHelper.kt`:
  - `fun saveToGallery(context: Context, file: File): Uri?`
  - Uses `ContentResolver` + `MediaStore.Video.Media` API
  - Handles SDK < 29 fallback (direct file + media scan)

**Exit Criteria:**
- Share a real Instagram Reel URL → `.mp4` appears in `Movies/InstaReelSaver` within gallery app.
- Notification shows progress then "Saved to gallery ✓".
- `adb shell ls /sdcard/Movies/InstaReelSaver/` shows the file.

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
