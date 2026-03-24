package com.zhizpeng.mobileaudioassistant.core.files

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.zhizpeng.mobileaudioassistant.core.model.VideoMetadata

class VideoMetadataReader(
    private val context: Context,
) {
    fun read(uri: Uri): VideoMetadata {
        val resolver = context.contentResolver
        var displayName = "unknown.mp4"
        var sizeBytes = 0L

        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
            ?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex >= 0) {
                        displayName = cursor.getString(nameIndex) ?: displayName
                    }
                    if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                        sizeBytes = cursor.getLong(sizeIndex)
                    }
                }
            }

        val retriever = MediaMetadataRetriever()
        val durationMs = try {
            retriever.setDataSource(context, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        } finally {
            retriever.release()
        }

        return VideoMetadata(
            displayName = displayName,
            mimeType = resolver.getType(uri) ?: "video/mp4",
            sizeBytes = sizeBytes,
            durationMs = durationMs,
        )
    }
}
