package com.alex.yang.exoplayermediadrmcompose.feature.player.domain.repository

import androidx.annotation.OptIn
import androidx.media3.common.Format
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.DownloadRequest
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.model.PlaybackConfig

/**
 * Created by AlexYang on 2025/12/19.
 *
 *
 */
@OptIn(UnstableApi::class)
interface PlaybackRepository {
    suspend fun loadConfig(contentId: String): PlaybackConfig

    suspend fun loadKeySetId(contentId: String): ByteArray?
    suspend fun saveKeySetId(contentId: String, keySetId: ByteArray)
    suspend fun clearKeySetId(contentId: String)

    suspend fun prepareDownload(config: PlaybackConfig): Pair<Format, DownloadRequest>

    suspend fun downloadOfflineLicense(config: PlaybackConfig, drmFormat: Format): ByteArray
    suspend fun releaseOfflineLicense(config: PlaybackConfig, keySetId: ByteArray)

    fun enqueueDownload(request: DownloadRequest)
    fun removeDownload(contentId: String)
}