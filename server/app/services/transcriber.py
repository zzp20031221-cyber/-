import math
from pathlib import Path

from app.models.pipeline import TranscriptSegment


class MockJapaneseTranscriber:
    SAMPLE_LINES: tuple[str, ...] = (
        "今日も暑いな。",
        "少し休んでから始めよう。",
        "準備ができたら声をかけて。",
        "この場面は後で見返したい。",
        "ゆっくり話してくれると助かる。",
    )

    async def transcribe(self, *, audio_path: Path, duration_ms: int) -> list[TranscriptSegment]:
        cue_count = max(3, min(len(self.SAMPLE_LINES), math.ceil(max(duration_ms, 1) / 30_000)))
        segment_ms = max(2_000, duration_ms // cue_count if duration_ms > 0 else 3_500)
        segments: list[TranscriptSegment] = []
        start_ms = 0

        for index in range(cue_count):
            end_ms = start_ms + min(5_500, max(1_800, segment_ms))
            segments.append(
                TranscriptSegment(
                    index=index,
                    start_ms=start_ms,
                    end_ms=end_ms,
                    text_ja=self.SAMPLE_LINES[index % len(self.SAMPLE_LINES)],
                )
            )
            start_ms = end_ms + 500

        return segments
