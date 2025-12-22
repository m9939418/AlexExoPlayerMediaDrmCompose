package com.alex.yang.exoplayermediadrmcompose.feature.player.domain.usecase

import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import com.alex.yang.exoplayermediadrmcompose.DEBUG
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.model.PlaybackConfig
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.repository.PlaybackRepository
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
@OptIn(UnstableApi::class)
class DownloadForOfflineUseCase @Inject constructor(
    private val repository: PlaybackRepository
) {
    suspend operator fun invoke(config: PlaybackConfig) : DownloadForOfflineResult {
        val contentId = config.contentId
        Log.d(DEBUG, "DownloadForOffline:start contentId=$contentId")

        val (drmFormat, request) = runCatching {
            repository.prepareDownload(config).also {
                Log.d(DEBUG, "DownloadForOffline:prepared contentId=$contentId, drmMime=${it.first.sampleMimeType}")
            }
        }.getOrElse { e ->
            return DownloadForOfflineResult.Failed(
                contentId = contentId,
                stage = DownloadForOfflineResult.Stage.PREPARE_DOWNLOAD,
                error = e
            )
        }

        val keySetId = runCatching {
            repository.downloadOfflineLicense(config, drmFormat).also {
                Log.d(DEBUG, "DownloadForOffline:licenseDownloaded keySetIdBytes=${it.size}")
            }
        }.getOrElse { e ->
            return DownloadForOfflineResult.Failed(
                contentId = contentId,
                stage = DownloadForOfflineResult.Stage.DOWNLOAD_OFFLINE_LICENSE,
                error = e
            )
        }

        runCatching {
            repository.saveKeySetId(contentId, keySetId)
            Log.d(DEBUG, "DownloadForOffline:keySetIdSaved")
        }.getOrElse { e ->
            return DownloadForOfflineResult.Failed(
                contentId = contentId,
                stage = DownloadForOfflineResult.Stage.SAVE_KEYSET_ID,
                error = e
            )
        }

        runCatching {
            repository.enqueueDownload(request)
            Log.d(DEBUG, "DownloadForOffline:enqueueDownload requestId=${request.id}")
        }.getOrElse { e ->
            return DownloadForOfflineResult.Failed(
                contentId = contentId,
                stage = DownloadForOfflineResult.Stage.ENQUEUE_DOWNLOAD,
                error = e
            )
        }

        return DownloadForOfflineResult.Enqueued(
            contentId = contentId,
            requestId = request.id
        )
    }
}