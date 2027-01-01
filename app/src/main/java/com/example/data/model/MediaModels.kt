package com.example.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class MediaType {
    SINGLE_VIDEO,
    SINGLE_FILE,
    MULTI_VIDEO,
    MULTI_FILE,
    SERIES,
    UNKNOWN
}

@Serializable
data class MediaCategory(
    val id: Int,
    val name: String,
    val description: String = "",
    val itemCount: Int = 0,
    val parentId: Int? = null,
    val subCategories: List<MediaCategory> = emptyList(),
    val isBrowseable: Boolean = true
)

@Serializable
data class MediaItem(
    val id: String,
    val title: String,
    val year: Int = 0,
    val quality: String = "",
    val posterFilename: String? = null,
    val sampleArtKey: String = "procedural_1",
    val categoryIds: List<Int> = emptyList(),
    val type: MediaType = MediaType.UNKNOWN,
    val rawType: String = "",
    val durationLabel: String = "",
    val ratingLabel: String = ""
)

@Serializable
data class MediaLink(
    val id: String,
    val title: String,
    val link: String,
    val isDownloadOnly: Boolean = false
)

@Serializable
data class Episode(
    val id: String,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val title: String,
    val durationLabel: String = "",
    val durationMs: Long = 0L,
    val fileSizeLabel: String = "",
    val quality: String = "",
    val videoUrl: String
)

@Serializable
data class Season(
    val number: Int,
    val title: String,
    val episodes: List<Episode>
)

@Serializable
data class MediaDetails(
    val item: MediaItem,
    val synopsis: String = "",
    val genres: List<String> = emptyList(),
    val audioLanguages: List<String> = emptyList(),
    val subtitleLanguages: List<String> = emptyList(),
    val fileSizeLabel: String = "",
    val durationMs: Long = 0L,
    val videoUrl: String? = null,
    val downloadUrl: String? = null,
    val links: List<MediaLink> = emptyList(),
    val seasons: List<Season> = emptyList(),
    val isSampleData: Boolean = false
)

@Serializable
data class CategoryRow(
    val category: MediaCategory,
    val items: List<MediaItem>
)

data class HomeFeed(
    val featuredItem: MediaItem?,
    val rows: List<CategoryRow>,
    val isSampleData: Boolean = false
)

data class PagedResult<T>(
    val items: List<T>,
    val page: Int,
    val totalPages: Int,
    val totalItems: Int
) {
    val hasMore: Boolean get() = page < totalPages
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Empty(val message: String = "Nothing to display yet.") : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
