package com.zhizpeng.mobileaudioassistant.core.model

import kotlinx.serialization.Serializable

data class VideoAsset(
    val id: String,
    val uri: String,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val durationMs: Long,
    val fingerprint: String,
)

@Serializable
data class SubtitleCue(
    val index: Int,
    val startMs: Long,
    val endMs: Long,
    val textZh: String,
    val textJa: String? = null,
)

@Serializable
data class SubtitleDocument(
    val trackId: String,
    val videoFingerprint: String,
    val sourceLang: String,
    val targetLang: String,
    val offsetMs: Long,
    val generatedAt: String,
    val cues: List<SubtitleCue>,
)

@Serializable
data class FingerprintLookupResponse(
    val exists: Boolean,
    val trackId: String? = null,
    val status: String? = null,
    val downloadUrl: String? = null,
)

@Serializable
data class CreateJobResponse(
    val jobId: String,
    val status: String,
    val step: String,
    val progress: Int,
)

@Serializable
data class SubtitleJob(
    val jobId: String,
    val status: String,
    val step: String,
    val progress: Int,
    val message: String = "",
    val errorCode: String? = null,
    val errorMessage: String? = null,
)

data class VideoMetadata(
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val durationMs: Long,
)

enum class SubtitleUiStatus {
    NoSubtitle,
    CheckingCache,
    Uploading,
    Processing,
    Ready,
    Failed,
}
