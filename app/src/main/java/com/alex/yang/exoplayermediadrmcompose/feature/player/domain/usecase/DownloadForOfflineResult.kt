package com.alex.yang.exoplayermediadrmcompose.feature.player.domain.usecase

/**
 * Created by AlexYang on 2025/12/21.
 *
 *
 */
sealed interface DownloadForOfflineResult {
    /**
     * 成功：代表「已完成 license 下載 + keySetId 保存 + 已 enqueue 下載」
     * 注意：這不代表下載內容已完成，只代表已成功進入下載排程。
     */
    data class Enqueued(
        val contentId: String,
        val requestId: String
    ) : DownloadForOfflineResult

    /**
     * 失敗：提供失敗階段與原始例外，VM/UI 可對應不同提示與復原策略。
     */
    data class Failed(
        val contentId: String,
        val stage: Stage,
        val error: Throwable
    ) : DownloadForOfflineResult

    enum class Stage {
        PREPARE_DOWNLOAD,        // prepareDownload(config)
        DOWNLOAD_OFFLINE_LICENSE,// downloadOfflineLicense(config, drmFormat)
        SAVE_KEYSET_ID,          // saveKeySetId(contentId, keySetId)
        ENQUEUE_DOWNLOAD         // enqueueDownload(request)
    }
}