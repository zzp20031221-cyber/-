from dataclasses import asdict, dataclass


@dataclass(slots=True)
class TranscriptSegment:
    index: int
    start_ms: int
    end_ms: int
    text_ja: str

    def to_dict(self) -> dict[str, object]:
        return asdict(self)


@dataclass(slots=True)
class TranslationSegment:
    index: int
    text_zh: str

    def to_dict(self) -> dict[str, object]:
        return asdict(self)
