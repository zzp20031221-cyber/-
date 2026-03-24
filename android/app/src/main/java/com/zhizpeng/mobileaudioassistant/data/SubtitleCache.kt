package com.zhizpeng.mobileaudioassistant.data

import android.content.Context
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleDocument
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class SubtitleCache(
    context: Context,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        prettyPrint = true
    }
    private val subtitleDir = File(context.filesDir, "subtitles").apply { mkdirs() }
    private val indexFile = File(subtitleDir, "index.json")

    fun loadByFingerprint(fingerprint: String): SubtitleDocument? {
        val index = readIndex()
        val trackId = index[fingerprint] ?: return null
        val trackFile = File(subtitleDir, "$trackId.json")
        if (!trackFile.exists()) {
            return null
        }
        return json.decodeFromString(trackFile.readText(Charsets.UTF_8))
    }

    fun save(document: SubtitleDocument) {
        val trackFile = File(subtitleDir, "${document.trackId}.json")
        trackFile.writeText(json.encodeToString(document), Charsets.UTF_8)
        val index = readIndex().toMutableMap()
        index[document.videoFingerprint] = document.trackId
        indexFile.writeText(json.encodeToString(index), Charsets.UTF_8)
    }

    private fun readIndex(): Map<String, String> {
        if (!indexFile.exists()) {
            return emptyMap()
        }
        return runCatching {
            json.decodeFromString<Map<String, String>>(indexFile.readText(Charsets.UTF_8))
        }.getOrDefault(emptyMap())
    }
}
