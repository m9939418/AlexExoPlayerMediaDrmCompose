package com.alex.yang.exoplayermediadrmcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alex.yang.exoplayermediadrmcompose.feature.player.presentation.PlayerScreen
import com.alex.yang.exoplayermediadrmcompose.feature.player.presentation.PlayerViewModel
import com.alex.yang.exoplayermediadrmcompose.ui.theme.AlexExoPlayerMediaDrmComposeTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlexExoPlayerMediaDrmComposeTheme {
                val viewModel = hiltViewModel<PlayerViewModel>()
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) { viewModel.init() }

                PlayerScreen(
                    state = state,
                    onSelectDemo = viewModel::selectDemo,
                    onPlayOnlineClick = viewModel::playOnline,
                    onDownloadClick = viewModel::download,
                    onPlayOfflineClick = viewModel::playOffline,
                    onDeleteOfflineClick = viewModel::deleteOfflineAssets
                )
            }
        }
    }
}