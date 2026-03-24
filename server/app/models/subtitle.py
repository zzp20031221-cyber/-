from dataclasses import asdict, dataclass, field

from app.core.time import utc_now_iso


@dataclass(slots=True)
class SubtitleCue:
    index: int
    start_ms: int
    end_ms: int
    text_zh: str
    text_ja: str | None = None

    def to_api_dict(self) -> dict[str, object]:
        return {
            "index": self.index,
            "startMs": self.start_ms,
            "endMs": self.end_ms,
            "textZh": self.text_zh,
            "textJa": self.text_ja,
        }


@dataclass(slots=True)
class SubtitleDocument:
    track_id: str
    video_fingerprint: str
    source_lang: str
    target_lang: str
    offset_ms: int
    generated_at: str = field(default_factory=utc_now_iso)
    cues: list[SubtitleCue] = field(default_factory=list)

    def to_api_dict(self) -> dict[str, object]:
        return {
            "trackId": self.track_id,
            "videoFingerprint": self.video_fingerprint,
            "sourceLang": self.source_lang,
            "targetLang": self.target_lang,
            "offsetMs": self.offset_ms,
            "generatedAt": self.generated_at,
            "cues": [cue.to_api_dict() for cue in self.cues],
        }


@dataclass(slots=True)
class SubtitleTrackRecord:
    track_id: str
    video_fingerprint: str
    source_lang: str
    target_lang: str
    cue_count: int
    storage_path: str
    status: str = "READY"
    offset_ms: int = 0
    created_at: str = field(default_factory=utc_now_iso)
    updated_at: str = field(default_factory=utc_now_iso)

    def to_dict(self) -> dict[str, object]:
        return asdict(self)
