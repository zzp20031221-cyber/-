from pathlib import Path

from app.models.pipeline import TranscriptSegment, TranslationSegment
from app.models.subtitle import SubtitleDocument
from app.services.audio_extractor import AudioExtractor
from app.services.storage import FileStorage
from app.services.subtitle_composer import SubtitleComposer
from app.services.transcriber import MockJapaneseTranscriber
from app.services.translator import MockJaZhTranslator


class SubtitlePipeline:
    def __init__(
        self,
        *,
        storage: FileStorage,
        audio_extractor: AudioExtractor,
        transcriber: MockJapaneseTranscriber,
        translator: MockJaZhTranslator,
        composer: SubtitleComposer,
    ) -> None:
        self.storage = storage
        self.audio_extractor = audio_extractor
        self.transcriber = transcriber
        self.translator = translator
        self.composer = composer

    async def extract_audio(self, *, job_id: str, video_path: Path) -> Path:
        audio_path = await self.audio_extractor.extract(job_id=job_id, video_path=video_path)
        self.storage.write_artifact(
            job_id,
            "audio.json",
            {
                "videoPath": str(video_path),
                "audioPath": str(audio_path),
            },
        )
        return audio_path

    async def transcribe(self, *, job_id: str, audio_path: Path, duration_ms: int) -> list[TranscriptSegment]:
        segments = await self.transcriber.transcribe(audio_path=audio_path, duration_ms=duration_ms)
        self.storage.write_artifact(
            job_id,
            "transcript.json",
            [segment.to_dict() for segment in segments],
        )
        return segments

    async def translate(
        self,
        *,
        job_id: str,
        transcript_segments: list[TranscriptSegment],
    ) -> list[TranslationSegment]:
        translated = await self.translator.translate(segments=transcript_segments)
        self.storage.write_artifact(
            job_id,
            "translation.json",
            [segment.to_dict() for segment in translated],
        )
        return translated

    async def compose(
        self,
        *,
        job_id: str,
        track_id: str,
        video_fingerprint: str,
        source_lang: str,
        target_lang: str,
        transcript_segments: list[TranscriptSegment],
        translation_segments: list[TranslationSegment],
    ) -> SubtitleDocument:
        subtitle = self.composer.compose(
            track_id=track_id,
            video_fingerprint=video_fingerprint,
            source_lang=source_lang,
            target_lang=target_lang,
            transcript_segments=transcript_segments,
            translation_segments=translation_segments,
        )
        self.storage.write_artifact(job_id, "subtitle-preview.json", subtitle.to_api_dict())
        return subtitle
