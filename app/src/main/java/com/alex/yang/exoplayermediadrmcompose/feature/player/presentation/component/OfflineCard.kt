package com.alex.yang.exoplayermediadrmcompose.feature.player.presentation.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alex.yang.exoplayermediadrmcompose.feature.player.presentation.PlayerViewModel
import com.alex.yang.exoplayermediadrmcompose.ui.theme.AlexExoPlayerMediaDrmComposeTheme

/**
 * Created by AlexYang on 2025/12/21.
 *
 *
 */
@Composable
fun OfflineCard(
    state: PlayerViewModel.PlayerUiState,
    onDownloadClick: () -> Unit,
    onPlayOfflineClick: () -> Unit,
    onDeleteOfflineClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                style = MaterialTheme.typography.titleMedium,
                text = "2. Offline Play（MediaDRM）"
            )

            Text(
                style = MaterialTheme.typography.bodySmall,
                text = "點擊 Download 下載影片，點擊 Play 離線播放，點擊 Clear Cache 清除快取。",
            )

            HorizontalDivider()

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onDownloadClick
            ) {
                Text(text = "DOWNLOAD")
            }

            state.downloadStateText?.let {
                Text(
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    text = "下載狀態：${state.downloadStateText}"
                )
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onPlayOfflineClick
            ) {
                Text(text = "PLAY")
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onDeleteOfflineClick
            ) {
                Text(text = "CLEAR CACHE")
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
fun OfflineCardPreview() {
    AlexExoPlayerMediaDrmComposeTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            OfflineCard(
                state = PlayerViewModel.PlayerUiState(
                    isLoading = false,
                    downloadStateText = "下載中 50%"
                ),
                onDownloadClick = {},
                onPlayOfflineClick = {},
                onDeleteOfflineClick = {}
            )
        }
    }
}