from pydantic import BaseModel


class FingerprintLookupResponse(BaseModel):
    exists: bool
    trackId: str | None = None
    status: str | None = None
    downloadUrl: str | None = None


class SubtitleCueResponse(BaseModel):
    index: int
    startMs: int
    endMs: int
    textZh: str
    textJa: str | None = None


class SubtitleDocumentResponse(BaseModel):
    trackId: str
    videoFingerprint: str
    sourceLang: str
    targetLang: str
    offsetMs: int
    generatedAt: str
    cues: list[SubtitleCueResponse]
