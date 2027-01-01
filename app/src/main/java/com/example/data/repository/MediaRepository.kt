package com.example.data.repository

import com.example.data.model.CategoryRow
import com.example.data.model.HomeFeed
import com.example.data.model.MediaCategory
import com.example.data.model.MediaDetails
import com.example.data.model.MediaItem
import com.example.data.model.PagedResult

/**
 * Abstraction layer between the UI/ViewModels and the CircleFTP API.
 */
interface MediaRepository {
    val isSampleData: Boolean
    val dataSourceLabel: String

    suspend fun getHomeFeed(): HomeFeed
    suspend fun getHomeRows(): List<CategoryRow>
    suspend fun getCategories(): List<MediaCategory>
    suspend fun getCategory(categoryId: Int): MediaCategory?
    suspend fun getCategoryPage(
        categoryId: Int,
        page: Int,
        pageSize: Int = 50
    ): PagedResult<MediaItem>

    suspend fun getSubcategoryPage(
        parentCategoryId: Int,
        subCategoryId: Int,
        page: Int,
        pageSize: Int = 50
    ): PagedResult<MediaItem>

    suspend fun search(
        query: String,
        categoryId: Int? = null,
        page: Int = 1,
        pageSize: Int = 50
    ): PagedResult<MediaItem>

    suspend fun getDetails(contentId: String): MediaDetails
}
