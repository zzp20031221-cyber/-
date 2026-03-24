package com.zhizpeng.mobileaudioassistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zhizpeng.mobileaudioassistant.core.model.VideoAsset
import com.zhizpeng.mobileaudioassistant.ui.AppUiState
import com.zhizpeng.mobileaudioassistant.ui.preview.PreviewContainer
import com.zhizpeng.mobileaudioassistant.ui.preview.PreviewData

@Composable
fun HomeScreen(
    state: AppUiState,
    onPickVideo: () -> Unit,
    onOpenJobs: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectRecentVideo: (VideoAsset) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "HarmonyOS 4 本地日语视频中文字幕",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "V1 已接入本地 mp4 选择、指纹计算、服务端任务轮询和播放器字幕叠加骨架。",
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onPickVideo) { Text("选择视频") }
                OutlinedButton(onClick = onOpenJobs) { Text("任务列表") }
                OutlinedButton(onClick = onOpenSettings) { Text("设置") }
            }
        }
    }

    Text(
        text = "最近导入",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )

    if (state.recentVideos.isEmpty()) {
        Text(
            text = "还没有最近视频，点击右下角的“选片”或上方按钮开始。",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
                .padding(16.dp),
        )
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(state.recentVideos) { video ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectRecentVideo(video) },
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(video.displayName, fontWeight = FontWeight.Medium)
                        Text(
                            text = "时长 ${video.durationMs / 1000}s · ${video.sizeBytes / 1024 / 1024} MB",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            text = "指纹 ${video.fingerprint.take(16)}…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun HomeScreenPreview() {
    PreviewContainer {
        HomeScreen(
            state = PreviewData.homeState,
            onPickVideo = {},
            onOpenJobs = {},
            onOpenSettings = {},
            onSelectRecentVideo = {},
        )
    }
}
