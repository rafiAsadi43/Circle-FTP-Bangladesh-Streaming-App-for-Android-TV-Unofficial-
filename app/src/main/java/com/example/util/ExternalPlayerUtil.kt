package com.example.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast

object ExternalPlayerUtil {

    /**
     * Known Android TV external video players ordered by popularity
     */
    val KNOWN_TV_PLAYERS = listOf(
        "org.videolan.vlc" to "VLC Player",
        "com.mxtech.videoplayer.ad" to "MX Player",
        "com.mxtech.videoplayer.pro" to "MX Player Pro",
        "org.courville.nova" to "Nova Video Player",
        "com.brouken.player" to "Just Player",
        "org.xbmc.kodi" to "Kodi"
    )

    /**
     * Resolves appropriate MIME type for video URL
     */
    fun resolveMimeType(url: String): String {
        val clean = url.lowercase().split("?").first()
        return when {
            clean.endsWith(".m3u8") -> "application/x-mpegURL"
            clean.endsWith(".mkv") -> "video/x-matroska"
            clean.endsWith(".mp4") -> "video/mp4"
            clean.endsWith(".avi") -> "video/avi"
            clean.endsWith(".webm") -> "video/webm"
            clean.endsWith(".mov") -> "video/quicktime"
            clean.endsWith(".ts") -> "video/mp2t"
            clean.endsWith(".wmv") -> "video/x-ms-wmv"
            clean.endsWith(".flv") -> "video/x-flv"
            else -> "video/*"
        }
    }

    /**
     * Strictly checks if a URL represents a playable video media stream or file
     */
    fun isDirectMediaUrl(url: String): Boolean {
        if (url.isBlank()) return false
        val clean = url.lowercase().split("?").first()
        val isVideoExt = clean.endsWith(".mp4") || clean.endsWith(".mkv") ||
                clean.endsWith(".m3u8") || clean.endsWith(".avi") ||
                clean.endsWith(".webm") || clean.endsWith(".mov") ||
                clean.endsWith(".ts") || clean.endsWith(".flv") ||
                clean.endsWith(".wmv") || clean.endsWith(".vob") ||
                clean.endsWith(".iso") || clean.endsWith(".mpg") ||
                clean.endsWith(".mpeg")

        if (isVideoExt) return true

        // Check if query params or path points to a video file (e.g. stream.php?file=movie.mkv)
        val lower = url.lowercase()
        if ((lower.contains(".mp4") || lower.contains(".mkv") || lower.contains(".m3u8") || lower.contains(".avi") || lower.contains(".ts")) &&
            !lower.endsWith(".html") && !lower.endsWith(".php") && !lower.contains("details.php") && !lower.contains("view.php")) {
            return true
        }

        return false
    }

    /**
     * Checks if a URL represents a video stream or media file download
     */
    fun isVideoOrDownloadUrl(url: String): Boolean {
        if (url.isBlank()) return false
        val lower = url.lowercase()

        // Exclude standard HTML pages from being treated as external media
        if (lower.contains("details.php") || lower.contains("view.php") ||
            lower.contains("category.php") || lower.contains("series.php") ||
            lower.contains("index.php") || lower.contains("home.php") ||
            lower.contains("search.php") || lower.contains("login.php")) {
            return false
        }

        return isDirectMediaUrl(url)
    }

    /**
     * Extracts a readable display title from a media or download URL
     */
    fun extractTitleFromUrl(url: String): String {
        return try {
            val path = url.split("?").first()
            val filename = path.substringAfterLast("/")
            if (filename.isNotBlank()) {
                java.net.URLDecoder.decode(filename, "UTF-8")
            } else {
                "CircleFTP Movie"
            }
        } catch (_: Exception) {
            "CircleFTP Movie"
        }
    }

    /**
     * Launches external video players on Android TV (VLC, MX Player, Just Player, Nova, or system chooser)
     */
    fun launchExternalPlayer(context: Context, videoUrl: String, title: String = "") {
        val resolvedTitle = if (title.isNotBlank()) title else extractTitleFromUrl(videoUrl)
        val uri = Uri.parse(videoUrl)
        val mimeType = resolveMimeType(videoUrl)

        try {
            val baseIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                putExtra(Intent.EXTRA_TITLE, resolvedTitle)
                putExtra("title", resolvedTitle)
                putExtra("return_result", false)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val pm = context.packageManager

            // Check if any specific known TV player is installed
            var directIntent: Intent? = null
            for ((pkg, _) in KNOWN_TV_PLAYERS) {
                val candidate = Intent(Intent.ACTION_VIEW).apply {
                    setPackage(pkg)
                    setDataAndType(uri, mimeType)
                    putExtra(Intent.EXTRA_TITLE, resolvedTitle)
                    putExtra("title", resolvedTitle)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (candidate.resolveActivity(pm) != null) {
                    directIntent = candidate
                    break
                }
            }

            if (directIntent != null) {
                Toast.makeText(context, "Opening video in TV player...", Toast.LENGTH_SHORT).show()
                context.startActivity(directIntent)
            } else {
                // Launch system app chooser for external video players
                val chooser = Intent.createChooser(baseIntent, "Open Video in External TV Player").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                Toast.makeText(context, "Opening video in TV player...", Toast.LENGTH_SHORT).show()
                context.startActivity(chooser)
            }
        } catch (e: Exception) {
            // General fallback
            try {
                val genericIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                    setDataAndType(uri, "video/*")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(genericIntent)
            } catch (fallbackEx: Exception) {
                Toast.makeText(context, "Could not open external player: ${fallbackEx.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
