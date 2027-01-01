package com.example.ui.screens.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.WatchHistoryEntity
import com.example.data.model.MediaCategory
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

data class CategoryPagePayload(
    val category: MediaCategory,
    val items: List<MediaItem>,
    val currentPage: Int,
    val totalPages: Int,
    val totalItems: Int,
    val hasMore: Boolean,
    val isLoadingMore: Boolean = false,
    val loadMoreError: String? = null
)

class CategoryViewModel(
    private val categoryId: Int,
    private val mediaRepository: MediaRepository,
    localLibrary: LocalLibraryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<CategoryPagePayload>>(UiState.Loading)
    val uiState: StateFlow<UiState<CategoryPagePayload>> = _uiState.asStateFlow()

    val history: StateFlow<List<WatchHistoryEntity>> =
        localLibrary.allHistory.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val pageSize = 50

    init {
        loadFirstPage()
    }

    fun loadFirstPage() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching {
                val category = mediaRepository.getCategory(categoryId)
                    ?: MediaCategory(categoryId, "Category #$categoryId", "CircleFTP category", 0)
                val page = mediaRepository.getCategoryPage(categoryId, page = 1, pageSize = pageSize)
                category to page
            }.onSuccess { (category, page) ->
                if (page.items.isEmpty()) {
                    _uiState.value = UiState.Empty("No titles found in ${category.name} (/category/$categoryId).")
                } else {
                    _uiState.value = UiState.Success(
                        CategoryPagePayload(
                            category = category,
                            items = page.items,
                            currentPage = page.page,
                            totalPages = page.totalPages,
                            totalItems = page.totalItems,
                            hasMore = page.hasMore
                        )
                    )
                }
            }.onFailure { error ->
                _uiState.value = UiState.Error(
                    error.localizedMessage ?: "Failed to load category #$categoryId."
                )
            }
        }
    }

    fun loadNextPage() {
        val current = (_uiState.value as? UiState.Success)?.data ?: return
        if (!current.hasMore || current.isLoadingMore) return

        _uiState.value = UiState.Success(current.copy(isLoadingMore = true, loadMoreError = null))
        viewModelScope.launch {
            val nextPageNumber = current.currentPage + 1
            runCatching {
                mediaRepository.getCategoryPage(categoryId, page = nextPageNumber, pageSize = pageSize)
            }.onSuccess { next ->
                val merged = (current.items + next.items).distinctBy { it.id }
                _uiState.value = UiState.Success(
                    current.copy(
                        items = merged,
                        currentPage = next.page,
                        totalPages = next.totalPages,
                        totalItems = next.totalItems,
                        hasMore = next.hasMore,
                        isLoadingMore = false,
                        loadMoreError = null
                    )
                )
            }.onFailure { error ->
                _uiState.value = UiState.Success(
                    current.copy(
                        isLoadingMore = false,
                        loadMoreError = error.localizedMessage ?: "Couldn't load page $nextPageNumber."
                    )
                )
            }
        }
    }
}
