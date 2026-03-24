package com.zhizpeng.mobileaudioassistant.data

import android.content.ContentResolver
import android.net.Uri
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleDocument
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleJob
import com.zhizpeng.mobileaudioassistant.core.model.VideoAsset
import kotlinx.coroutines.delay
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okio.BufferedSink
import okio.source

class SubtitleGenerationRepository(
    private val contentResolver: ContentResolver,
    private val subtitleCache: SubtitleCache,
) {
    suspend fun ensureSubtitle(
        video: VideoAsset,
        uri: Uri,
        baseUrl: String,
        onJobChanged: (SubtitleJob) -> Unit,
    ): SubtitleDocument {
        subtitleCache.loadByFingerprint(video.fingerprint)?.let { return it }

        val api = SubtitleApiFactory.create(baseUrl)
        val cacheLookup = api.lookupByFingerprint(video.fingerprint)
        if (cacheLookup.exists && !cacheLookup.downloadUrl.isNullOrBlank()) {
            val cachedDocument = api.getSubtitleByUrl(cacheLookup.downloadUrl)
            subtitleCache.save(cachedDocument)
            onJobChanged(
                SubtitleJob(
                    jobId = "cache_${video.fingerprint.takeLast(6)}",
                    status = "READY",
                    step = "READY",
                    progress = 100,
                    message = "命中服务端字幕缓存",
                )
            )
            return cachedDocument
        }

        val filePart = MultipartBody.Part.createFormData(
            name = "file",
            filename = video.displayName,
            body = ContentUriRequestBody(
                contentResolver = contentResolver,
                uri = uri,
                mimeType = video.mimeType,
            ),
        )

        val createJobResponse = api.createJob(
            file = filePart,
            fingerprint = video.fingerprint,
            filename = video.displayName,
            sizeBytes = video.sizeBytes,
            durationMs = video.durationMs,
            sourceLang = "ja",
            targetLang = "zh-Hans",
        )

        var currentJob = SubtitleJob(
            jobId = createJobResponse.jobId,
            status = createJobResponse.status,
            step = createJobResponse.step,
            progress = createJobResponse.progress,
            message = "任务已创建",
        )
        onJobChanged(currentJob)

        while (currentJob.status != "READY") {
            if (currentJob.status == "FAILED") {
                throw IllegalStateException(currentJob.errorMessage ?: "字幕任务失败")
            }
            delay(1_500)
            currentJob = api.getJob(createJobResponse.jobId)
            onJobChanged(currentJob)
        }

        val subtitle = api.getJobSubtitle(createJobResponse.jobId)
        subtitleCache.save(subtitle)
        return subtitle
    }
}

private class ContentUriRequestBody(
    private val contentResolver: ContentResolver,
    private val uri: Uri,
    private val mimeType: String,
) : RequestBody() {
    override fun contentType() = mimeType.toMediaTypeOrNull()

    override fun contentLength(): Long {
        return contentResolver.openFileDescriptor(uri, "r")?.use { descriptor ->
            descriptor.statSize
        } ?: -1L
    }

    override fun writeTo(sink: BufferedSink) {
        contentResolver.openInputStream(uri)?.use { input ->
            sink.writeAll(input.source())
        } ?: error("Unable to open input stream for $uri")
    }
}
