package com.example.di

import android.content.Context
import com.example.data.download.DownloadRepository
import com.example.data.local.AppDatabase
import com.example.data.network.NetworkModule
import com.example.data.repository.LocalLibraryRepository
import com.example.data.repository.MediaRepository
import com.example.data.repository.RetrofitMediaRepository

/**
 * Manual dependency container for ReelDeck backed by the real CircleFTP API.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val database: AppDatabase by lazy { AppDatabase.getInstance(appContext) }

    val mediaRepository: MediaRepository by lazy {
        RetrofitMediaRepository(NetworkModule.apiService)
    }

    val localLibraryRepository: LocalLibraryRepository by lazy {
        LocalLibraryRepository(
            watchHistoryDao = database.watchHistoryDao(),
            downloadDao = database.downloadDao()
        )
    }

    val downloadRepository: DownloadRepository by lazy {
        DownloadRepository(
            context = appContext,
            localLibrary = localLibraryRepository
        )
    }
}
