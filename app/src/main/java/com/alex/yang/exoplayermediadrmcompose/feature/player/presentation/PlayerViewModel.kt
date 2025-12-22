package com.alex.yang.exoplayermediadrmcompose.feature.player.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import com.alex.yang.exoplayermediadrmcompose.DEBUG
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.model.DemoAsset
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.model.PlaybackConfig
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.model.demoAssets
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.usecase.BuildOfflineMediaItemUseCase
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.usecase.BuildOnlineMediaItemUseCase
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.usecase.DeleteOfflineAssetsResult
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.usecase.DeleteOfflineAssetsUseCase
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.usecase.DownloadForOfflineResult
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.usecase.DownloadForOfflineUseCase
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.usecase.LoadPlaybackConfigUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
@UnstableApi
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val loadPlaybackConfigUseCase: LoadPlaybackConfigUseCase,
    private val buildOnlineMediaItemUseCase: BuildOnlineMediaItemUseCase,
    private val buildOfflineMediaItemUseCase: BuildOfflineMediaItemUseCase,
    private val downloadForOfflineUseCase: DownloadForOfflineUseCase,
    private val deleteOfflineAssetsUseCase: DeleteOfflineAssetsUseCase,
    private val downloadManager: DownloadManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(PlayerUiState(isLoading = true))
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private val downloadListener = object : DownloadManager.Listener {
        override fun onDownloadChanged(
            downloadManager: DownloadManager,
            download: Download,
            finalException: Exception?
        ) {
            val currentId = _uiState.value.config?.contentId ?: return
            if (download.request.id != currentId) return

            val text = when (download.state) {
                Download.STATE_QUEUED -> "下載排隊中"
                Download.STATE_DOWNLOADING -> "下載中…"
                Download.STATE_COMPLETED -> "下載完成"
                Download.STATE_FAILED -> "下載失敗"
                Download.STATE_REMOVING -> "清除中…"
                Download.STATE_STOPPED -> "已暫停"
                Download.STATE_RESTARTING -> "重新開始中"
                else -> "下載狀態(state=${download.state})"
            }

            _uiState.update { it.copy(downloadStateText = text) }
        }

        override fun onDownloadRemoved(downloadManager: DownloadManager, download: Download) {
            val currentId = _uiState.value.config?.contentId ?: return
            if (download.request.id != currentId) return

            _uiState.update { it.copy(downloadStateText = "已清除完畢") }
        }
    }

    init {
        downloadManager.addListener(downloadListener)
    }

    override fun onCleared() {
        super.onCleared()
        downloadManager.removeListener(downloadListener)
    }

    fun selectDemo(index: Int) {
        viewModelScope.launch {
            val item = _uiState.value.demoList.getOrNull(index) ?: return@launch
            val contentId = item.id

            _uiState.update {
                it.copy(
                    isLoading = true,
                    message = null,
                    mediaItem = null,
                    downloadStateText = null,
                    selectedIndex = index,
                )
            }

            runCatching { loadPlaybackConfigUseCase(contentId) }
                .onSuccess { playbackConfig ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            config = playbackConfig
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, message = e.message) }
                }
        }
    }

    fun init() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, message = null) }

        runCatching {
            val item = _uiState.value.demoList[0]
            val contentId = item.id
            loadPlaybackConfigUseCase(contentId)
        }.onSuccess { playbackConfig ->
            _uiState.update { it.copy(isLoading = false, config = playbackConfig) }
        }.onFailure { e ->
            _uiState.update { it.copy(isLoading = false, message = e.message) }
        }
    }

    fun playOnline() {
        Log.d(DEBUG, "PlayerViewModel:playOnline")
        val config = _uiState.value.config ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(mediaItem = buildOnlineMediaItemUseCase(config), message = null) }
        }
    }

    fun download() = viewModelScope.launch {
        Log.d(DEBUG, "PlayerViewModel:downloadOffline")
        val config = _uiState.value.config ?: return@launch

        _uiState.update { it.copy(downloadStateText = "下載開始…", message = null) }

        when (val result = downloadForOfflineUseCase(config)) {
            is DownloadForOfflineResult.Enqueued -> {
                _uiState.update {
                    it.copy(
                        downloadStateText = "已加入下載佇列（requestId=${result.requestId}）",
                        message = null
                    )
                }
            }

            is DownloadForOfflineResult.Failed -> {
                val stageText = when (result.stage) {
                    DownloadForOfflineResult.Stage.PREPARE_DOWNLOAD -> "準備下載失敗（可能是解析 manifest/track 失敗）"
                    DownloadForOfflineResult.Stage.DOWNLOAD_OFFLINE_LICENSE -> "離線授權下載失敗（license 取得失敗）"
                    DownloadForOfflineResult.Stage.SAVE_KEYSET_ID -> "離線授權保存失敗（本地儲存失敗）"
                    DownloadForOfflineResult.Stage.ENQUEUE_DOWNLOAD -> "下載啟動失敗（enqueue 失敗）"
                }

                _uiState.update {
                    it.copy(
                        downloadStateText = stageText,
                        message = result.error.message ?: "Unknown error"
                    )
                }

                Log.e(
                    DEBUG,
                    "PlayerViewModel:downloadOffline failed stage=${result.stage}",
                    result.error
                )
            }
        }
    }

    fun playOffline() = viewModelScope.launch {
        Log.d(DEBUG, "PlayerViewModel:playOffline")
        val config = _uiState.value.config ?: return@launch

        _uiState.update { it.copy(message = null, downloadStateText = null) }

        runCatching { buildOfflineMediaItemUseCase(config) }
            .onSuccess { item -> _uiState.update { it.copy(mediaItem = item, message = null) } }
            .onFailure { e -> _uiState.update { it.copy(message = e.message) } }
    }

    fun deleteOfflineAssets() = viewModelScope.launch {
        Log.d(DEBUG, "PlayerViewModel:deleteOfflineAssets")
        val config = _uiState.value.config ?: return@launch

        _uiState.update { it.copy(isLoading = true, message = null, downloadStateText = null) }

        when (val result = deleteOfflineAssetsUseCase(config)) {
            is DeleteOfflineAssetsResult.Success -> {
                _uiState.update { it.copy(message = "已刪除離線資料") }
            }

            is DeleteOfflineAssetsResult.Failed -> {
                _uiState.update {
                    it.copy(message = "刪除失敗：${result.stage} / ${result.error.message}")
                }
            }
        }
    }

    data class PlayerUiState(
        val isLoading: Boolean = false,
        val message: String? = null,
        val config: PlaybackConfig? = null,
        val mediaItem: MediaItem? = null,
        val downloadStateText: String? = null,
        val demoList: List<DemoAsset> = demoAssets,
        val selectedIndex: Int = 0
    )
}