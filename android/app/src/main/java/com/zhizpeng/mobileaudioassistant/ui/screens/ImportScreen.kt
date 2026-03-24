package com.zhizpeng.mobileaudioassistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleUiStatus
import com.zhizpeng.mobileaudioassistant.ui.AppUiState
import com.zhizpeng.mobileaudioassistant.ui.preview.PreviewContainer
import com.zhizpeng.mobileaudioassistant.ui.preview.PreviewData

@Composable
fun ImportScreen(
    state: AppUiState,
    onPickVideo: () -> Unit,
    onGenerateSubtitle: () -> Unit,
    onOpenPlayer: () -> Unit,
    onOpenJobs: () -> Unit,
) {
    val video = state.currentVideo
    if (video == null) {
        Card {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("还没有选择视频", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("V1 只支持本地 mp4，先选择文件再生成字幕。")
                OutlinedButton(onClick = onPickVideo) { Text("选择本地 mp4") }
            }
        }
        return
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(video.displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("大小 ${video.sizeBytes / 1024 / 1024} MB")
            Text("时长 ${video.durationMs / 1000} 秒")
            Text("指纹 ${video.fingerprint}")
        }
    }

    Card {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("当前状态", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(state.importProgress.message)
            if (state.importProgress.isBusy) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    enabled = !state.importProgress.isBusy,
                    onClick = onGenerateSubtitle,
                ) {
                    Text("生成字幕")
                }
                OutlinedButton(
                    enabled = state.currentTrack != null || state.importProgress.status == SubtitleUiStatus.Ready,
                    onClick = onOpenPlayer,
                ) {
                    Text("直接播放")
                }
                OutlinedButton(onClick = onOpenJobs) {
                    Text("查看任务")
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852, name = "Import Processing")
@Composable
private fun ImportScreenProcessingPreview() {
    PreviewContainer {
        ImportScreen(
            state = PreviewData.importProcessingState,
            onPickVideo = {},
            onGenerateSubtitle = {},
            onOpenPlayer = {},
            onOpenJobs = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852, name = "Import Ready")
@Composable
private fun ImportScreenReadyPreview() {
    PreviewContainer {
        ImportScreen(
            state = PreviewData.importReadyState,
            onPickVideo = {},
            onGenerateSubtitle = {},
            onOpenPlayer = {},
            onOpenJobs = {},
        )
    }
}
