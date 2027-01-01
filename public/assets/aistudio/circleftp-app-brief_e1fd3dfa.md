# Android client for CircleFTP: build brief

## App
Native Android app: Kotlin, Jetpack Compose, Material 3, dark theme, minSdk 23.
Use an original name and design.

Libraries: Retrofit + kotlinx.serialization, Coil (posters),
Media3 ExoPlayer (playback), Room (watch history), WorkManager (downloads).

## Screens
1. Home: category rows, each with "View More"
2. Category: poster grid with paging
3. Search
4. Details: poster, title, year, quality; seasons and episodes for series
5. Player: resume position, fullscreen
6. Downloads and Continue Watching

## Known facts (from a saved copy of the home page)
- Website: http://new.circleftp.net/ (React web app)
- Posters: http://new.circleftp.net:5000/uploads/<filename>
- Web detail page: /content/<id>
- Web category page: /category/<id>
- Category ids seen: 1, 2, 3, 4, 5, 6, 7, 8, 9, 11, 13, 20, 21, 22, 85
- Each card shows poster, title, year and quality

## Unknown
API endpoints, JSON fields, search, paging and video URLs.
Do NOT guess them.

## How to handle the unknowns
- Define a `MediaRepository` interface and data models.
- Implement it with clearly labelled fake sample data for now.
- Keep the base URL in one place.
- When real requests and JSON samples are supplied, add a Retrofit
  implementation without changing the UI.

## Network
The server uses plain HTTP. Add a network security config that allows
cleartext only for new.circleftp.net (and other server domains once known).

## Build order
1. Home, Category and Details with sample data
2. Player with a sample video URL
3. Real API
4. Search, Downloads, history

Every screen needs loading, empty and error states.
