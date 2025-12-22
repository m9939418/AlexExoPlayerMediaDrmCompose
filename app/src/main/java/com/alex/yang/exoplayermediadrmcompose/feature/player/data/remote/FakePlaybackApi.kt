package com.alex.yang.exoplayermediadrmcompose.feature.player.data.remote

import com.alex.yang.exoplayermediadrmcompose.feature.player.data.api.PlaybackApi
import com.alex.yang.exoplayermediadrmcompose.feature.player.data.model.PlaybackConfigDto
import com.alex.yang.exoplayermediadrmcompose.feature.player.data.remote.ShakaWidevineDemo.LICENSE_URL

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
class FakePlaybackApi : PlaybackApi {
    override suspend fun getPlaybackConfig(contentId: String): PlaybackConfigDto {
        return when (contentId) {
            "angel_one_widevine" -> PlaybackConfigDto(
                contentId = "angel_one_widevine",
                contentUrl = "https://storage.googleapis.com/shaka-demo-assets/angel-one-widevine/dash.mpd",
                licenseUrl = LICENSE_URL,
                drmHeaders = emptyMap()
            )

            else -> PlaybackConfigDto(
                contentId = "sintel_widevine",
                contentUrl = "https://storage.googleapis.com/shaka-demo-assets/sintel-widevine/dash.mpd",
                licenseUrl = LICENSE_URL,
                drmHeaders = emptyMap()
            )
        }
    }
}