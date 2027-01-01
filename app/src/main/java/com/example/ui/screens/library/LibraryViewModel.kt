package com.example.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.download.DownloadRepository
import com.example.data.local.DownloadEntity
import com.example.data.local.DownloadStatus
import com.example.data.local.WatchHistoryEntity
import com.example.data.model.UiState
import com.example.data.repository.LocalLibraryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class DownloadsSummary(
    val items: List<DownloadEntity>,
    val completedCount: Int,
    val activeCount: Int,
    val totalCompletedBytes: Long
)

class LibraryViewModel(
    private val localLibrary: LocalLibraryRepository,
    private val downloadRepository: DownloadRepository
) : ViewModel() {

    private val _historyState = MutableStateFlow<UiState<List<WatchHistoryEntity>>>(UiState.Loading)
    val historyState: StateFlow<UiState<List<WatchHistoryEntity>>> = _historyState.asStateFlow()

    private val _downloadsState = MutableStateFlow<UiState<DownloadsSummary>>(UiState.Loading)
    val downloadsState: StateFlow<UiState<DownloadsSummary>> = _downloadsState.asStateFlow()

    init {
        observeHistory()
        observeDownloads()
    }

    fun refresh() {
        observeHistory()
        observeDownloads()
    }

    private fun observeHistory() {
        viewModelScope.launch {
            _historyState.value = UiState.Loading
            localLibrary.allHistory
                .catch { e ->
                    _historyState.value = UiState.Error(
                        e.message ?: "Unable to read watch history from local storage."
                    )
                }
                .collect { items ->
                    _historyState.value = if (items.isEmpty()) {
                        UiState.Empty(
                            message = "Start a movie or episode and your resume position will appear here."
                        )
                    } else {
                        UiState.Success(items)
                    }
                }
        }
    }

    private fun observeDownloads() {
        viewModelScope.launch {
            _downloadsState.value = UiState.Loading
            localLibrary.allDownloads
                .catch { e ->
                    _downloadsState.value = UiState.Error(
                        e.message ?: "Unable to read downloads from local storage."
                    )
                }
                .collect { items ->
                    if (items.isEmpty()) {
                        _downloadsState.value = UiState.Empty(
                            message = "Download any movie or episode from its details page to watch without a connection."
                        )
                    } else {
                        val completed = items.filter { it.status == DownloadStatus.COMPLETED }
                        val active = items.count {
                            it.status == DownloadStatus.QUEUED || it.status == DownloadStatus.DOWNLOADING
                        }
                        val bytes = completed.sumOf { entity ->
                            if (entity.totalBytes > 0L) entity.totalBytes else entity.bytesDownloaded
                        }
                        _downloadsState.value = UiState.Success(
                            DownloadsSummary(
                                items = items,
                                completedCount = completed.size,
                                activeCount = active,
                                totalCompletedBytes = bytes
                            )
                        )
                    }
                }
        }
    }

    fun removeHistoryEntry(playbackKey: String) {
        viewModelScope.launch {
            localLibrary.removeWatchEntry(playbackKey)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            localLibrary.clearWatchHistory()
        }
    }

    fun retryDownload(entity: DownloadEntity) {
        viewModelScope.launch {
            downloadRepository.retryDownload(entity)
        }
    }

    fun cancelDownload(downloadId: String) {
        viewModelScope.launch {
            downloadRepository.cancelDownload(downloadId)
        }
    }

    fun deleteDownload(downloadId: String) {
        viewModelScope.launch {
            downloadRepository.deleteDownload(downloadId)
        }
    }
}
