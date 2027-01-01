package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey val playbackKey: String,
    val contentId: String,
    val episodeId: String? = null,
    val title: String,
    val episodeTitle: String? = null,
    val year: Int,
    val quality: String,
    val sampleArtKey: String,
    val posterFilename: String? = null,
    val mediaType: String,
    val videoUrl: String,
    val positionMs: Long,
    val durationMs: Long,
    val lastWatchedAt: Long = System.currentTimeMillis(),
    val completed: Boolean = false
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

object DownloadStatus {
    const val QUEUED = "QUEUED"
    const val DOWNLOADING = "DOWNLOADING"
    const val COMPLETED = "COMPLETED"
    const val FAILED = "FAILED"
    const val CANCELLED = "CANCELLED"
}

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey val downloadId: String,
    val contentId: String,
    val episodeId: String? = null,
    val title: String,
    val subtitle: String? = null,
    val year: Int,
    val quality: String,
    val sampleArtKey: String,
    val posterFilename: String? = null,
    val videoUrl: String,
    val status: String = DownloadStatus.QUEUED,
    val progressPercent: Int = 0,
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = -1L,
    val localFilePath: String? = null,
    val workRequestId: String? = null,
    val errorMessage: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
