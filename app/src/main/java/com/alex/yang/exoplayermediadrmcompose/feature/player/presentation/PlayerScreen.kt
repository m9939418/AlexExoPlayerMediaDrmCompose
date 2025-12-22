package com.alex.yang.exoplayermediadrmcompose.feature.player.presentation

import android.content.res.Configuration
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import com.alex.yang.exoplayermediadrmcompose.DEBUG
import com.alex.yang.exoplayermediadrmcompose.core.di.PlayerEntryPoint
import com.alex.yang.exoplayermediadrmcompose.feature.player.presentation.component.OfflineCard
import com.alex.yang.exoplayermediadrmcompose.feature.player.presentation.component.OnlineCard
import com.alex.yang.exoplayermediadrmcompose.ui.theme.AlexExoPlayerMediaDrmComposeTheme
import dagger.hilt.android.EntryPointAccessors

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
@Composable
fun PlayerScreen(
    modifier: Modifier = Modifier,
    state: PlayerViewModel.PlayerUiState,
    onSelectDemo: (Int) -> Unit = {},
    onPlayOnlineClick: () -> Unit = {},
    onDownloadClick: () -> Unit = {},
    onPlayOfflineClick: () -> Unit = {},
    onDeleteOfflineClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val lifecycleOwner = LocalLifecycleOwner.current

    val player = remember(appContext) {
        EntryPointAccessors
            .fromApplication(appContext, PlayerEntryPoint::class.java)
            .exoPlayer()
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                Log.d(DEBUG, "error=${error.errorCodeName} msg=${error.message}")
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                Log.d(DEBUG, "state=$playbackState (IDLE=1 BUFFERING=2 READY=3 ENDED=4)")
            }
        }
        player.addListener(listener)

        onDispose {
            player.removeListener(listener)

            player.playWhenReady = false
            player.stop()
            player.clearMediaItems()
        }
    }

    DisposableEffect(lifecycleOwner, player) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    player.playWhenReady = false
                    player.pause()
                }

                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.mediaItem) {
        val item = state.mediaItem ?: return@LaunchedEffect

        Log.d(DEBUG, "setMediaItem mediaId=${item.mediaId} uri=${item.localConfiguration?.uri}")

        player.stop()
        player.clearMediaItems()
        player.setMediaItem(item)
        player.prepare()
        player.playWhenReady = true
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.height(80.dp))

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            factory = { PlayerView(it).apply { this.player = player } },
            update = { it.player = player }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                OnlineCard(
                    state = state,
                    onSelectDemo = onSelectDemo,
                    onPlayOnlineClick = onPlayOnlineClick
                )
            }

            item {
                OfflineCard(
                    state = state,
                    onDownloadClick = onDownloadClick,
                    onPlayOfflineClick = onPlayOfflineClick,
                    onDeleteOfflineClick = onDeleteOfflineClick
                )
            }

            item {
                state.message?.let {
                    Text(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        text = it
                    )
                }

                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = false,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    name = "Light Mode"
)
@Preview(
    showBackground = true,
    showSystemUi = false,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Dark Mode"
)
@Composable
fun PlayerScreenPreview() {
    AlexExoPlayerMediaDrmComposeTheme {
        PlayerScreen(
            state = PlayerViewModel.PlayerUiState(
                isLoading = false
            )
        )
    }
}