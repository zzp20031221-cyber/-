package com.zhizpeng.mobileaudioassistant.core.files

import android.content.Context
import android.net.Uri
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.security.MessageDigest

class VideoFingerprintCalculator(
    private val context: Context,
) {
    fun calculate(uri: Uri, sizeBytes: Long, durationMs: Long): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(sizeBytes.toString().toByteArray())
        digest.update(":".toByteArray())
        digest.update(durationMs.toString().toByteArray())

        context.contentResolver.openFileDescriptor(uri, "r")?.use { descriptor ->
            FileInputStream(descriptor.fileDescriptor).use { input ->
                val channel = input.channel
                updateDigest(channel, digest, position = 0L, maxBytes = 4 * 1024 * 1024)

                val totalSize = descriptor.statSize.takeIf { it > 0 } ?: sizeBytes
                val tailStart = (totalSize - 4L * 1024 * 1024).coerceAtLeast(0L)
                updateDigest(channel, digest, position = tailStart, maxBytes = 4 * 1024 * 1024)
            }
        }

        return "fp_" + digest.digest().joinToString(separator = "") { each -> "%02x".format(each) }
    }

    private fun updateDigest(
        channel: FileChannel,
        digest: MessageDigest,
        position: Long,
        maxBytes: Int,
    ) {
        channel.position(position)
        val buffer = ByteBuffer.allocate(256 * 1024)
        var remaining = maxBytes
        while (remaining > 0) {
            buffer.clear()
            buffer.limit(minOf(buffer.capacity(), remaining))
            val read = channel.read(buffer)
            if (read <= 0) {
                return
            }
            buffer.flip()
            digest.update(buffer)
            remaining -= read
        }
    }
}
