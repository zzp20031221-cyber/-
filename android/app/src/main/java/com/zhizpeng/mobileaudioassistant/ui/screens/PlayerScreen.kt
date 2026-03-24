package com.zhizpeng.mobileaudioassistant.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleCue
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleDocument
import com.zhizpeng.mobileaudioassistant.core.model.VideoAsset
import com.zhizpeng.mobileaudioassistant.core.player.SubtitleSyncEngine
import com.zhizpeng.mobileaudioassistant.ui.preview.PreviewContainer
import com.zhizpeng.mobileaudioassistant.ui.preview.PreviewData
import kotlinx.coroutines.delay

@Composable
fun PlayerScreen(
    video: VideoAsset?,
    subtitleDocument: SubtitleDocument?,
    subtitleEnabled: Boolean,
    offsetMs: Long,
    statusMessage: String,
    onBack: () -> Unit,
    onOffsetChanged: (Float) -> Unit,
    onToggleSubtitle: (Boolean) -> Unit,
) {
    if (video == null) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("还没有可播放的视频。")
                OutlinedButton(onClick = onBack) { Text("返回导入页") }
            }
        }
        return
    }

    val inspectionMode = LocalInspectionMode.current
    val context = LocalContext.current
    val exoPlayer = if (inspectionMode) {
        null
    } else {
        remember(video.uri) {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(Uri.parse(video.uri)))
                prepare()
                playWhenReady = true
            }
        }
    }
    var currentCue by remember(subtitleDocument?.trackId, offsetMs, subtitleEnabled) {
        mutableStateOf<SubtitleCue?>(null)
    }
    val currentSubtitleDocument by rememberUpdatedState(subtitleDocument)

    DisposableEffect(exoPlayer?.hashCode()) {
        onDispose {
            exoPlayer?.release()
        }
    }

    LaunchedEffect(exoPlayer, currentSubtitleDocument?.trackId, offsetMs, subtitleEnabled) {
        val track = currentSubtitleDocument
        if (track == null || !subtitleEnabled) {
            currentCue = null
            return@LaunchedEffect
        }
        if (exoPlayer == null) {
            currentCue = track.cues.firstOrNull()
            return@LaunchedEffect
        }

        val engine = SubtitleSyncEngine(track.cues)
        while (true) {
            currentCue = engine.findCue(exoPlayer.currentPosition, offsetMs)
            delay(150)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.large),
        ) {
            if (exoPlayer == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            shape = MaterialTheme.shapes.large,
                        ),
                ) {
                    Text(
                        text = "播放器预览占位\n运行到模拟器或手机后会显示真实视频",
                        modifier = Modifier.align(Alignment.Center),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            } else {
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    factory = { viewContext ->
                        PlayerView(viewContext).apply {
                            player = exoPlayer
                            useController = true
                        }
                    }
                )
            }

            if (subtitleEnabled) {
                Text(
                    text = currentCue?.textZh ?: statusMessage,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 28.dp)
                        .background(
                            color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.5f),
                            shape = MaterialTheme.shapes.medium,
                        )
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(video.displayName, fontWeight = FontWeight.SemiBold)
                Text("字幕偏移 ${offsetMs}ms")
                Slider(
                    value = offsetMs.toFloat(),
                    valueRange = -2500f..2500f,
                    onValueChange = onOffsetChanged,
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    Switch(
                        checked = subtitleEnabled,
                        onCheckedChange = onToggleSubtitle,
                        modifier = Modifier.align(Alignment.CenterEnd),
                    )
                    Text("显示中文字幕", modifier = Modifier.align(Alignment.CenterStart))
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PlayerScreenPreview() {
    PreviewContainer {
        PlayerScreen(
            video = PreviewData.sampleVideo,
            subtitleDocument = PreviewData.sampleTrack,
            subtitleEnabled = true,
            offsetMs = 180,
            statusMessage = "字幕已就绪",
            onBack = {},
            onOffsetChanged = {},
            onToggleSubtitle = {},
        )
    }
}
