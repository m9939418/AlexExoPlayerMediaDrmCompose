package com.alex.yang.exoplayermediadrmcompose.feature.player.data.mapper

import com.alex.yang.exoplayermediadrmcompose.feature.player.data.model.PlaybackConfigDto
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.model.PlaybackConfig

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
fun PlaybackConfigDto.toDomain() =
    PlaybackConfig(
        contentId = contentId.orEmpty(),
        contentUrl = contentUrl.orEmpty(),
        licenseUrl = licenseUrl.orEmpty(),
        drmHeaders = drmHeaders
    )