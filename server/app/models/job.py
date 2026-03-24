from dataclasses import asdict, dataclass, field

from app.core.time import utc_now_iso
from app.models.enums import JobStatus, JobStep


@dataclass(slots=True)
class SubtitleJob:
    job_id: str
    video_fingerprint: str
    status: JobStatus
    step: JobStep
    progress: int
    message: str
    source_lang: str
    target_lang: str
    filename: str
    size_bytes: int
    duration_ms: int
    track_id: str | None = None
    storage_path: str | None = None
    error_code: str | None = None
    error_message: str | None = None
    created_at: str = field(default_factory=utc_now_iso)
    updated_at: str = field(default_factory=utc_now_iso)

    def to_dict(self) -> dict[str, object]:
        return asdict(self)
