@file:OptIn(ExperimentalMaterial3Api::class)

package com.alex.yang.exoplayermediadrmcompose.feature.player.presentation.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.model.DemoAsset
import com.alex.yang.exoplayermediadrmcompose.ui.theme.AlexExoPlayerMediaDrmComposeTheme

/**
 * Created by AlexYang on 2025/12/21.
 *
 *
 */
@Composable
fun DemoPickerDropdown(
    modifier: Modifier = Modifier,
    list: List<DemoAsset>,
    selectedIndex: Int,
    onSelectClick: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val selected = list.getOrNull(selectedIndex)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp)
    ) {
        ExposedDropdownMenuBox(
            modifier = Modifier.fillMaxWidth(),
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                modifier = Modifier
                    .menuAnchor(
                        type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                        enabled = true
                    )
                    .fillMaxWidth(),
                readOnly = true,
                singleLine = true,
                label = { Text(text = "Select Demo") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                value = selected?.title.orEmpty(),
                onValueChange = {}
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                list.forEachIndexed { index, item ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    style = MaterialTheme.typography.bodyLarge,
                                    text = item.title
                                )

                                Text(
                                    style = MaterialTheme.typography.bodySmall,
                                    text = item.subtitle
                                )
                            }
                        },
                        onClick = {
                            expanded = false
                            onSelectClick(index)
                        }
                    )
                }
            }
        }

        if (selected != null) {
            Spacer(Modifier.height(10.dp))

            Text(
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                text = selected.mpdUrl
            )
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
fun DemoPickerDropdownPreview() {
    AlexExoPlayerMediaDrmComposeTheme {
        DemoPickerDropdown(
            list = listOf(
                DemoAsset(
                    id = "sintel",
                    title = "Sintel",
                    subtitle = "DASH • Widevine • multicodec",
                    mpdUrl = "https://storage.googleapis.com/shaka-demo-assets/sintel-widevine/dash.mpd"
                ),
                DemoAsset(
                    id = "angel_one",
                    title = "Angel One",
                    subtitle = "DASH • Widevine • multilingual • multicodec",
                    mpdUrl = "https://storage.googleapis.com/shaka-demo-assets/angel-one-widevine/dash.mpd"
                )
            ),
            selectedIndex = 0,
            onSelectClick = {}
        )
    }
}