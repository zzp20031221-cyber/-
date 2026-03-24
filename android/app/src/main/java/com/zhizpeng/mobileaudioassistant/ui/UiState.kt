package com.zhizpeng.mobileaudioassistant.ui

import com.zhizpeng.mobileaudioassistant.core.model.SubtitleDocument
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleJob
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleUiStatus
import com.zhizpeng.mobileaudioassistant.core.model.VideoAsset

enum class AppScreen(val title: String) {
    Home("首页"),
    Import("导入与生成"),
    Jobs("任务列表"),
    Player("播放器"),
    Settings("设置"),
    Debug("开发调试"),
}

data class AppSettings(
    val serverBaseUrl: String = "http://10.0.2.2:8000/",
    val defaultOffsetMs: Float = 0f,
    val subtitlesEnabled: Boolean = true,
)

data class ImportProgress(
    val status: SubtitleUiStatus = SubtitleUiStatus.NoSubtitle,
    val message: String = "请选择一个本地 mp4 文件开始。",
    val isBusy: Boolean = false,
)

data class AppUiState(
    val currentScreen: AppScreen = AppScreen.Home,
    val recentVideos: List<VideoAsset> = emptyList(),
    val jobs: List<SubtitleJob> = emptyList(),
    val currentVideo: VideoAsset? = null,
    val currentTrack: SubtitleDocument? = null,
    val settings: AppSettings = AppSettings(),
    val importProgress: ImportProgress = ImportProgress(),
    val errorMessage: String? = null,
)
