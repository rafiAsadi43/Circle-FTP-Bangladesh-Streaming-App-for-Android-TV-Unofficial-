package com.example.data.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

@Serializable
data class HomePageResponseDto(
    @SerialName("latestPost") val latestPost: List<PostDto> = emptyList(),
    @SerialName("categoryPosts") val categoryPosts: List<HomeCategoryGroupDto> = emptyList(),
    @SerialName("mostVisitedPosts") val mostVisitedPosts: List<PostDto> = emptyList()
)

@Serializable
data class HomeCategoryGroupDto(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String? = null,
    @SerialName("posts") val posts: List<PostDto> = emptyList()
)

/**
 * Post DTO matching circleftp-api.md.
 * Everything except [id] and [type] is optional because fields vary by endpoint.
 */
@Serializable
data class PostDto(
    @SerialName("id") val id: Long,
    @SerialName("type") val type: String,
    @SerialName("title") val title: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("image") val image: String? = null,
    @SerialName("imageSm") val imageSm: String? = null,
    @SerialName("quality") val quality: String? = null,
    @SerialName("watchTime") val watchTime: String? = null,
    @SerialName("year") val year: JsonPrimitive? = null,
    @SerialName("metaData") val metaData: String? = null
)

@Serializable
data class CategoryDto(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String? = null,
    @SerialName("type") val type: String? = null,
    @SerialName("parentId") val parentId: Int? = null,
    @SerialName("subCategory") val subCategory: List<CategoryDto> = emptyList()
)

@Serializable
data class PaginationDto(
    @SerialName("total") val total: Int = 0,
    @SerialName("active") val active: Int = 1,
    @SerialName("limit") val limit: Int = ServerConfig.DEFAULT_PAGE_LIMIT,
    @SerialName("pages") val pages: Int = 1
)

@Serializable
data class PostsResponseDto(
    @SerialName("posts") val posts: List<PostDto> = emptyList(),
    @SerialName("pagination") val pagination: PaginationDto? = null
)

/**
 * Details DTO matching circleftp-api.md.
 * [content] is kept as a raw [JsonElement] so we can validate and parse it strictly
 * according to [type] and surface a readable error if the payload shape differs.
 */
@Serializable
data class PostDetailsDto(
    @SerialName("id") val id: Long,
    @SerialName("type") val type: String,
    @SerialName("title") val title: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("image") val image: String? = null,
    @SerialName("imageSm") val imageSm: String? = null,
    @SerialName("quality") val quality: String? = null,
    @SerialName("watchTime") val watchTime: String? = null,
    @SerialName("year") val year: JsonPrimitive? = null,
    @SerialName("metaData") val metaData: String? = null,
    @SerialName("content") val content: JsonElement? = null
)
