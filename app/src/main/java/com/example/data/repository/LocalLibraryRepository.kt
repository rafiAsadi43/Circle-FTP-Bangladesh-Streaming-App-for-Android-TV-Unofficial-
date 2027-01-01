package com.example.data.repository

import com.example.data.local.DownloadDao
import com.example.data.local.DownloadEntity
import com.example.data.local.WatchHistoryDao
import com.example.data.local.WatchHistoryEntity
import kotlinx.coroutines.flow.Flow

class LocalLibraryRepository(
    private val watchHistoryDao: WatchHistoryDao,
    private val downloadDao: DownloadDao
) {
    val allHistory: Flow<List<WatchHistoryEntity>> = watchHistoryDao.observeAllHistory()
    val continueWatching: Flow<List<WatchHistoryEntity>> = watchHistoryDao.observeContinueWatching()
    val allDownloads: Flow<List<DownloadEntity>> = downloadDao.observeAllDownloads()

    fun observeHistoryForContent(contentId: String): Flow<List<WatchHistoryEntity>> =
        watchHistoryDao.observeForContent(contentId)

    fun observeDownloadsForContent(contentId: String): Flow<List<DownloadEntity>> =
        downloadDao.observeForContent(contentId)

    suspend fun getWatchEntry(playbackKey: String): WatchHistoryEntity? =
        watchHistoryDao.getByPlaybackKey(playbackKey)

    suspend fun savePlaybackProgress(entry: WatchHistoryEntity) {
        watchHistoryDao.upsert(entry)
    }

    suspend fun removeWatchEntry(playbackKey: String) {
        watchHistoryDao.deleteByKey(playbackKey)
    }

    suspend fun clearWatchHistory() {
        watchHistoryDao.clearAll()
    }

    suspend fun getDownloadById(downloadId: String): DownloadEntity? =
        downloadDao.getById(downloadId)

    suspend fun saveDownload(entity: DownloadEntity) {
        downloadDao.upsert(entity)
    }

    suspend fun removeDownloadRecord(downloadId: String) {
        downloadDao.deleteById(downloadId)
    }
}

fun buildPlaybackKey(contentId: String, episodeId: String?): String =
    if (episodeId.isNullOrBlank()) contentId else "$contentId::$episodeId"
