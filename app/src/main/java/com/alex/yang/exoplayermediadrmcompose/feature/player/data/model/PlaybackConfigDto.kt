package com.alex.yang.exoplayermediadrmcompose.feature.player.data.model

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
data class PlaybackConfigDto(
    val contentId: String?,
    val contentUrl: String?,
    val licenseUrl: String?,
    val drmHeaders: Map<String, String> = emptyMap()
)
