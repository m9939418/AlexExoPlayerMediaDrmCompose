package com.alex.yang.exoplayermediadrmcompose.core.di

import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadNotificationHelper
import androidx.media3.exoplayer.scheduler.Scheduler
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Created by AlexYang on 2025/12/21.
 *
 *
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface DownloadEntryPoint {
    fun downloadManager(): DownloadManager
    fun notificationHelper(): DownloadNotificationHelper
    fun scheduler(): Scheduler
}