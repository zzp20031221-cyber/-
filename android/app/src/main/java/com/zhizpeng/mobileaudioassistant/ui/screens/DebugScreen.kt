package com.zhizpeng.mobileaudioassistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zhizpeng.mobileaudioassistant.ui.AppUiState
import com.zhizpeng.mobileaudioassistant.ui.debug.DebugPreset
import com.zhizpeng.mobileaudioassistant.ui.preview.PreviewContainer
import com.zhizpeng.mobileaudioassistant.ui.preview.PreviewData

@Composable
fun DebugScreen(
    state: AppUiState,
    onApplyPreset: (DebugPreset) -> Unit,
    onOpenHome: () -> Unit,
) {
    val overviewPresets = listOf(
        DebugPreset.HomeEmpty,
        DebugPreset.HomeRecent,
        DebugPreset.JobsList,
        DebugPreset.SettingsPage,
    )
    val workflowPresets = listOf(
        DebugPreset.ImportIdle,
        DebugPreset.ImportProcessing,
        DebugPreset.ImportFailed,
        DebugPreset.ImportReady,
        DebugPreset.PlayerReady,
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("开发调试面板", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "这里的按钮会直接把 App 状态切到内置假数据场景，方便你快速预演界面和页面跳转。",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    "提示：这些状态主要用于 UI 调试，不会保证文件 Uri、播放器或上传链路真的可继续操作。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onOpenHome) { Text("回到首页") }
                }
            }
        }

        DebugSummaryCard(state = state)

        DebugPresetSection(
            title = "页面总览",
            presets = overviewPresets,
            onApplyPreset = onApplyPreset,
        )

        DebugPresetSection(
            title = "流程状态",
            presets = workflowPresets,
            onApplyPreset = onApplyPreset,
        )
    }
}

@Composable
private fun DebugSummaryCard(state: AppUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("当前状态摘要", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("当前页面：${state.currentScreen.title}")
            Text("当前视频：${state.currentVideo?.displayName ?: "未选择"}")
            Text("任务数量：${state.jobs.size}")
            Text("字幕条数：${state.currentTrack?.cues?.size ?: 0}")
            Text("字幕开关：${if (state.settings.subtitlesEnabled) "开启" else "关闭"}")
            Text("默认偏移：${state.settings.defaultOffsetMs.toInt()}ms")
        }
    }
}

@Composable
private fun DebugPresetSection(
    title: String,
    presets: List<DebugPreset>,
    onApplyPreset: (DebugPreset) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            presets.forEach { preset ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(preset.label, fontWeight = FontWeight.Medium)
                        Text(
                            preset.description,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        FilledTonalButton(
                            onClick = { onApplyPreset(preset) },
                        ) {
                            Text("切换到该场景")
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun DebugScreenPreview() {
    PreviewContainer {
        DebugScreen(
            state = PreviewData.importReadyState.copy(currentScreen = com.zhizpeng.mobileaudioassistant.ui.AppScreen.Debug),
            onApplyPreset = {},
            onOpenHome = {},
        )
    }
}
