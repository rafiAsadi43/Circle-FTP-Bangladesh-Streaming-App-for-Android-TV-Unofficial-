package com.example.data.repository

import com.example.data.model.CategoryRow
import com.example.data.model.Episode
import com.example.data.model.HomeFeed
import com.example.data.model.MediaCategory
import com.example.data.model.MediaDetails
import com.example.data.model.MediaItem
import com.example.data.model.MediaLink
import com.example.data.model.MediaType
import com.example.data.model.PagedResult
import com.example.data.model.Season
import com.example.data.network.CategoryDto
import com.example.data.network.CircleFtpApiService
import com.example.data.network.PostDetailsDto
import com.example.data.network.PostDto
import com.example.data.network.ServerConfig
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * Thrown when a details response's "content" field does not match the expected
 * structure for its "type", or when "type" is unrecognized.
 */
class ContentFormatException(message: String) : Exception(message)

/**
 * Real Retrofit implementation backed strictly by the endpoints and fields
 * documented in circleftp-api.md.
 */
class RetrofitMediaRepository(
    private val apiService: CircleFtpApiService
) : MediaRepository {

    override val isSampleData: Boolean = false
    override val dataSourceLabel: String = "CircleFTP API"

    @Volatile
    private var cachedCategories: List<MediaCategory>? = null

    override suspend fun getHomeFeed(): HomeFeed {
        val response = apiService.getHomePagePosts()
        val rows = mutableListOf<CategoryRow>()

        if (response.latestPost.isNotEmpty()) {
            rows += CategoryRow(
                category = MediaCategory(
                    id = LATEST_ROW_ID,
                    name = "Latest",
                    isBrowseable = false
                ),
                items = response.latestPost.map { it.toDomainItem() }
            )
        }

        if (response.mostVisitedPosts.isNotEmpty()) {
            rows += CategoryRow(
                category = MediaCategory(
                    id = MOST_VISITED_ROW_ID,
                    name = "Most Visited",
                    isBrowseable = false
                ),
                items = response.mostVisitedPosts.map { it.toDomainItem() }
            )
        }

        response.categoryPosts.forEach { group ->
            if (group.posts.isNotEmpty()) {
                val categoryName = group.name?.takeIf { it.isNotBlank() } ?: "Category ${group.id}"
                rows += CategoryRow(
                    category = MediaCategory(
                        id = group.id,
                        name = categoryName,
                        isBrowseable = true
                    ),
                    items = group.posts.map { it.toDomainItem() }
                )
            }
        }

        val featured = response.latestPost.firstOrNull()?.toDomainItem()
            ?: response.mostVisitedPosts.firstOrNull()?.toDomainItem()
            ?: rows.firstOrNull()?.items?.firstOrNull()

        return HomeFeed(
            featuredItem = featured,
            rows = rows,
            isSampleData = false
        )
    }

    override suspend fun getHomeRows(): List<CategoryRow> = getHomeFeed().rows

    override suspend fun getCategories(): List<MediaCategory> {
        val mapped = apiService.getCategories().map { it.toDomainCategory() }
        cachedCategories = mapped
        return mapped
    }

    override suspend fun getCategory(categoryId: Int): MediaCategory? {
        val all = cachedCategories ?: getCategories()
        for (cat in all) {
            if (cat.id == categoryId) return cat
            cat.subCategories.firstOrNull { it.id == categoryId }?.let { return it }
        }
        return null
    }

    override suspend fun getCategoryPage(
        categoryId: Int,
        page: Int,
        pageSize: Int
    ): PagedResult<MediaItem> {
        val response = apiService.getPostsByCategory(
            categoryExact = categoryId.toString(),
            page = page,
            order = "desc",
            limit = pageSize.coerceAtLeast(1).coerceAtMost(ServerConfig.DEFAULT_PAGE_LIMIT)
        )
        val pagination = response.pagination
        return PagedResult(
            items = response.posts.map { it.toDomainItem() },
            page = pagination?.active ?: page,
            totalPages = (pagination?.pages ?: 1).coerceAtLeast(1),
            totalItems = pagination?.total ?: response.posts.size
        )
    }

    override suspend fun getSubcategoryPage(
        parentCategoryId: Int,
        subCategoryId: Int,
        page: Int,
        pageSize: Int
    ): PagedResult<MediaItem> {
        val response = apiService.getPostsByCategory(
            categoryExact = "$parentCategoryId,$subCategoryId",
            page = page,
            order = "desc",
            limit = pageSize.coerceAtLeast(1).coerceAtMost(ServerConfig.DEFAULT_PAGE_LIMIT)
        )
        val pagination = response.pagination
        return PagedResult(
            items = response.posts.map { it.toDomainItem() },
            page = pagination?.active ?: page,
            totalPages = (pagination?.pages ?: 1).coerceAtLeast(1),
            totalItems = pagination?.total ?: response.posts.size
        )
    }

    override suspend fun search(
        query: String,
        categoryId: Int?,
        page: Int,
        pageSize: Int
    ): PagedResult<MediaItem> {
        val trimmed = query.trim()
        val response = if (trimmed.isNotEmpty()) {
            apiService.searchPosts(searchTerm = trimmed, order = "desc")
        } else if (categoryId != null) {
            apiService.getPostsByCategory(
                categoryExact = categoryId.toString(),
                page = page,
                order = "desc",
                limit = pageSize.coerceAtLeast(1).coerceAtMost(ServerConfig.DEFAULT_PAGE_LIMIT)
            )
        } else {
            val home = apiService.getHomePagePosts()
            return PagedResult(
                items = (home.latestPost + home.mostVisitedPosts)
                    .distinctBy { it.id }
                    .map { it.toDomainItem() },
                page = 1,
                totalPages = 1,
                totalItems = (home.latestPost + home.mostVisitedPosts).distinctBy { it.id }.size
            )
        }
        val items = response.posts.map { it.toDomainItem() }
        val pagination = response.pagination
        return PagedResult(
            items = items,
            page = pagination?.active ?: 1,
            totalPages = (pagination?.pages ?: 1).coerceAtLeast(1),
            totalItems = pagination?.total ?: items.size
        )
    }

    override suspend fun getDetails(contentId: String): MediaDetails {
        val dto = apiService.getPostDetails(contentId)
        return parsePostDetails(dto)
    }

    companion object {
        const val LATEST_ROW_ID = -1
        const val MOST_VISITED_ROW_ID = -2

        internal fun parsePostDetails(dto: PostDetailsDto): MediaDetails {
            val rawType = dto.type.trim()
            val mediaType = mapMediaType(rawType)
            val baseItem = MediaItem(
                id = dto.id.toString(),
                title = pickTitle(dto.name, dto.title, dto.id),
                year = parseYear(dto.year),
                quality = dto.quality?.trim().orEmpty(),
                posterFilename = dto.image?.takeIf { it.isNotBlank() }
                    ?: dto.imageSm?.takeIf { it.isNotBlank() },
                sampleArtKey = proceduralKeyForId(dto.id),
                type = mediaType,
                rawType = rawType,
                durationLabel = dto.watchTime?.trim().orEmpty()
            )
            val synopsis = dto.metaData?.trim().orEmpty()
            val content = dto.content

            return when (mediaType) {
                MediaType.SINGLE_VIDEO -> {
                    val url = requireContentUrlString(content, rawType)
                    MediaDetails(
                        item = baseItem,
                        synopsis = synopsis,
                        videoUrl = url,
                        isSampleData = false
                    )
                }

                MediaType.SINGLE_FILE -> {
                    val url = requireContentUrlString(content, rawType)
                    MediaDetails(
                        item = baseItem,
                        synopsis = synopsis,
                        downloadUrl = url,
                        isSampleData = false
                    )
                }

                MediaType.MULTI_VIDEO -> {
                    val links = requireLinkList(content, rawType, dto.id, isDownloadOnly = false)
                    MediaDetails(
                        item = baseItem,
                        synopsis = synopsis,
                        links = links,
                        isSampleData = false
                    )
                }

                MediaType.MULTI_FILE -> {
                    val links = requireLinkList(content, rawType, dto.id, isDownloadOnly = true)
                    MediaDetails(
                        item = baseItem,
                        synopsis = synopsis,
                        links = links,
                        isSampleData = false
                    )
                }

                MediaType.SERIES -> {
                    val seasons = requireSeasons(content, dto.id, baseItem.quality)
                    MediaDetails(
                        item = baseItem,
                        synopsis = synopsis,
                        seasons = seasons,
                        isSampleData = false
                    )
                }

                MediaType.UNKNOWN -> {
                    throw ContentFormatException(
                        "Unsupported content type '$rawType'. Expected one of: singleVideo, singleFile, multiVideo, multiFile, series."
                    )
                }
            }
        }

        private fun requireContentUrlString(content: JsonElement?, rawType: String): String {
            if (content == null) {
                throw ContentFormatException(
                    "Missing 'content' field for type '$rawType'. Expected a URL string."
                )
            }
            val primitive = content as? JsonPrimitive
                ?: throw ContentFormatException(
                    "Unexpected 'content' format for type '$rawType': expected a URL string, but got ${content::class.simpleName}."
                )
            if (!primitive.isString) {
                throw ContentFormatException(
                    "Unexpected 'content' format for type '$rawType': expected a JSON string URL."
                )
            }
            val url = primitive.content.trim()
            if (url.isEmpty()) {
                throw ContentFormatException(
                    "The 'content' URL for type '$rawType' is empty."
                )
            }
            return url
        }

        private fun requireLinkList(
            content: JsonElement?,
            rawType: String,
            postId: Long,
            isDownloadOnly: Boolean
        ): List<MediaLink> {
            if (content == null) {
                throw ContentFormatException(
                    "Missing 'content' field for type '$rawType'. Expected a list of {\"title\", \"link\"} items."
                )
            }
            val array = content as? JsonArray
                ?: throw ContentFormatException(
                    "Unexpected 'content' format for type '$rawType': expected a JSON array of {\"title\", \"link\"} objects, but got ${content::class.simpleName}."
                )
            if (array.isEmpty()) {
                throw ContentFormatException(
                    "No items found inside 'content' for type '$rawType'."
                )
            }
            return array.mapIndexed { index, element ->
                val obj = element as? JsonObject
                    ?: throw ContentFormatException(
                        "Invalid item #${index + 1} in '$rawType' content: expected an object with 'title' and 'link'."
                    )
                val link = obj.readNonBlankString("link")
                    ?: throw ContentFormatException(
                        "Item #${index + 1} in '$rawType' content is missing a valid 'link' string."
                    )
                val title = obj.readNonBlankString("title") ?: "Item ${index + 1}"
                MediaLink(
                    id = "${postId}_link_${index + 1}",
                    title = title,
                    link = link,
                    isDownloadOnly = isDownloadOnly
                )
            }
        }

        private fun requireSeasons(
            content: JsonElement?,
            postId: Long,
            defaultQuality: String
        ): List<Season> {
            if (content == null) {
                throw ContentFormatException(
                    "Missing 'content' field for type 'series'. Expected a list of seasons with episodes."
                )
            }
            val seasonArray = content as? JsonArray
                ?: throw ContentFormatException(
                    "Unexpected 'content' format for type 'series': expected a JSON array of seasons, but got ${content::class.simpleName}."
                )
            if (seasonArray.isEmpty()) {
                throw ContentFormatException(
                    "No seasons found inside 'content' for type 'series'."
                )
            }
            return seasonArray.mapIndexed { sIndex, seasonEl ->
                val seasonObj = seasonEl as? JsonObject
                    ?: throw ContentFormatException(
                        "Invalid season #${sIndex + 1} in 'series' content: expected an object with 'seasonName' and 'episodes'."
                    )
                val seasonName = seasonObj.readNonBlankString("seasonName") ?: "Season ${sIndex + 1}"
                val episodesEl = seasonObj["episodes"]
                    ?: throw ContentFormatException(
                        "Season '$seasonName' is missing the 'episodes' field."
                    )
                val episodesArray = episodesEl as? JsonArray
                    ?: throw ContentFormatException(
                        "Season '$seasonName' has an unexpected 'episodes' format: expected a JSON array."
                    )
                val episodes = episodesArray.mapIndexed { eIndex, epEl ->
                    val epObj = epEl as? JsonObject
                        ?: throw ContentFormatException(
                            "Invalid episode #${eIndex + 1} in '$seasonName': expected an object with 'title' and 'link'."
                        )
                    val link = epObj.readNonBlankString("link")
                        ?: throw ContentFormatException(
                            "Episode #${eIndex + 1} in '$seasonName' is missing a valid 'link' string."
                        )
                    val epTitle = epObj.readNonBlankString("title") ?: "Episode ${eIndex + 1}"
                    Episode(
                        id = "${postId}_s${sIndex + 1}_e${eIndex + 1}",
                        seasonNumber = sIndex + 1,
                        episodeNumber = eIndex + 1,
                        title = epTitle,
                        quality = defaultQuality,
                        videoUrl = link
                    )
                }
                if (episodes.isEmpty()) {
                    throw ContentFormatException("Season '$seasonName' contains no episodes.")
                }
                Season(
                    number = sIndex + 1,
                    title = seasonName,
                    episodes = episodes
                )
            }
        }

        private fun JsonObject.readNonBlankString(key: String): String? {
            val primitive = this[key] as? JsonPrimitive ?: return null
            if (!primitive.isString) return null
            return primitive.content.trim().takeIf { it.isNotEmpty() }
        }

        private fun mapMediaType(rawType: String): MediaType = when (rawType.trim()) {
            "singleVideo" -> MediaType.SINGLE_VIDEO
            "singleFile" -> MediaType.SINGLE_FILE
            "multiVideo" -> MediaType.MULTI_VIDEO
            "multiFile" -> MediaType.MULTI_FILE
            "series" -> MediaType.SERIES
            else -> MediaType.UNKNOWN
        }

        private fun parseYear(year: JsonPrimitive?): Int =
            year?.contentOrNull?.trim()?.take(4)?.toIntOrNull() ?: 0

        private fun pickTitle(name: String?, title: String?, id: Long): String =
            name?.trim()?.takeIf { it.isNotEmpty() }
                ?: title?.trim()?.takeIf { it.isNotEmpty() }
                ?: "Post #$id"

        private fun proceduralKeyForId(id: Long): String =
            "procedural_${(kotlin.math.abs(id) % 6L) + 1L}"

        private fun PostDto.toDomainItem(): MediaItem {
            val rawType = type.trim()
            return MediaItem(
                id = id.toString(),
                title = pickTitle(name, title, id),
                year = parseYear(year),
                quality = quality?.trim().orEmpty(),
                posterFilename = imageSm?.takeIf { it.isNotBlank() }
                    ?: image?.takeIf { it.isNotBlank() },
                sampleArtKey = proceduralKeyForId(id),
                type = mapMediaType(rawType),
                rawType = rawType,
                durationLabel = watchTime?.trim().orEmpty()
            )
        }

        private fun CategoryDto.toDomainCategory(): MediaCategory = MediaCategory(
            id = id,
            name = name?.trim()?.takeIf { it.isNotEmpty() } ?: "Category $id",
            parentId = parentId,
            subCategories = subCategory.map { it.toDomainCategory() },
            isBrowseable = true
        )
    }
}
