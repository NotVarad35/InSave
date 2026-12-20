# InSave

A zero-UI Android share-sheet receiver that downloads Instagram Reels, Posts, and TV videos on-device directly to your gallery (`Movies/InSave`).

## Screenshots

| Share Sheet | Settings |
|:-----------:|:--------:|
| <img src="docs/screenshots/share-sheet.png" alt="InSave pinned in Android share sheet" width="380" /> | <img src="docs/screenshots/settings.png" alt="InSave Settings screen" width="260" /> |

## Features

- **Instant Share-to-Download:** Share any public Instagram `/reel/`, `/reels/`, `/p/`, or `/tv/` link to **InSave** — uses `Theme.NoDisplay` (`Activity`), shows a quick Toast, and returns straight to Instagram.
- **100% On-Device Extraction:** Powered by `youtubedl-android` `0.18.1` (`yt-dlp` + `FFmpeg`), no login, no cloud backend, no API keys.
- **Smart Format & Fallback:** Downloads `-f "bestvideo+bestaudio/best" --merge-output-format mp4` with automatic fallback to `best[ext=mp4]/best` if merging fails.
- **Concurrent-Safe Downloads:** Isolated per-job temp directory and notification ID with throttled progress updates and a monochrome notification icon.
- **Real Error Visibility:** Never swallows failures — shows the actual `yt-dlp` error line in the failure notification and keeps the full error in Settings with **Copy Error** / **Clear** buttons.
- **Configurable Gallery Folder:** Defaults to `Movies/InSave` via scoped `MediaStore` (`minSdk = 29` / Android 10+); customize subfolder and update `yt-dlp` from the minimal Settings screen.
- **Nothing Phone (2a) Glyph Support:**
  - Lights up **Channel C** (the 24-segment curved strip) as download progress advances (`0%–100%`).
  - Flashes **Channel A** for `350 ms` on completion, then turns off.
  - Safely no-ops on non-Nothing or pre-Android-13 devices.

## Install

Download `InSave-v2.0.0.apk` from the [Releases](https://github.com/NotVarad35/InSave/releases) page (uninstall the legacy `com.instareeelsaver` app once if installed), open **InSave**, allow notifications, and tap **Update yt-dlp Extractor**.

### Nothing Phone (2a) Glyph Debug Mode

Local/debug builds use Nothing's `test` developer key, so enable Glyph Debug Mode via ADB:

```powershell
adb shell settings put global nt_glyph_interface_debug_enable 1
```

## Build Requirements

- Android 10+ (`minSdk = 29`), `targetSdk = 34`, `arm64-v8a`
- JDK 17/19, Android SDK Platform 34 & Build-Tools 34.0.0
- Local Glyph SDK AAR at `app/libs/glyph-matrix-sdk-2.0.aar`

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

Output APK: `app/build/outputs/apk/debug/InSave-v2.0.0.apk`

## Scope / Non-Goals

- No Instagram login / authentication
- No Stories or Live downloads
- No playlists, batch downloads, or download history UI
- No cloud API
