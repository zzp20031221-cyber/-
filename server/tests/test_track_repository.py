import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from app.models.subtitle import SubtitleTrackRecord
from app.repositories.memory import InMemoryTrackRepository


class InMemoryTrackRepositoryTest(unittest.TestCase):
    def test_can_find_track_by_fingerprint(self) -> None:
        repository = InMemoryTrackRepository()
        track = SubtitleTrackRecord(
            track_id="sub_001",
            video_fingerprint="fp_001",
            source_lang="ja",
            target_lang="zh-Hans",
            cue_count=12,
            storage_path="storage/subtitles/sub_001.json",
        )

        repository.save(track)

        fetched = repository.get_by_fingerprint("fp_001")
        self.assertIsNotNone(fetched)
        assert fetched is not None
        self.assertEqual(fetched.track_id, "sub_001")


if __name__ == "__main__":
    unittest.main()
