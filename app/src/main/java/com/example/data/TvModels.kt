package com.example.data

data class ServerPreset(
    val id: String,
    val name: String,
    val url: String,
    val description: String,
    val isDefault: Boolean = false
)

data class QuickCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val path: String,
    val iconKey: String,
    val badge: String? = null
)

data class BookmarkItem(
    val id: String,
    val title: String,
    val url: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class HistoryItem(
    val id: String,
    val title: String,
    val url: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class DetectedStream(
    val title: String,
    val streamUrl: String,
    val pageUrl: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class TvNavScreen {
    HUB,
    BROWSER,
    PLAYER,
    BOOKMARKS,
    SETTINGS
}

enum class BrowserControlMode(val displayName: String) {
    YOUTUBE_TV("YouTube TV Focus"), // D-Pad snaps focus to movie cards, OK selects
    SMOOTH_SCROLL("Page Scroll"),     // D-Pad scrolls full page up/down smoothly
    VIRTUAL_CURSOR("Virtual Pointer") // Precision mouse cursor
}

enum class VideoPlayerAspectRatio(val title: String) {
    FIT("Fit Screen"),
    FILL("Fill Screen"),
    ZOOM("Zoom 16:9"),
    ORIGINAL("Original")
}
