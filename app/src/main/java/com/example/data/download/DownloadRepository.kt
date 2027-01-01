package com.example.data.download

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.data.local.DownloadEntity
import com.example.data.local.DownloadStatus
import com.example.data.model.Episode
import com.example.data.model.MediaDetails
import com.example.data.repository.LocalLibraryRepository
import com.example.data.repository.buildPlaybackKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class DownloadRepository(
    context: Context,
    private val localLibrary: LocalLibraryRepository
) {
    private val workManager: WorkManager = WorkManager.getInstance(context.applicationContext)

    suspend fun enqueueDownload(
        details: MediaDetails,
        episode: Episode? = null
    ) {
        val videoUrl = episode?.videoUrl ?: details.videoUrl ?: details.downloadUrl ?: return
        val downloadId = buildPlaybackKey(details.item.id, episode?.id)
        val subtitle = episode?.let {
            "S${it.seasonNumber.toString().padStart(2, '0')}E${it.episodeNumber.toString().padStart(2, '0')} · ${it.title}"
        }
        enqueueRawDownload(
            downloadId = downloadId,
            contentId = details.item.id,
            episodeId = episode?.id,
            title = details.item.title,
            subtitle = subtitle,
            year = details.item.year,
            quality = episode?.quality?.takeIf { it.isNotBlank() } ?: details.item.quality,
            sampleArtKey = details.item.sampleArtKey,
            posterFilename = details.item.posterFilename,
            url = videoUrl
        )
    }

    suspend fun enqueueLinkDownload(
        details: MediaDetails,
        mediaLink: com.example.data.model.MediaLink
    ) {
        val downloadId = buildPlaybackKey(details.item.id, mediaLink.id)
        enqueueRawDownload(
            downloadId = downloadId,
            contentId = details.item.id,
            episodeId = mediaLink.id,
            title = details.item.title,
            subtitle = mediaLink.title,
            year = details.item.year,
            quality = details.item.quality,
            sampleArtKey = details.item.sampleArtKey,
            posterFilename = details.item.posterFilename,
            url = mediaLink.link
        )
    }

    private suspend fun enqueueRawDownload(
        downloadId: String,
        contentId: String,
        episodeId: String?,
        title: String,
        subtitle: String?,
        year: Int,
        quality: String,
        sampleArtKey: String,
        posterFilename: String?,
        url: String
    ) {
        val request = OneTimeWorkRequestBuilder<MediaDownloadWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setInputData(
                workDataOf(
                    MediaDownloadWorker.KEY_DOWNLOAD_ID to downloadId,
                    MediaDownloadWorker.KEY_VIDEO_URL to url
                )
            )
            .addTag("reeldeck_download_$downloadId")
            .build()

        val entity = DownloadEntity(
            downloadId = downloadId,
            contentId = contentId,
            episodeId = episodeId,
            title = title,
            subtitle = subtitle,
            year = year,
            quality = quality,
            sampleArtKey = sampleArtKey,
            posterFilename = posterFilename,
            videoUrl = url,
            status = DownloadStatus.QUEUED,
            progressPercent = 0,
            workRequestId = request.id.toString()
        )
        localLibrary.saveDownload(entity)

        workManager.enqueueUniqueWork(
            "download_$downloadId",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    suspend fun retryDownload(entity: DownloadEntity) {
        val request = OneTimeWorkRequestBuilder<MediaDownloadWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setInputData(
                workDataOf(
                    MediaDownloadWorker.KEY_DOWNLOAD_ID to entity.downloadId,
                    MediaDownloadWorker.KEY_VIDEO_URL to entity.videoUrl
                )
            )
            .addTag("reeldeck_download_${entity.downloadId}")
            .build()

        localLibrary.saveDownload(
            entity.copy(
                status = DownloadStatus.QUEUED,
                progressPercent = 0,
                bytesDownloaded = 0L,
                errorMessage = null,
                workRequestId = request.id.toString(),
                updatedAt = System.currentTimeMillis()
            )
        )

        workManager.enqueueUniqueWork(
            "download_${entity.downloadId}",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    suspend fun cancelDownload(downloadId: String) {
        workManager.cancelUniqueWork("download_$downloadId")
        val existing = localLibrary.getDownloadById(downloadId)
        if (existing != null) {
            localLibrary.saveDownload(
                existing.copy(
                    status = DownloadStatus.CANCELLED,
                    errorMessage = "Cancelled by user",
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteDownload(downloadId: String) = withContext(Dispatchers.IO) {
        workManager.cancelUniqueWork("download_$downloadId")
        val existing = localLibrary.getDownloadById(downloadId)
        existing?.localFilePath?.let { path ->
            runCatching { File(path).delete() }
        }
        localLibrary.removeDownloadRecord(downloadId)
    }
}
