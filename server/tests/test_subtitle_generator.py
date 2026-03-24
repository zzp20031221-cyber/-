import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from app.models.pipeline import TranscriptSegment, TranslationSegment
from app.services.subtitle_composer import SubtitleComposer


class SubtitleComposerTest(unittest.TestCase):
    def test_compose_returns_sorted_cues(self) -> None:
        composer = SubtitleComposer()

        document = composer.compose(
            track_id="sub_test",
            video_fingerprint="fp_test",
            source_lang="ja",
            target_lang="zh-Hans",
            transcript_segments=[
                TranscriptSegment(index=0, start_ms=0, end_ms=2_400, text_ja="今日も暑いな。"),
                TranscriptSegment(index=1, start_ms=2_900, end_ms=5_400, text_ja="少し休んでから始めよう。"),
            ],
            translation_segments=[
                TranslationSegment(index=0, text_zh="今天也很热啊。"),
                TranslationSegment(index=1, text_zh="先休息一下再开始吧。"),
            ],
        )

        self.assertEqual(document.track_id, "sub_test")
        self.assertEqual(len(document.cues), 2)
        self.assertEqual(document.cues[0].index, 0)
        self.assertLess(document.cues[0].start_ms, document.cues[0].end_ms)
        self.assertTrue(all(left.end_ms < right.start_ms for left, right in zip(document.cues, document.cues[1:])))
