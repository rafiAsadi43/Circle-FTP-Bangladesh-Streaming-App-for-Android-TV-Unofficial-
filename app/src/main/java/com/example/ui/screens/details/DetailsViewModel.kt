package com.example.ui.screens.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.download.DownloadRepository
import com.example.data.local.DownloadEntity
import com.example.data.local.WatchHistoryEntity
import com.example.data.model.Episode
import com.example.data.model.MediaDetails
import com.example.data.model.UiState
import com.example.data.repository.LocalLibraryRepository
import com.example.data.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetailsViewModel(
    private val contentId: String,
    private val mediaRepository: MediaRepository,
    localLibrary: LocalLibraryRepository,
    private val downloadRepository: DownloadRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<MediaDetails>>(UiState.Loading)
    val uiState: StateFlow<UiState<MediaDetails>> = _uiState.asStateFlow()

    private val _selectedSeasonNumber = MutableStateFlow(1)
    val selectedSeasonNumber: StateFlow<Int> = _selectedSeasonNumber.asStateFlow()

    val watchEntries: StateFlow<List<WatchHistoryEntity>> =
        localLibrary.observeHistoryForContent(contentId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val downloadEntries: StateFlow<List<DownloadEntity>> =
        localLibrary.observeDownloadsForContent(contentId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        loadDetails()
    }

    fun loadDetails() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching {
                mediaRepository.getDetails(contentId)
            }.onSuccess { details ->
                if (details.seasons.isNotEmpty() && details.seasons.none { it.number == _selectedSeasonNumber.value }) {
                    _selectedSeasonNumber.value = details.seasons.first().number
                }
                _uiState.value = UiState.Success(details)
            }.onFailure { error ->
                _uiState.value = when (error) {
                    is NoSuchElementException -> UiState.Empty(
                        error.localizedMessage ?: "No details found for post #$contentId."
                    )
                    is com.example.data.repository.ContentFormatException -> UiState.Error(
                        error.message ?: "Unexpected content format returned by server."
                    )
                    else -> UiState.Error(
                        error.localizedMessage ?: "Failed to load details for post #$contentId."
                    )
                }
            }
        }
    }

    fun selectSeason(seasonNumber: Int) {
        _selectedSeasonNumber.value = seasonNumber
    }

    fun enqueueDownload(details: MediaDetails, episode: Episode? = null) {
        viewModelScope.launch {
            downloadRepository.enqueueDownload(details, episode)
        }
    }

    fun enqueueLinkDownload(details: MediaDetails, mediaLink: com.example.data.model.MediaLink) {
        viewModelScope.launch {
            downloadRepository.enqueueLinkDownload(details, mediaLink)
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
