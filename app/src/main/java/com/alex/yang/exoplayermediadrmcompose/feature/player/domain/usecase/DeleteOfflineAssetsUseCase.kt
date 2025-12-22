package com.alex.yang.exoplayermediadrmcompose.feature.player.domain.usecase

import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.model.PlaybackConfig
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.repository.PlaybackRepository
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
class DeleteOfflineAssetsUseCase @Inject constructor(
    private val repository: PlaybackRepository
) {
    suspend operator fun invoke(config: PlaybackConfig): DeleteOfflineAssetsResult {
        val contentId = config.contentId

        // 1. removeDownload
        val removedDownload = try {
            repository.removeDownload(contentId)
            true
        } catch (e: Throwable) {
            return DeleteOfflineAssetsResult.Failed(
                contentId = contentId,
                stage = DeleteOfflineAssetsResult.Stage.REMOVE_DOWNLOAD,
                error = e
            )
        }

        // 2. loadKeySetId
        val keySetId = try {
            repository.loadKeySetId(contentId)
        } catch (e: Throwable) {
            return DeleteOfflineAssetsResult.Failed(
                contentId = contentId,
                stage = DeleteOfflineAssetsResult.Stage.LOAD_KEYSET_ID,
                error = e
            )
        }

        // 3. releaseOfflineLicense
        val releasedLicense = if (keySetId != null) {
            try {
                repository.releaseOfflineLicense(config, keySetId)
                true
            } catch (e: Throwable) {
                return DeleteOfflineAssetsResult.Failed(
                    contentId = contentId,
                    stage = DeleteOfflineAssetsResult.Stage.RELEASE_OFFLINE_LICENSE,
                    error = e
                )
            }
        } else {
            false
        }

        // 4. clearKeySetId
        try {
            repository.clearKeySetId(contentId)
        } catch (e: Throwable) {
            return DeleteOfflineAssetsResult.Failed(
                contentId = contentId,
                stage = DeleteOfflineAssetsResult.Stage.CLEAR_KEYSET_ID,
                error = e
            )
        }

        return DeleteOfflineAssetsResult.Success(
            contentId = contentId,
            removedDownload = removedDownload,
            releasedLicense = releasedLicense
        )
    }
}
