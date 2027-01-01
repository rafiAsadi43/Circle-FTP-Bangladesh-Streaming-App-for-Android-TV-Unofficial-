# CircleFTP

A native **Android & Android TV** streaming client for **CircleFTP** (`http://new.circleftp.net/`), built with **Kotlin**, **Jetpack Compose**, and **Media3 ExoPlayer**.

Designed for both touch devices and 10-foot TV navigation (D-pad remotes and air mice), CircleFTP connects directly to the CircleFTP REST API to deliver fast browsing, search, watch-progress tracking, offline downloads, and smooth in-app or external video playback.

---

## Features

### Native Browsing & Content Support
- **Top Navigation Bar**: Clean top tab bar (**Home**, **Search**, **Library**) positioned below the status bar for easy reach on phones and TVs.
- **Real CircleFTP API Integration**: Fetches live data from `http://new.circleftp.net:5000/api/` using strictly read-only `GET` endpoints.
- **Handles Every Post Type**: Supports `singleVideo`, `singleFile`, `multiVideo`, `multiFile`, and `series` (seasons & episodes), showing a clear error message instead of crashing if an API payload differs.
- **Category & Search Views**: Browse paginated category feeds and search by title, year, or keyword.
- **Safe System Bar Insets**: Details and playback screens respect status/navigation bar padding so titles, posters, and controls never overlap system UI.

### TV-First Focus & Navigation
- **High-Contrast Amber (`#FFC107`) Highlights**:
  - Selected navigation tabs, season chips, and active episodes use a **solid amber background with bold black text**.
  - Focused or pressed cards, rows, and buttons display a **3 dp amber border** with a **1.05× scale** animation.
  - Unselected items stay dark grey for clear contrast on TV displays.
- **Series Episode Action Popup**: Clicking anywhere on a series episode row opens a D-pad- and mouse-friendly dialog titled with the episode name containing:
  - **Play here** *(focused by default)*
  - **Open with external app**
  - **Download** *(or Cancel / Delete / Retry depending on download state)*
  - Press **Back** to dismiss the dialog.
- **Leanback Ready**: Includes `LEANBACK_LAUNCHER` intent filter, TV banner, and optional touchscreen declaration so it installs cleanly on Android TV devices.

### Built-In Player (Media3 ExoPlayer)
- **Unified Single Control Layer**: Built-in `PlayerView` controller is fully disabled so custom dark cinema controls never compete with native overlays.
- **D-Pad Remote & Air-Mouse Support**:
  - Moving the mouse, clicking the video, or pressing **OK / Enter / D-pad** wakes the controls.
  - Opening controls automatically focuses **Play / Pause**.
  - **Up / Down** moves between the top bar, center transport controls, seek bar, and bottom utility row.
  - **Left / Right** switches between buttons, or seeks **±10 s** when the seek bar is focused.
  - Handles `DPAD_CENTER`, `ENTER`, `NUMPAD_ENTER`, `SPACE`, `MEDIA_PLAY_PAUSE`, `MEDIA_PLAY`, and `MEDIA_PAUSE`.
  - Auto-hides controls after **5 seconds** of inactivity **only while playing** (stays visible while paused).
  - **Back** hides the controls first; pressing Back again exits the player.
- **Playback Utilities**: Resume from last saved position, playback speed selector (`0.75×` – `2.0×`), aspect ratio toggle (`FIT` / `FILL` / `ZOOM`), offline file indicator, and `Referer: http://new.circleftp.net/` request header support.

### External Video Player Handoff
- An **Open with external player** button appears beside Play actions for movies, episodes, and video files (as well as inside the built-in player and episode dialog).
- Launches `Intent.ACTION_VIEW` with MIME type `video/*` wrapped in `Intent.createChooser`, passing:
  - `title` extra (title / episode name)
  - `headers` extra: `["Referer", "http://new.circleftp.net/"]`
- Displays a clear message if no external video player is installed.

### Library & Offline Downloads
- **Continue Watching**: Tracks playback progress locally via **Room** and resumes videos where you left off.
- **Background Downloads**: Downloads movies, episodes, and files using **WorkManager** with the required `Referer` header, preserving file extensions (`.mkv`, `.mp4`, etc.), and supports progress display, cancellation, retry, and deletion.

---

---

## API Endpoints

Configured in `ServerConfig.kt` (`http://new.circleftp.net:5000/api/`):

| Method | Endpoint | Purpose |
| :--- | :--- | :--- |
| `GET` | `home-page/getHomePagePosts` | Home screen sections and featured items |
| `GET` | `categories` | Available media categories |
| `GET` | `posts?categoryExact=...&page=...&order=desc&limit=50` | Paginated category listing |
| `GET` | `posts?searchTerm=...&order=desc` | Search catalog |
| `GET` | `posts/{id}` | Full post details (`singleVideo`, `singleFile`, `multiVideo`, `multiFile`, `series`) |

**Network Security**: Cleartext HTTP is disabled globally and permitted **only** for `circleftp.net` and its subdomains via `app/src/main/res/xml/network_security_config.xml`. Video streams and downloads send `Referer: http://new.circleftp.net/`.

---

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose & Material Design 3
- **Navigation**: Navigation Compose with `@Serializable` type-safe routes
- **Networking**: Retrofit, OkHttp, `kotlinx.serialization`, Logging Interceptor
- **Media Playback**: AndroidX Media3 (`ExoPlayer`, `PlayerView`)
- **Images**: Coil Compose
- **Local Storage**: Room (watch history & download records)
- **Background Tasks**: WorkManager (`MediaDownloadWorker`)
- **Testing**: JUnit 4, Coroutines Test, Robolectric
- **Build System**: Gradle (Kotlin DSL) with Version Catalog (`gradle/libs.versions.toml`)

---

## Project Structure

```text
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt
│       │   │   ├── ReelDeckApplication.kt
│       │   │   ├── di/
│       │   │   │   └── AppContainer.kt
│       │   │   ├── data/
│       │   │   │   ├── download/      # DownloadRepository, MediaDownloadWorker
│       │   │   │   ├── local/         # Room AppDatabase, DAOs, Entities
│       │   │   │   ├── model/         # Domain models (MediaDetails, Episode, UiState, etc.)
│       │   │   │   ├── network/       # ServerConfig, CircleFtpApiService, DTOs, NetworkModule
│       │   │   │   └── repository/    # MediaRepository, RetrofitMediaRepository, LocalLibraryRepository
│       │   │   ├── ui/
│       │   │   │   ├── components/    # HighlightModifier (amber focus), MediaCards, PosterArtwork, StateViews
│       │   │   │   ├── navigation/    # ReelDeckNav (TopNavTabBar & NavHost)
│       │   │   │   ├── screens/
│       │   │   │   │   ├── home/      # HomeScreen & HomeViewModel
│       │   │   │   │   ├── category/  # CategoryScreen & CategoryViewModel
│       │   │   │   │   ├── search/    # SearchScreen & SearchViewModel
│       │   │   │   │   ├── details/   # DetailsScreen (with EpisodeActionDialog) & DetailsViewModel
│       │   │   │   │   ├── library/   # LibraryScreen & LibraryViewModel
│       │   │   │   │   └── player/    # PlayerScreen (ExoPlayer, D-pad & air mouse) & PlayerViewModel
│       │   │   │   └── theme/         # Color, Theme, Typography
│       │   │   └── util/
│       │   │       ├── ExternalPlayerLauncher.kt
│       │   │       └── FormatUtils.kt
│       │   └── res/
│       │       ├── values/strings.xml
│       │       └── xml/network_security_config.xml
│       └── test/java/com/example/
├── public/output_apk/
│   └── CircleFTP-debug.apk            # Pre-built debug APK for testing
├── build.gradle.kts
├── gradle/libs.versions.toml
└── settings.gradle.kts
```

---

## Requirements & Build

### Prerequisites
- **Android Studio** (or JDK 11+ with Android SDK)
- **Android SDK**: `compileSdk 36`, `targetSdk 36`, `minSdk 24`
- **Network**: Access to `new.circleftp.net` requires a connected **CircleFTP / BDIX** network.

### Build from Source

```bash
# Build debug APK
./gradlew :app:assembleDebug

# Run local unit & Robolectric tests
./gradlew :app:testDebugUnitTest
```

### Debug APK
A ready-to-install debug APK is available at:

```text
public/output_apk/CircleFTP-debug.apk
```

Install on a device or Android TV via ADB:

```bash
adb install -r public/output_apk/CircleFTP-debug.apk
```

---

## Disclaimer

CircleFTP is an unofficial client app for browsing and playing media from a CircleFTP server you already have network access to. It does not host, store, or distribute any media content.
