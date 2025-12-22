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
fun OnlineCard(
    state: PlayerViewModel.PlayerUiState,
    onSelectDemo: (Int) -> Unit,
    onPlayOnlineClick: () -> Unit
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
                text = "1. Online play（MediaDRM）"
            )

            DemoPickerDropdown(
                modifier = Modifier.fillMaxWidth(),
                list = state.demoList,
                selectedIndex = state.selectedIndex,
                onSelectClick = onSelectDemo
            )

            HorizontalDivider()

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onPlayOnlineClick
            ) {
                Text(text = "PLAY")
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
fun OnlineCardPreview() {
    AlexExoPlayerMediaDrmComposeTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            OnlineCard(
                state = PlayerViewModel.PlayerUiState(
                    isLoading = false
                ),
                onSelectDemo = {},
                onPlayOnlineClick = {}
            )
        }
    }
}