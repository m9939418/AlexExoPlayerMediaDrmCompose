package com.alex.yang.exoplayermediadrmcompose.feature.player.domain.usecase

import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import com.alex.yang.exoplayermediadrmcompose.feature.player.data.media.DrmMediaItemFactory
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.model.PlaybackConfig
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.repository.PlaybackRepository
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
@OptIn(UnstableApi::class)
class BuildOfflineMediaItemUseCase @Inject constructor(
    private val repository: PlaybackRepository,
    private val downloadManager: DownloadManager
) {
    suspend operator fun invoke(config: PlaybackConfig): MediaItem {
        val keySetId = requireNotNull(repository.loadKeySetId(config.contentId)) {
            "No offline license found. Please download first."
        }

        val download = requireNotNull(
            runCatching { downloadManager.downloadIndex.getDownload(config.contentId) }.getOrNull()
        ) { "No download found for contentId=${config.contentId}. Please download first." }

        require(download.state == Download.STATE_COMPLETED) {
            "Download not completed (state=${download.state})."
        }

        val baseItem = download.request.toMediaItem()
        return DrmMediaItemFactory.offline(baseItem, config, keySetId)
    }
}