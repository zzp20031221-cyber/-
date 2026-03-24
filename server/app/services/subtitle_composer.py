from app.models.pipeline import TranscriptSegment, TranslationSegment
from app.models.subtitle import SubtitleCue, SubtitleDocument


class SubtitleComposer:
    def compose(
        self,
        *,
        track_id: str,
        video_fingerprint: str,
        source_lang: str,
        target_lang: str,
        transcript_segments: list[TranscriptSegment],
        translation_segments: list[TranslationSegment],
    ) -> SubtitleDocument:
        translated_by_index = {segment.index: segment for segment in translation_segments}
        cues: list[SubtitleCue] = []
        previous_end = 0

        for transcript in transcript_segments:
            translation = translated_by_index.get(transcript.index)
            start_ms = max(transcript.start_ms, previous_end)
            end_ms = max(start_ms + 1_000, min(transcript.end_ms, start_ms + 5_500))
            cue = SubtitleCue(
                index=transcript.index,
                start_ms=start_ms,
                end_ms=end_ms,
                text_zh=self._normalize_zh(translation.text_zh if translation else transcript.text_ja),
                text_ja=transcript.text_ja,
            )
            cues.append(cue)
            previous_end = cue.end_ms

        return SubtitleDocument(
            track_id=track_id,
            video_fingerprint=video_fingerprint,
            source_lang=source_lang,
            target_lang=target_lang,
            offset_ms=0,
            cues=cues,
        )

    def _normalize_zh(self, text: str) -> str:
        trimmed = text.strip()
        if len(trimmed) <= 22:
            return trimmed
        split_at = min(len(trimmed), 22)
        return f"{trimmed[:split_at]}\n{trimmed[split_at:44]}".strip()
