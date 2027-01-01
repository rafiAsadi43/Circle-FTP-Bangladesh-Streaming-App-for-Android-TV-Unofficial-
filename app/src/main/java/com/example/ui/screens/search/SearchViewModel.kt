package com.example.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.MediaCategory
import com.example.data.model.MediaItem
import com.example.data.model.UiState
import com.example.data.repository.MediaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SearchResultsPayload(
    val items: List<MediaItem>,
    val query: String,
    val selectedCategoryId: Int?,
    val currentPage: Int,
    val totalPages: Int,
    val totalItems: Int,
    val hasMore: Boolean,
    val isLoadingMore: Boolean = false
)

class SearchViewModel(
    private val mediaRepository: MediaRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<Int?>(null)
    val selectedCategoryId: StateFlow<Int?> = _selectedCategoryId.asStateFlow()

    private val _categories = MutableStateFlow<List<MediaCategory>>(emptyList())
    val categories: StateFlow<List<MediaCategory>> = _categories.asStateFlow()

    private val _uiState = MutableStateFlow<UiState<SearchResultsPayload>>(UiState.Loading)
    val uiState: StateFlow<UiState<SearchResultsPayload>> = _uiState.asStateFlow()

    val suggestedQueries = listOf("4K HDR", "Monsoon", "2026", "Anime", "Bangla", "Sci-Fi")

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            runCatching { mediaRepository.getCategories() }
                .onSuccess { _categories.value = it }
        }
        executeSearch(immediate = true)
    }

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
        executeSearch(immediate = false)
    }

    fun selectCategory(categoryId: Int?) {
        _selectedCategoryId.value = if (_selectedCategoryId.value == categoryId) null else categoryId
        executeSearch(immediate = true)
    }

    fun retry() {
        executeSearch(immediate = true)
    }

    fun clearFilters() {
        _query.value = ""
        _selectedCategoryId.value = null
        executeSearch(immediate = true)
    }

    private fun executeSearch(immediate: Boolean) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (!immediate) delay(280L)
            val currentQuery = _query.value
            val currentCat = _selectedCategoryId.value
            _uiState.value = UiState.Loading
            runCatching {
                mediaRepository.search(
                    query = currentQuery,
                    categoryId = currentCat,
                    page = 1,
                    pageSize = 12
                )
            }.onSuccess { result ->
                if (result.items.isEmpty()) {
                    val hint = if (currentQuery.isBlank()) {
                        "No sample titles match the selected filter."
                    } else {
                        "No titles matched \"$currentQuery\". Try a different keyword, year, or quality."
                    }
                    _uiState.value = UiState.Empty(hint)
                } else {
                    _uiState.value = UiState.Success(
                        SearchResultsPayload(
                            items = result.items,
                            query = currentQuery,
                            selectedCategoryId = currentCat,
                            currentPage = result.page,
                            totalPages = result.totalPages,
                            totalItems = result.totalItems,
                            hasMore = result.hasMore
                        )
                    )
                }
            }.onFailure { error ->
                _uiState.value = UiState.Error(
                    error.localizedMessage ?: "Search request failed."
                )
            }
        }
    }

    fun loadMore() {
        val current = (_uiState.value as? UiState.Success)?.data ?: return
        if (!current.hasMore || current.isLoadingMore) return
        _uiState.value = UiState.Success(current.copy(isLoadingMore = true))
        viewModelScope.launch {
            runCatching {
                mediaRepository.search(
                    query = current.query,
                    categoryId = current.selectedCategoryId,
                    page = current.currentPage + 1,
                    pageSize = 12
                )
            }.onSuccess { next ->
                _uiState.value = UiState.Success(
                    current.copy(
                        items = (current.items + next.items).distinctBy { it.id },
                        currentPage = next.page,
                        totalPages = next.totalPages,
                        totalItems = next.totalItems,
                        hasMore = next.hasMore,
                        isLoadingMore = false
                    )
                )
            }.onFailure {
                _uiState.value = UiState.Success(current.copy(isLoadingMore = false))
            }
        }
    }
}
