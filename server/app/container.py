from dataclasses import dataclass

from app.core.config import Settings
from app.repositories.memory import InMemoryJobRepository, InMemoryTrackRepository
from app.services.audio_extractor import AudioExtractor
from app.services.job_runner import InProcessJobRunner
from app.services.job_service import JobService
from app.services.storage import FileStorage
from app.services.subtitle_composer import SubtitleComposer
from app.services.subtitle_pipeline import SubtitlePipeline
from app.services.transcriber import MockJapaneseTranscriber
from app.services.translator import MockJaZhTranslator


@dataclass(slots=True)
class ServiceContainer:
    settings: Settings
    storage: FileStorage
    job_repository: InMemoryJobRepository
    track_repository: InMemoryTrackRepository
    subtitle_pipeline: SubtitlePipeline
    job_service: JobService
    job_runner: InProcessJobRunner


def build_container(settings: Settings) -> ServiceContainer:
    storage = FileStorage(settings.storage_root)
    job_repository = InMemoryJobRepository()
    track_repository = InMemoryTrackRepository()
    subtitle_pipeline = SubtitlePipeline(
        storage=storage,
        audio_extractor=AudioExtractor(
            storage=storage,
            mode=settings.subtitle_pipeline_mode,
            ffmpeg_binary=settings.ffmpeg_binary,
        ),
        transcriber=MockJapaneseTranscriber(),
        translator=MockJaZhTranslator(),
        composer=SubtitleComposer(),
    )
    job_service = JobService(
        storage=storage,
        job_repository=job_repository,
        track_repository=track_repository,
        subtitle_pipeline=subtitle_pipeline,
        max_upload_bytes=settings.max_upload_bytes,
        step_delay_ms=settings.pipeline_step_delay_ms,
    )
    job_runner = InProcessJobRunner(job_service.process_job)
    job_service.attach_runner(job_runner)
    return ServiceContainer(
        settings=settings,
        storage=storage,
        job_repository=job_repository,
        track_repository=track_repository,
        subtitle_pipeline=subtitle_pipeline,
        job_service=job_service,
        job_runner=job_runner,
    )
