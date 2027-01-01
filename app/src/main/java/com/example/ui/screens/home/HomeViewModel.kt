package com.example.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.WatchHistoryEntity
import com.example.data.model.CategoryRow
import com.example.data.model.MediaItem
import com.example.data.model.UiState
import com.example.data.repository.LocalLibraryRepository
import com.example.data.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomePayload(
    val featured: MediaItem?,
    val rows: List<CategoryRow>,
    val isSampleData: Boolean
)

class HomeViewModel(
    private val mediaRepository: MediaRepository,
    localLibrary: LocalLibraryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<HomePayload>>(UiState.Loading)
    val uiState: StateFlow<UiState<HomePayload>> = _uiState.asStateFlow()

    val continueWatching: StateFlow<List<WatchHistoryEntity>> =
        localLibrary.continueWatching.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allHistory: StateFlow<List<WatchHistoryEntity>> =
        localLibrary.allHistory.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        loadHome()
    }

    fun loadHome() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching {
                mediaRepository.getHomeFeed()
            }.onSuccess { feed ->
                _uiState.value = if (feed.rows.isEmpty()) {
                    UiState.Empty("No posts returned from ${mediaRepository.dataSourceLabel}.")
                } else {
                    UiState.Success(
                        HomePayload(
                            featured = feed.featuredItem,
                            rows = feed.rows,
                            isSampleData = feed.isSampleData
                        )
                    )
                }
            }.onFailure { error ->
                _uiState.value = UiState.Error(
                    error.localizedMessage ?: "Failed to load Home from CircleFTP API."
                )
            }
        }
    }
}
