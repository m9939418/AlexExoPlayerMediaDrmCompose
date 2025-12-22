package com.alex.yang.exoplayermediadrmcompose.feature.player.domain.model

/**
 * Created by AlexYang on 2025/12/21.
 *
 *
 */
data class DemoAsset(
    val id: String,
    val title: String,
    val subtitle: String,
    val mpdUrl: String
)

val demoAssets = listOf(
    DemoAsset(
        id = "sintel_widevine",
        title = "Sintel",
        subtitle = "DASH • Widevine • multicodec",
        mpdUrl = "https://storage.googleapis.com/shaka-demo-assets/sintel-widevine/dash.mpd"
    ),
    DemoAsset(
        id = "angel_one_widevine",
        title = "Angel One",
        subtitle = "DASH • Widevine • multilingual • multicodec",
        mpdUrl = "https://storage.googleapis.com/shaka-demo-assets/angel-one-widevine/dash.mpd"
    )
)
