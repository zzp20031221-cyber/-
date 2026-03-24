package com.zhizpeng.mobileaudioassistant.core.player

import com.zhizpeng.mobileaudioassistant.core.model.SubtitleCue

class SubtitleSyncEngine(
    private val cues: List<SubtitleCue>,
) {
    private var currentIndex: Int = -1

    fun findCue(positionMs: Long, offsetMs: Long): SubtitleCue? {
        if (cues.isEmpty()) {
            currentIndex = -1
            return null
        }

        val targetMs = positionMs + offsetMs
        currentCueOrNull(targetMs)?.let { return it }
        scanNearby(targetMs)?.let { return it }
        return binarySearch(targetMs)
    }

    private fun currentCueOrNull(targetMs: Long): SubtitleCue? {
        if (currentIndex !in cues.indices) {
            return null
        }
        val cue = cues[currentIndex]
        return if (targetMs in cue.startMs..cue.endMs) cue else null
    }

    private fun scanNearby(targetMs: Long): SubtitleCue? {
        if (currentIndex !in cues.indices) {
            return null
        }
        val candidateIndexes = listOf(currentIndex - 1, currentIndex + 1)
        for (index in candidateIndexes) {
            if (index !in cues.indices) {
                continue
            }
            val cue = cues[index]
            if (targetMs in cue.startMs..cue.endMs) {
                currentIndex = index
                return cue
            }
        }
        return null
    }

    private fun binarySearch(targetMs: Long): SubtitleCue? {
        var low = 0
        var high = cues.lastIndex
        while (low <= high) {
            val mid = (low + high) ushr 1
            val cue = cues[mid]
            when {
                targetMs < cue.startMs -> high = mid - 1
                targetMs > cue.endMs -> low = mid + 1
                else -> {
                    currentIndex = mid
                    return cue
                }
            }
        }
        currentIndex = high.coerceAtLeast(-1)
        return null
    }
}
