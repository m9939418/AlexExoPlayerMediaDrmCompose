package com.alex.yang.exoplayermediadrmcompose.core.download

import android.app.Notification
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadNotificationHelper
import androidx.media3.exoplayer.offline.DownloadService
import androidx.media3.exoplayer.scheduler.Scheduler
import com.alex.yang.exoplayermediadrmcompose.core.di.DownloadEntryPoint
import com.alex.yang.exoplayermediadrmcompose.core.notification.NotificationChannels.DEFAULT_ID
import dagger.hilt.android.EntryPointAccessors

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
class AppDownloadService : DownloadService(
    1,
    DEFAULT_FOREGROUND_NOTIFICATION_UPDATE_INTERVAL,
    DEFAULT_ID,
    android.R.string.untitled,
    0
) {
    private val entryPoint: DownloadEntryPoint by lazy(LazyThreadSafetyMode.NONE) {
        EntryPointAccessors.fromApplication(applicationContext, DownloadEntryPoint::class.java)
    }

    private val notificationHelper: DownloadNotificationHelper by lazy(LazyThreadSafetyMode.NONE) {
        entryPoint.notificationHelper()
    }

    override fun getDownloadManager(): DownloadManager = entryPoint.downloadManager()

    override fun getScheduler(): Scheduler = entryPoint.scheduler()

    override fun getForegroundNotification(
        downloads: MutableList<Download>,
        notMetRequirements: Int
    ): Notification =
        notificationHelper.buildProgressNotification(
            this,
            android.R.drawable.stat_sys_download,
            null,
            "Downloading…",
            downloads,
            notMetRequirements
        )
}