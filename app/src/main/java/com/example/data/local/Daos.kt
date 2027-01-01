package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchHistoryDao {
    @Query("SELECT * FROM watch_history ORDER BY lastWatchedAt DESC")
    fun observeAllHistory(): Flow<List<WatchHistoryEntity>>

    @Query("SELECT * FROM watch_history WHERE completed = 0 AND positionMs > 1000 ORDER BY lastWatchedAt DESC")
    fun observeContinueWatching(): Flow<List<WatchHistoryEntity>>

    @Query("SELECT * FROM watch_history WHERE contentId = :contentId ORDER BY lastWatchedAt DESC")
    fun observeForContent(contentId: String): Flow<List<WatchHistoryEntity>>

    @Query("SELECT * FROM watch_history WHERE playbackKey = :playbackKey LIMIT 1")
    suspend fun getByPlaybackKey(playbackKey: String): WatchHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: WatchHistoryEntity)

    @Query("DELETE FROM watch_history WHERE playbackKey = :playbackKey")
    suspend fun deleteByKey(playbackKey: String)

    @Query("DELETE FROM watch_history")
    suspend fun clearAll()
}

@Dao
interface DownloadDao {
    @Query("SELECT * FROM downloads ORDER BY updatedAt DESC")
    fun observeAllDownloads(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE contentId = :contentId ORDER BY updatedAt DESC")
    fun observeForContent(contentId: String): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE downloadId = :downloadId LIMIT 1")
    suspend fun getById(downloadId: String): DownloadEntity?

    @Query("SELECT * FROM downloads WHERE downloadId = :downloadId LIMIT 1")
    fun observeById(downloadId: String): Flow<DownloadEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: DownloadEntity)

    @Query(
        """
        UPDATE downloads
        SET status = :status,
            progressPercent = :progressPercent,
            bytesDownloaded = :bytesDownloaded,
            totalBytes = :totalBytes,
            localFilePath = :localFilePath,
            errorMessage = :errorMessage,
            updatedAt = :updatedAt
        WHERE downloadId = :downloadId
        """
    )
    suspend fun updateProgress(
        downloadId: String,
        status: String,
        progressPercent: Int,
        bytesDownloaded: Long,
        totalBytes: Long,
        localFilePath: String?,
        errorMessage: String?,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM downloads WHERE downloadId = :downloadId")
    suspend fun deleteById(downloadId: String)

    @Query("DELETE FROM downloads")
    suspend fun clearAll()
}
