package com.zhizpeng.mobileaudioassistant.ui.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleCue
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleDocument
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleJob
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleUiStatus
import com.zhizpeng.mobileaudioassistant.core.model.VideoAsset
import com.zhizpeng.mobileaudioassistant.ui.AppSettings
import com.zhizpeng.mobileaudioassistant.ui.AppUiState
import com.zhizpeng.mobileaudioassistant.ui.ImportProgress
import com.zhizpeng.mobileaudioassistant.ui.debug.DebugPreset
import com.zhizpeng.mobileaudioassistant.ui.theme.AudioAssistantTheme

object PreviewData {
    val sampleVideo = VideoAsset(
        id = "video_001",
        uri = "content://preview/video.mp4",
        displayName = "日语学习片段.mp4",
        mimeType = "video/mp4",
        sizeBytes = 256L * 1024L * 1024L,
        durationMs = 95_000L,
        fingerprint = "fp_preview_1234567890abcdef",
    )

    val sampleTrack = SubtitleDocument(
        trackId = "sub_preview_001",
        videoFingerprint = sampleVideo.fingerprint,
        sourceLang = "ja",
        targetLang = "zh-Hans",
        offsetMs = 0,
        generatedAt = "2026-03-23T10:00:00Z",
        cues = listOf(
            SubtitleCue(
                index = 0,
                startMs = 0,
                endMs = 2400,
                textZh = "今天也很热啊。",
                textJa = "今日も暑いな。",
            ),
            SubtitleCue(
                index = 1,
                startMs = 2800,
                endMs = 5200,
                textZh = "先休息一下再开始吧。",
                textJa = "少し休んでから始めよう。",
            ),
        ),
    )

    val sampleJobs = listOf(
        SubtitleJob(
            jobId = "job_001",
            status = "PROCESSING",
            step = "TRANSCRIBING",
            progress = 46,
            message = "Japanese ASR in progress",
        ),
        SubtitleJob(
            jobId = "job_002",
            status = "FAILED",
            step = "FAILED",
            progress = 100,
            message = "Job failed",
            errorCode = "TRANSCRIBE_FAILED",
            errorMessage = "mock pipeline error",
        ),
    )

    val settings = AppSettings(
        serverBaseUrl = "http://192.168.1.8:8000/",
        defaultOffsetMs = 180f,
        subtitlesEnabled = true,
    )

    val homeState = AppUiState(
        recentVideos = listOf(sampleVideo),
        currentVideo = sampleVideo,
        currentTrack = sampleTrack,
    )

    val emptyHomeState = AppUiState()

    val importIdleState = AppUiState(
        currentVideo = sampleVideo,
        importProgress = ImportProgress(
            status = SubtitleUiStatus.NoSubtitle,
            message = "尚未找到字幕，可直接发起生成任务。",
            isBusy = false,
        ),
    )

    val importProcessingState = AppUiState(
        currentVideo = sampleVideo,
        importProgress = ImportProgress(
            status = SubtitleUiStatus.Processing,
            message = "正在上传并生成字幕，请稍候…",
            isBusy = true,
        ),
        jobs = sampleJobs,
    )

    val importFailedState = AppUiState(
        currentVideo = sampleVideo,
        importProgress = ImportProgress(
            status = SubtitleUiStatus.Failed,
            message = "字幕生成失败，请检查网络或稍后重试。",
            isBusy = false,
        ),
        jobs = sampleJobs,
        errorMessage = "mock pipeline error",
    )

    val importReadyState = AppUiState(
        currentVideo = sampleVideo,
        currentTrack = sampleTrack,
        importProgress = ImportProgress(
            status = SubtitleUiStatus.Ready,
            message = "已命中字幕缓存，可以直接播放。",
            isBusy = false,
        ),
        jobs = sampleJobs,
    )

    val jobsState = AppUiState(
        currentVideo = sampleVideo,
        jobs = sampleJobs,
        importProgress = ImportProgress(
            status = SubtitleUiStatus.Processing,
            message = "当前有 2 个任务记录。",
            isBusy = false,
        ),
    )

    val playerState = AppUiState(
        currentVideo = sampleVideo,
        currentTrack = sampleTrack,
        settings = settings,
        importProgress = ImportProgress(
            status = SubtitleUiStatus.Ready,
            message = "字幕已就绪",
            isBusy = false,
        ),
    )

    val settingsState = AppUiState(
        settings = settings,
    )

    fun stateForPreset(preset: DebugPreset): AppUiState {
        val state = when (preset) {
            DebugPreset.HomeEmpty -> emptyHomeState
            DebugPreset.HomeRecent -> homeState
            DebugPreset.ImportIdle -> importIdleState
            DebugPreset.ImportProcessing -> importProcessingState
            DebugPreset.ImportFailed -> importFailedState
            DebugPreset.ImportReady -> importReadyState
            DebugPreset.JobsList -> jobsState
            DebugPreset.PlayerReady -> playerState
            DebugPreset.SettingsPage -> settingsState
        }
        return state.copy(currentScreen = preset.targetScreen)
    }
}

@Composable
fun PreviewContainer(content: @Composable () -> Unit) {
    AudioAssistantTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
                .padding(16.dp),
        ) {
            content()
        }
    }
}
