package com.alex.yang.exoplayermediadrmcompose.feature.player.domain.model

/**
 * Created by AlexYang on 2025/12/19.
 *
 *
 */
data class PlaybackConfig(
    val contentId: String,
    val contentUrl: String,
    val licenseUrl: String,
    val drmHeaders: Map<String, String>
)
