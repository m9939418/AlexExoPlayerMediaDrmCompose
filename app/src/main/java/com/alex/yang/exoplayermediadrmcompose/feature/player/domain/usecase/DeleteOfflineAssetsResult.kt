package com.alex.yang.exoplayermediadrmcompose.feature.player.domain.usecase

/**
 * Created by AlexYang on 2025/12/21.
 *
 *
 */
sealed interface DeleteOfflineAssetsResult {
    data class Success(
        val contentId: String,
        val removedDownload: Boolean,
        val releasedLicense: Boolean
    ) : DeleteOfflineAssetsResult

    data class Failed(
        val contentId: String,
        val stage: Stage,
        val error: Throwable
    ) : DeleteOfflineAssetsResult

    enum class Stage {
        REMOVE_DOWNLOAD,          // removeDownload(contentId)
        LOAD_KEYSET_ID,           // loadKeySetId(contentId)
        RELEASE_OFFLINE_LICENSE,  // releaseOfflineLicense(config, keySetId)
        CLEAR_KEYSET_ID           // clearKeySetId(contentId)
    }
}