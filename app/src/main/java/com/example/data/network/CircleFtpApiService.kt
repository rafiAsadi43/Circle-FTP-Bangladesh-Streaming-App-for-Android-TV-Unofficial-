package com.example.data.network

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit interface implementing ONLY the GET endpoints captured in circleftp-api.md.
 */
interface CircleFtpApiService {

    @GET("home-page/getHomePagePosts")
    suspend fun getHomePagePosts(): HomePageResponseDto

    @GET("categories")
    suspend fun getCategories(): List<CategoryDto>

    @GET("posts")
    suspend fun getPostsByCategory(
        @Query(value = "categoryExact", encoded = true) categoryExact: String,
        @Query("page") page: Int = 1,
        @Query("order") order: String = "desc",
        @Query("limit") limit: Int = ServerConfig.DEFAULT_PAGE_LIMIT
    ): PostsResponseDto

    @GET("posts")
    suspend fun searchPosts(
        @Query("searchTerm") searchTerm: String,
        @Query("order") order: String = "desc"
    ): PostsResponseDto

    @GET("posts/{id}")
    suspend fun getPostDetails(
        @Path("id") id: String
    ): PostDetailsDto
}
