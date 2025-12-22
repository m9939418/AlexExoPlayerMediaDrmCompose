package com.alex.yang.exoplayermediadrmcompose.feature.player.data.media

import androidx.core.net.toUri
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.model.PlaybackConfig

/**
 * Created by AlexYang on 2025/12/19.
 *
 *
 */
object DrmMediaItemFactory {
    fun online(config: PlaybackConfig): MediaItem {
        val drm = MediaItem.DrmConfiguration.Builder(C.WIDEVINE_UUID)
            .setLicenseUri(config.licenseUrl)
            .setLicenseRequestHeaders(config.drmHeaders)
            .build()

        return MediaItem.Builder()
            .setMediaId(config.contentId)
            .setUri(config.contentUrl.toUri())
            .setDrmConfiguration(drm)
            .build()
    }

    fun offline(
        baseItem: MediaItem,
        config: PlaybackConfig,
        keySetId: ByteArray
    ): MediaItem {
        val drm = MediaItem.DrmConfiguration.Builder(C.WIDEVINE_UUID)
            .setLicenseUri(config.licenseUrl)
            .setLicenseRequestHeaders(config.drmHeaders)
            .setKeySetId(keySetId)
            .build()

        return baseItem.buildUpon()
            .setMediaId(config.contentId)
            .setDrmConfiguration(drm)
            .build()
    }
}