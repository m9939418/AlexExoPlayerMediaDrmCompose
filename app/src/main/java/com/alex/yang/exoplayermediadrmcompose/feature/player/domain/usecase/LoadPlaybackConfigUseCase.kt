package com.alex.yang.exoplayermediadrmcompose.feature.player.domain.usecase

import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.model.PlaybackConfig
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.repository.PlaybackRepository
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/19.
 *
 *
 */
class LoadPlaybackConfigUseCase @Inject constructor(
    private val repository: PlaybackRepository
) {
    suspend operator fun invoke(contentId: String): PlaybackConfig =
        repository.loadConfig(contentId)
}