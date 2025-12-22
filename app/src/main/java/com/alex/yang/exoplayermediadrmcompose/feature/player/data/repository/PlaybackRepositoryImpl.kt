package com.alex.yang.exoplayermediadrmcompose.feature.player.data.repository

import android.content.Context
import android.util.Log
import androidx.media3.common.Format
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import com.alex.yang.exoplayermediadrmcompose.DEBUG
import com.alex.yang.exoplayermediadrmcompose.core.download.AppDownloadService
import com.alex.yang.exoplayermediadrmcompose.core.util.AppForegroundTracker
import com.alex.yang.exoplayermediadrmcompose.feature.player.data.api.PlaybackApi
import com.alex.yang.exoplayermediadrmcompose.feature.player.data.local.LicenseStore
import com.alex.yang.exoplayermediadrmcompose.feature.player.data.mapper.toDomain
import com.alex.yang.exoplayermediadrmcompose.feature.player.data.media.DownloadPreparer
import com.alex.yang.exoplayermediadrmcompose.feature.player.data.media.OfflineLicenseManager
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.model.PlaybackConfig
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.repository.PlaybackRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
@UnstableApi
class PlaybackRepositoryImpl
@Inject constructor(
    @ApplicationContext private val context: Context,
    private val api: PlaybackApi,
    private val licenseStore: LicenseStore,
    private val downloadPreparer: DownloadPreparer,
    private val offlineLicenseManager: OfflineLicenseManager,
    private val downloadManager: DownloadManager,
    private val foregroundTracker: AppForegroundTracker
) : PlaybackRepository {
    override suspend fun loadConfig(contentId: String): PlaybackConfig {
        Log.d(DEBUG, "PlaybackRepositoryImpl:loadConfig contentId=$contentId")

        return api.getPlaybackConfig(contentId).toDomain()
    }

    override suspend fun loadKeySetId(contentId: String): ByteArray? {
        return licenseStore.load(contentId)
    }

    override suspend fun saveKeySetId(contentId: String, keySetId: ByteArray) {
        licenseStore.save(contentId, keySetId)
    }

    override suspend fun clearKeySetId(contentId: String) {
        licenseStore.clear(contentId)
    }

    override suspend fun prepareDownload(config: PlaybackConfig): Pair<Format, DownloadRequest> {
        Log.d(DEBUG, "PlaybackRepositoryImpl:prepareDownload contentId=${config.contentId}")

        val prepared = downloadPreparer.prepare(config)
        val drmFormat = requireNotNull(prepared.drmFormat) {
            "This content has no DRM info (drmFormat == null). Cannot download offline license."
        }
        return drmFormat to prepared.request
    }

    override suspend fun downloadOfflineLicense(
        config: PlaybackConfig,
        drmFormat: Format
    ): ByteArray {
        Log.d(DEBUG, "PlaybackRepositoryImpl:downloadOfflineLicense start")

        return offlineLicenseManager.downloadLicense(
            licenseUrl = config.licenseUrl,
            drmHeaders = config.drmHeaders,
            drmFormat = drmFormat
        )
    }

    override suspend fun releaseOfflineLicense(config: PlaybackConfig, keySetId: ByteArray) {
        Log.d(DEBUG, "PlaybackRepositoryImpl:releaseOfflineLicense keySetIdBytes=${keySetId.size}")

        offlineLicenseManager.releaseLicense(
            licenseUrl = config.licenseUrl,
            drmHeaders = config.drmHeaders,
            keySetId = keySetId
        )
    }

    override fun enqueueDownload(request: DownloadRequest) {
        Log.d(DEBUG, "PlaybackRepositoryImpl:enqueueDownload id=${request.id}")

        val foreground = foregroundTracker.isAppInForeground()
        DownloadService.sendAddDownload(
            context,
            AppDownloadService::class.java,
            request,
            foreground
        )
    }

    override fun removeDownload(contentId: String) {
        Log.d(DEBUG, "PlaybackRepositoryImpl:removeDownload contentId=$contentId")

        downloadManager.removeDownload(contentId)
    }
}