# CircleFTP TV

An **Android TV & Leanback-optimized** streaming browser client built with **Kotlin** and **Jetpack Compose** for **CircleFTP** (`http://new.circleftp.net/`) over BDIX networks.

Designed specifically for 10-foot viewing on large TVs (including 55" displays) and D-Pad remote navigation, CircleFTP TV transforms the standard CircleFTP web portal into a dark, cinematic Android TV experience with automatic external video player integration.

---

## Features

### TV-First Browsing & Layout Reformatting
- **Direct-to-Stream Launch**: Boots directly into the full-screen CircleFTP browser without intermediate hub screens or server drawers.
- **55" TV Viewport & Zoom Scaling**: Defaults to `75%` TV-optimized zoom (adjustable via the top bar between `60%`, `75%`, `90%`, `100%`, and `125%`).
- **Dark Cinematic Styling**: Injects custom Android TV CSS for dark backgrounds (`#070A11`), cyan focus indicators (`#00E5FF`), and cleanly styled episode tables.
- **Poster Title Badges**: Automatically extracts movie/series titles (`alt` / `title` attributes) and renders legible title badges directly beneath catalog posters.
- **Compact Detail Page Posters**: Constrains oversized poster artwork on movie/series detail pages (`180px × 140px`) so titles, hero action bars, and episode download/play tables appear immediately without excessive scrolling.
- **Popup & Ad Blocker**: Intercepts and strips intrusive overlay modals and promotional popups at both the network (`shouldInterceptRequest`) and DOM (`MutationObserver`) levels, keeping scrolling unlocked.

### Remote Control & Navigation Engine
- **3 Switchable Control Modes**:
  - **YouTube TV Focus** *(Default)*: Spatial D-Pad navigation snaps a glowing cyan focus ring directly between posters, buttons, and search fields, with smooth center-scrolling.
  - **Page Scroll**: Smooth full-page D-Pad scrolling up, down, left, and right.
  - **Virtual Pointer**: On-screen crosshair pointer controlled with the D-Pad for precision clicking.
- **Upper Option Panel Access**: Press `D-Pad Up` at the top of the page (or press the remote `MENU` key) to access the upper toolbar: **Search**, **Back**, **Forward**, **Reload**, **Zoom**, **Mode**, **Save Bookmark**, and **Play Stream** (when a media stream is detected).
- **Scroll & Focus Position Restoration**: Clicking a movie poster saves your exact catalog scroll offset and focused card index so pressing `Back` returns you right where you left off.
- **2-Stage Back Navigation**:
  - **1× Back**: Returns to the previous browser page (or shows a toast if at the start page).
  - **2× Back** *(within 2 seconds)*: Exits the application cleanly.

### TV Search & Keyboard Support
- **Native Android TV Search Dialog**: Selecting the **Search** toolbar action or focusing/clicking any `<input>` search box on the site opens a TV-friendly `AlertDialog` and triggers the on-screen keyboard (`InputMethodManager.SHOW_FORCED`) to submit queries directly to CircleFTP.

### External Video Player Handoff
- **Smart Link Detection**: Clicking a movie or series poster navigates inside the browser to its detail page, while clicking explicit **Play**, **Download**, or direct media links (`.mp4`, `.mkv`, `.m3u8`, `.avi`, `.ts`, `.webm`, `.mov`, etc.) automatically launches your TV's external video player.
- **Supported Players** *(prioritized automatically, or falls back to system chooser)*:
  - VLC for Android (`org.videolan.vlc`)
  - MX Player / MX Player Pro (`com.mxtech.videoplayer.ad`, `com.mxtech.videoplayer.pro`)
  - Nova Video Player (`org.courville.nova`)
  - Just (Video) Player (`com.brouken.player`)
  - Kodi (`org.xbmc.kodi`)

---

## Remote Control Shortcuts

| Remote Button | Action (Browser Mode) | Action (Upper Option Panel) |
| :--- | :--- | :--- |
| **D-Pad Up / Down / Left / Right** | Move focus highlight / Scroll / Move pointer | Navigate toolbar options (`▼ Down` returns to page) |
| **D-Pad Center / OK / Enter** | Open focused poster, search dialog, or external player | Activate selected toolbar option |
| **Back (1×)** | Navigate to previous web page | Return focus to web content |
| **Back (2× quick)** | Exit CircleFTP TV | — |
| **Menu** | Toggle focus on Upper Option Panel | Toggle focus back to web content |
| **Page Up / Page Down** | Fast scroll up / down (`600px`) | — |
| **Media Play / Play-Pause** | Launch detected stream in external player | — |

---

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose & Material Design 3
- **Web Engine**: Android `WebView` with injected JavaScript spatial navigation engine & custom CSS theme
- **External Media Handoff**: Android `Intent.ACTION_VIEW` with MIME-type resolution and `<queries>` package visibility
- **Local Persistence**: `SharedPreferences` (`TvStorage`) for zoom scale, control mode, bookmarks, history, and last visited URL
- **Testing**: JUnit 4 & Robolectric
- **Build System**: Gradle (Kotlin DSL) with Version Catalog (`gradle/libs.versions.toml`)

---

## Project Structure

```text
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml          # Leanback & Launcher config, player queries, cleartext HTTP
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt          # Entry point launching TvBrowserScreen full-screen
│       │   │   ├── data/
│       │   │   │   ├── TvModels.kt          # Control modes, stream, bookmark, and history models
│       │   │   │   └── TvStorage.kt         # SharedPreferences persistence (zoom, mode, bookmarks)
│       │   │   ├── ui/
│       │   │   │   ├── components/          # Reusable TV focusable UI components
│       │   │   │   ├── screens/
│       │   │   │   │   └── TvBrowserScreen.kt # Core TV browser, toolbar, search dialog & JS/CSS engine
│       │   │   │   └── theme/               # Dark TV color palette & typography
│       │   │   └── util/
│       │   │       └── ExternalPlayerUtil.kt # External TV video player detection & Intent launcher
│       │   └── res/                         # App icons, TV banner, and string resources
│       └── test/java/com/example/
│           ├── ExampleUnitTest.kt
│           └── ExampleRobolectricTest.kt
├── build.gradle.kts
├── gradle/libs.versions.toml
└── settings.gradle.kts
```

---

## Requirements & Setup

### Prerequisites
- **Android Studio** (or JDK 11+ with Android SDK)
- **Android SDK**: `compileSdk 36`, `targetSdk 36`, `minSdk 24`
- **Network Requirement**: Access to `new.circleftp.net` requires a **BDIX-connected ISP** in Bangladesh (cleartext HTTP traffic is enabled in `AndroidManifest.xml` for internal BDIX portals).
- **External Player (Recommended)**: Install **VLC**, **MX Player**, **Nova Video Player**, **Just Player**, or **Kodi** on your Android TV for hardware-accelerated playback.

### Build & Run

1. **Clone the repository**:
   ```bash
   git clone <your-repo-url>
   cd circleftp-tv
   ```

2. **Build the debug APK**:
   ```bash
   ./gradlew assembleDebug
   ```
   *(Output APK: `app/build/outputs/apk/debug/app-debug.apk`)*

3. **Run unit & Robolectric tests**:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```

4. **Install on Android TV via ADB** *(optional)*:
   ```bash
   adb connect <YOUR_TV_IP>:5555
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

---

## Disclaimer

This application is a TV-friendly WebView wrapper designed to improve D-Pad remote accessibility for users who already have network access to their ISP's CircleFTP BDIX server. It does not host, store, or distribute any media content.
