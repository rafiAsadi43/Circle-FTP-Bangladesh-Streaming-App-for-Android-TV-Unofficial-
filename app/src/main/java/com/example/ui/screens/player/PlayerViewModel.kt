package com.example.ui.screens.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.WatchHistoryEntity
import com.example.data.repository.LocalLibraryRepository
import com.example.data.repository.buildPlaybackKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlayerMetadata(
    val contentId: String,
    val episodeId: String?,
    val title: String,
    val episodeTitle: String?,
    val year: Int,
    val quality: String,
    val sampleArtKey: String,
    val posterFilename: String?,
    val mediaType: String,
    val videoUrl: String,
    val localFilePath: String?,
    val initialResumeMs: Long
) {
    val playbackKey: String
        get() = buildPlaybackKey(contentId, episodeId)
}

class PlayerViewModel(
    val metadata: PlayerMetadata,
    private val localLibrary: LocalLibraryRepository
) : ViewModel() {

    private val _resolvedResumeMs = MutableStateFlow(metadata.initialResumeMs)
    val resolvedResumeMs: StateFlow<Long> = _resolvedResumeMs.asStateFlow()

    private val _resumeReady = MutableStateFlow(metadata.initialResumeMs > 0L)
    val resumeReady: StateFlow<Boolean> = _resumeReady.asStateFlow()

    init {
        if (metadata.initialResumeMs <= 0L) {
            viewModelScope.launch {
                val existing = localLibrary.getWatchEntry(metadata.playbackKey)
                if (existing != null && !existing.completed && existing.positionMs > 1_000L) {
                    _resolvedResumeMs.value = existing.positionMs
                }
                _resumeReady.value = true
            }
        }
    }

    fun saveProgress(positionMs: Long, durationMs: Long) {
        if (durationMs <= 0L || positionMs < 0L) return
        val clampedPosition = positionMs.coerceIn(0L, durationMs)
        val completed = clampedPosition >= (durationMs * 0.95).toLong()
        viewModelScope.launch {
            localLibrary.savePlaybackProgress(
                WatchHistoryEntity(
                    playbackKey = metadata.playbackKey,
                    contentId = metadata.contentId,
                    episodeId = metadata.episodeId,
                    title = metadata.title,
                    episodeTitle = metadata.episodeTitle,
                    year = metadata.year,
                    quality = metadata.quality,
                    sampleArtKey = metadata.sampleArtKey,
                    posterFilename = metadata.posterFilename,
                    mediaType = metadata.mediaType,
                    videoUrl = metadata.videoUrl,
                    positionMs = if (completed) durationMs else clampedPosition,
                    durationMs = durationMs,
                    lastWatchedAt = System.currentTimeMillis(),
                    completed = completed
                )
            )
        }
    }
}
