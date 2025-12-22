package com.alex.yang.exoplayermediadrmcompose.feature.player.domain.usecase

import androidx.media3.common.MediaItem
import com.alex.yang.exoplayermediadrmcompose.feature.player.data.media.DrmMediaItemFactory
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.model.PlaybackConfig
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/19.
 *
 *
 */
class BuildOnlineMediaItemUseCase @Inject constructor() {
    operator fun invoke(config: PlaybackConfig): MediaItem =
        DrmMediaItemFactory.online(config)
}