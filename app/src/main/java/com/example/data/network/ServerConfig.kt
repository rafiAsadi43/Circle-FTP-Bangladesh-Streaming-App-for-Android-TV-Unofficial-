package com.example.data.network

/**
 * Single source of truth for CircleFTP server URLs and headers
 * captured in circleftp-api.md.
 */
object ServerConfig {
    const val BASE_WEB_URL = "http://new.circleftp.net/"
    const val API_BASE_URL = "http://new.circleftp.net:5000/api/"
    const val POSTER_BASE_URL = "http://new.circleftp.net:5000/uploads/"
    const val VIDEO_REFERER = "http://new.circleftp.net/"
    const val DEFAULT_PAGE_LIMIT = 50

    fun posterUrl(filename: String): String =
        if (filename.startsWith("http://") || filename.startsWith("https://")) {
            filename
        } else {
            "$POSTER_BASE_URL${filename.trimStart('/')}"
        }
}
