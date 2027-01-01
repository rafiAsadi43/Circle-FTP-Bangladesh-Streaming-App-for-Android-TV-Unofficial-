package com.example.data.download

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.data.local.AppDatabase
import com.example.data.local.DownloadStatus
import com.example.data.network.NetworkModule
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

class MediaDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    companion object {
        const val KEY_DOWNLOAD_ID = "download_id"
        const val KEY_VIDEO_URL = "video_url"
        const val KEY_PROGRESS = "progress_percent"
        const val KEY_ERROR = "error_message"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val downloadId = inputData.getString(KEY_DOWNLOAD_ID)
            ?: return@withContext Result.failure(workDataOf(KEY_ERROR to "Missing download ID"))
        val videoUrl = inputData.getString(KEY_VIDEO_URL)
            ?: return@withContext Result.failure(workDataOf(KEY_ERROR to "Missing video URL"))

        val dao = AppDatabase.getInstance(applicationContext).downloadDao()
        val downloadsDir = File(applicationContext.filesDir, "downloads").apply { mkdirs() }
        val ext = videoUrl.substringBefore('?').substringAfterLast('.', "").lowercase()
            .takeIf { it in setOf("mp4", "mkv", "avi", "webm", "mov", "ts", "m4v", "zip", "rar") }
            ?: "bin"
        val safeFilename = downloadId.replace(Regex("[^a-zA-Z0-9._-]"), "_") + ".$ext"
        val targetFile = File(downloadsDir, safeFilename)
        val tempFile = File(downloadsDir, "$safeFilename.part")

        try {
            dao.updateProgress(
                downloadId = downloadId,
                status = DownloadStatus.DOWNLOADING,
                progressPercent = 0,
                bytesDownloaded = 0L,
                totalBytes = -1L,
                localFilePath = null,
                errorMessage = null
            )

            val request = Request.Builder()
                .url(videoUrl)
                .header("Referer", com.example.data.network.ServerConfig.VIDEO_REFERER)
                .build()
            NetworkModule.okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val msg = "Server returned HTTP ${response.code}"
                    dao.updateProgress(
                        downloadId = downloadId,
                        status = DownloadStatus.FAILED,
                        progressPercent = 0,
                        bytesDownloaded = 0L,
                        totalBytes = -1L,
                        localFilePath = null,
                        errorMessage = msg
                    )
                    return@withContext Result.failure(workDataOf(KEY_ERROR to msg))
                }

                val body = response.body ?: run {
                    val msg = "Empty response body"
                    dao.updateProgress(
                        downloadId = downloadId,
                        status = DownloadStatus.FAILED,
                        progressPercent = 0,
                        bytesDownloaded = 0L,
                        totalBytes = -1L,
                        localFilePath = null,
                        errorMessage = msg
                    )
                    return@withContext Result.failure(workDataOf(KEY_ERROR to msg))
                }

                val totalBytes = body.contentLength()
                var bytesDownloaded = 0L
                var lastReportedPercent = -1
                var lastUpdateMs = 0L

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            if (isStopped) {
                                tempFile.delete()
                                dao.updateProgress(
                                    downloadId = downloadId,
                                    status = DownloadStatus.CANCELLED,
                                    progressPercent = 0,
                                    bytesDownloaded = bytesDownloaded,
                                    totalBytes = totalBytes,
                                    localFilePath = null,
                                    errorMessage = "Cancelled"
                                )
                                return@withContext Result.failure(workDataOf(KEY_ERROR to "Cancelled"))
                            }

                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            bytesDownloaded += read

                            val percent = if (totalBytes > 0L) {
                                ((bytesDownloaded * 100L) / totalBytes).toInt().coerceIn(0, 99)
                            } else {
                                0
                            }
                            val now = System.currentTimeMillis()
                            if (percent != lastReportedPercent || now - lastUpdateMs > 600L) {
                                lastReportedPercent = percent
                                lastUpdateMs = now
                                setProgress(workDataOf(KEY_PROGRESS to percent))
                                dao.updateProgress(
                                    downloadId = downloadId,
                                    status = DownloadStatus.DOWNLOADING,
                                    progressPercent = percent,
                                    bytesDownloaded = bytesDownloaded,
                                    totalBytes = totalBytes,
                                    localFilePath = null,
                                    errorMessage = null
                                )
                            }
                        }
                        output.flush()
                    }
                }

                if (targetFile.exists()) targetFile.delete()
                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }

                dao.updateProgress(
                    downloadId = downloadId,
                    status = DownloadStatus.COMPLETED,
                    progressPercent = 100,
                    bytesDownloaded = targetFile.length(),
                    totalBytes = if (totalBytes > 0L) totalBytes else targetFile.length(),
                    localFilePath = targetFile.absolutePath,
                    errorMessage = null
                )
            }

            Result.success(workDataOf(KEY_PROGRESS to 100))
        } catch (ce: CancellationException) {
            tempFile.delete()
            dao.updateProgress(
                downloadId = downloadId,
                status = DownloadStatus.CANCELLED,
                progressPercent = 0,
                bytesDownloaded = 0L,
                totalBytes = -1L,
                localFilePath = null,
                errorMessage = "Cancelled"
            )
            throw ce
        } catch (e: Exception) {
            tempFile.delete()
            val message = e.localizedMessage ?: "Download failed"
            dao.updateProgress(
                downloadId = downloadId,
                status = DownloadStatus.FAILED,
                progressPercent = 0,
                bytesDownloaded = 0L,
                totalBytes = -1L,
                localFilePath = null,
                errorMessage = message
            )
            Result.failure(workDataOf(KEY_ERROR to message))
        }
    }
}
