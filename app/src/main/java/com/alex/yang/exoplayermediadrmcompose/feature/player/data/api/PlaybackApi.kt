package com.alex.yang.exoplayermediadrmcompose.feature.player.data.api

import com.alex.yang.exoplayermediadrmcompose.feature.player.data.model.PlaybackConfigDto

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
interface PlaybackApi {
    suspend fun getPlaybackConfig(contentId: String): PlaybackConfigDto
}
