from copy import deepcopy
from threading import RLock

from app.models.job import SubtitleJob
from app.models.subtitle import SubtitleTrackRecord


class InMemoryJobRepository:
    def __init__(self) -> None:
        self._items: dict[str, SubtitleJob] = {}
        self._lock = RLock()

    def save(self, job: SubtitleJob) -> SubtitleJob:
        with self._lock:
            self._items[job.job_id] = deepcopy(job)
            return deepcopy(job)

    def get(self, job_id: str) -> SubtitleJob | None:
        with self._lock:
            job = self._items.get(job_id)
            return deepcopy(job) if job else None

    def list(self) -> list[SubtitleJob]:
        with self._lock:
            return [deepcopy(item) for item in self._items.values()]


class InMemoryTrackRepository:
    def __init__(self) -> None:
        self._items: dict[str, SubtitleTrackRecord] = {}
        self._fingerprint_index: dict[str, str] = {}
        self._lock = RLock()

    def save(self, track: SubtitleTrackRecord) -> SubtitleTrackRecord:
        with self._lock:
            self._items[track.track_id] = deepcopy(track)
            self._fingerprint_index[track.video_fingerprint] = track.track_id
            return deepcopy(track)

    def get(self, track_id: str) -> SubtitleTrackRecord | None:
        with self._lock:
            track = self._items.get(track_id)
            return deepcopy(track) if track else None

    def get_by_fingerprint(self, fingerprint: str) -> SubtitleTrackRecord | None:
        with self._lock:
            track_id = self._fingerprint_index.get(fingerprint)
            track = self._items.get(track_id) if track_id else None
            return deepcopy(track) if track else None
