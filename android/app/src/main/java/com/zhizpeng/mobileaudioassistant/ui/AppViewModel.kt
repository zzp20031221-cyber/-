package com.zhizpeng.mobileaudioassistant.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zhizpeng.mobileaudioassistant.core.files.VideoFingerprintCalculator
import com.zhizpeng.mobileaudioassistant.core.files.VideoMetadataReader
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleDocument
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleJob
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleUiStatus
import com.zhizpeng.mobileaudioassistant.core.model.VideoAsset
import com.zhizpeng.mobileaudioassistant.data.SubtitleCache
import com.zhizpeng.mobileaudioassistant.data.SubtitleGenerationRepository
import com.zhizpeng.mobileaudioassistant.ui.debug.DebugPreset
import com.zhizpeng.mobileaudioassistant.ui.preview.PreviewData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val metadataReader = VideoMetadataReader(appContext)
    private val fingerprintCalculator = VideoFingerprintCalculator(appContext)
    private val subtitleCache = SubtitleCache(appContext)
    private val generationRepository = SubtitleGenerationRepository(
        contentResolver = appContext.contentResolver,
        subtitleCache = subtitleCache,
    )

    private var currentUri: Uri? = null

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    fun onVideoPicked(uri: Uri) {
        persistReadPermission(uri)
        currentUri = uri
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    currentScreen = AppScreen.Import,
                    currentTrack = null,
                    importProgress = ImportProgress(
                        status = SubtitleUiStatus.CheckingCache,
                        message = "正在读取视频元数据与计算指纹…",
                        isBusy = true,
                    ),
                )
            }

            runCatching {
                withContext(Dispatchers.IO) {
                    val metadata = metadataReader.read(uri)
                    val fingerprint = fingerprintCalculator.calculate(
                        uri = uri,
                        sizeBytes = metadata.sizeBytes,
                        durationMs = metadata.durationMs,
                    )
                    val asset = VideoAsset(
                        id = UUID.randomUUID().toString(),
                        uri = uri.toString(),
                        displayName = metadata.displayName,
                        mimeType = metadata.mimeType,
                        sizeBytes = metadata.sizeBytes,
                        durationMs = metadata.durationMs,
                        fingerprint = fingerprint,
                    )
                    val cachedTrack = subtitleCache.loadByFingerprint(fingerprint)
                    asset to cachedTrack
                }
            }.onSuccess { (asset, cachedTrack) ->
                _uiState.update { state ->
                    state.copy(
                        currentScreen = AppScreen.Import,
                        currentVideo = asset,
                        currentTrack = cachedTrack,
                        recentVideos = mergeRecentVideos(state.recentVideos, asset),
                        importProgress = if (cachedTrack != null) {
                            ImportProgress(
                                status = SubtitleUiStatus.Ready,
                                message = "已命中本地字幕缓存，可以直接播放。",
                                isBusy = false,
                            )
                        } else {
                            ImportProgress(
                                status = SubtitleUiStatus.NoSubtitle,
                                message = "尚未找到字幕，可直接发起生成任务。",
                                isBusy = false,
                            )
                        },
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        importProgress = ImportProgress(
                            status = SubtitleUiStatus.Failed,
                            message = "读取文件失败，请重新选择。",
                            isBusy = false,
                        ),
                        errorMessage = throwable.message ?: "读取视频失败",
                    )
                }
            }
        }
    }

    fun generateSubtitle() {
        val video = _uiState.value.currentVideo ?: return
        val uri = currentUri ?: Uri.parse(video.uri)

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    importProgress = ImportProgress(
                        status = SubtitleUiStatus.Uploading,
                        message = "正在检查服务端缓存并提交任务…",
                        isBusy = true,
                    ),
                )
            }

            runCatching {
                generationRepository.ensureSubtitle(
                    video = video,
                    uri = uri,
                    baseUrl = _uiState.value.settings.serverBaseUrl,
                    onJobChanged = ::onJobChanged,
                )
            }.onSuccess { subtitle ->
                onSubtitleReady(video = video, subtitle = subtitle)
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        importProgress = ImportProgress(
                            status = SubtitleUiStatus.Failed,
                            message = "字幕生成失败，可稍后重试。",
                            isBusy = false,
                        ),
                        errorMessage = throwable.message ?: "字幕任务失败",
                    )
                }
            }
        }
    }

    fun openHome() {
        _uiState.update { it.copy(currentScreen = AppScreen.Home) }
    }

    fun openImport() {
        _uiState.update { it.copy(currentScreen = AppScreen.Import) }
    }

    fun openJobs() {
        _uiState.update { it.copy(currentScreen = AppScreen.Jobs) }
    }

    fun openPlayer() {
        if (_uiState.value.currentVideo != null) {
            _uiState.update { it.copy(currentScreen = AppScreen.Player) }
        }
    }

    fun openSettings() {
        _uiState.update { it.copy(currentScreen = AppScreen.Settings) }
    }

    fun openDebug() {
        _uiState.update { it.copy(currentScreen = AppScreen.Debug) }
    }

    fun applyDebugPreset(preset: DebugPreset) {
        currentUri = null
        val currentSettings = _uiState.value.settings
        val presetState = PreviewData.stateForPreset(preset)
        _uiState.value = presetState.copy(
            settings = currentSettings,
            errorMessage = null,
        )
    }

    fun reopenRecentVideo(video: VideoAsset) {
        onVideoPicked(Uri.parse(video.uri))
    }

    fun updateServerBaseUrl(baseUrl: String) {
        _uiState.update { it.copy(settings = it.settings.copy(serverBaseUrl = baseUrl)) }
    }

    fun updateDefaultOffsetMs(offsetMs: Float) {
        _uiState.update { it.copy(settings = it.settings.copy(defaultOffsetMs = offsetMs)) }
    }

    fun setSubtitleEnabled(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(subtitlesEnabled = enabled)) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun onSubtitleReady(video: VideoAsset, subtitle: SubtitleDocument) {
        _uiState.update {
            it.copy(
                currentTrack = subtitle,
                currentScreen = AppScreen.Player,
                recentVideos = mergeRecentVideos(it.recentVideos, video),
                importProgress = ImportProgress(
                    status = SubtitleUiStatus.Ready,
                    message = "字幕已生成完成，正在进入播放器。",
                    isBusy = false,
                ),
            )
        }
    }

    private fun onJobChanged(job: SubtitleJob) {
        _uiState.update { state ->
            state.copy(
                jobs = upsertJob(state.jobs, job),
                importProgress = ImportProgress(
                    status = when (job.status) {
                        "READY" -> SubtitleUiStatus.Ready
                        "FAILED" -> SubtitleUiStatus.Failed
                        "QUEUED" -> SubtitleUiStatus.Uploading
                        else -> SubtitleUiStatus.Processing
                    },
                    message = job.message.ifBlank { "${job.step} ${job.progress}%" },
                    isBusy = job.status != "READY" && job.status != "FAILED",
                ),
            )
        }
    }

    private fun persistReadPermission(uri: Uri) {
        runCatching {
            appContext.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
    }

    private fun mergeRecentVideos(existing: List<VideoAsset>, incoming: VideoAsset): List<VideoAsset> {
        return buildList {
            add(incoming)
            addAll(existing.filterNot { it.fingerprint == incoming.fingerprint })
        }.take(10)
    }

    private fun upsertJob(existing: List<SubtitleJob>, job: SubtitleJob): List<SubtitleJob> {
        return buildList {
            add(job)
            addAll(existing.filterNot { it.jobId == job.jobId })
        }
    }
}
