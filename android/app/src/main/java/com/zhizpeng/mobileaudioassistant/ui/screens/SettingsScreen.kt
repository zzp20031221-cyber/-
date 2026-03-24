package com.zhizpeng.mobileaudioassistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zhizpeng.mobileaudioassistant.ui.AppSettings
import com.zhizpeng.mobileaudioassistant.ui.preview.PreviewContainer
import com.zhizpeng.mobileaudioassistant.ui.preview.PreviewData

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onServerBaseUrlChanged: (String) -> Unit,
    onOffsetChanged: (Float) -> Unit,
    onToggleSubtitle: (Boolean) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("服务端地址", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = settings.serverBaseUrl,
                onValueChange = onServerBaseUrlChanged,
                singleLine = true,
                label = { Text("Base URL") },
            )

            Text("默认字幕偏移 ${settings.defaultOffsetMs.toInt()}ms")
            Slider(
                value = settings.defaultOffsetMs,
                valueRange = -2500f..2500f,
                onValueChange = onOffsetChanged,
            )

            Text("默认显示字幕")
            Switch(
                checked = settings.subtitlesEnabled,
                onCheckedChange = onToggleSubtitle,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun SettingsScreenPreview() {
    PreviewContainer {
        SettingsScreen(
            settings = PreviewData.settings,
            onServerBaseUrlChanged = {},
            onOffsetChanged = {},
            onToggleSubtitle = {},
        )
    }
}
