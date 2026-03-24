import asyncio
from pathlib import Path
from uuid import uuid4

from fastapi import UploadFile

from app.core.errors import ApiError
from app.core.time import utc_now_iso
from app.models.enums import JobStatus, JobStep
from app.models.job import SubtitleJob
from app.models.subtitle import SubtitleTrackRecord
from app.repositories.memory import InMemoryJobRepository, InMemoryTrackRepository
from app.services.storage import FileStorage
from app.services.subtitle_pipeline import SubtitlePipeline


class JobService:
    def __init__(
        self,
        *,
        storage: FileStorage,
        job_repository: InMemoryJobRepository,
        track_repository: InMemoryTrackRepository,
        subtitle_pipeline: SubtitlePipeline,
        max_upload_bytes: int,
        step_delay_ms: int,
    ) -> None:
        self.storage = storage
        self.job_repository = job_repository
        self.track_repository = track_repository
        self.subtitle_pipeline = subtitle_pipeline
        self.max_upload_bytes = max_upload_bytes
        self.step_delay_ms = step_delay_ms
        self._runner = None

    def attach_runner(self, runner: object) -> None:
        self._runner = runner

    async def create_job(
        self,
        *,
        upload_file: UploadFile,
        fingerprint: str,
        filename: str,
        size_bytes: int,
        duration_ms: int,
        source_lang: str,
        target_lang: str,
    ) -> SubtitleJob:
        self._validate_file(upload_file=upload_file, filename=filename, size_bytes=size_bytes)

        cached_track = self.track_repository.get_by_fingerprint(fingerprint)
        if cached_track:
            await upload_file.close()
            ready_job = SubtitleJob(
                job_id=self._job_id(),
                video_fingerprint=fingerprint,
                status=JobStatus.READY,
                step=JobStep.READY,
                progress=100,
                message="Subtitle cache hit",
                source_lang=source_lang,
                target_lang=target_lang,
                filename=filename,
                size_bytes=size_bytes,
                duration_ms=duration_ms,
                track_id=cached_track.track_id,
            )
            return self.job_repository.save(ready_job)

        job = SubtitleJob(
            job_id=self._job_id(),
            video_fingerprint=fingerprint,
            status=JobStatus.QUEUED,
            step=JobStep.QUEUED,
            progress=0,
            message="Job queued",
            source_lang=source_lang,
            target_lang=target_lang,
            filename=filename,
            size_bytes=size_bytes,
            duration_ms=duration_ms,
        )
        upload_path = await self.storage.save_upload(job.job_id, upload_file)
        job.storage_path = str(upload_path)
        job.updated_at = utc_now_iso()
        saved = self.job_repository.save(job)

        if self._runner is None:
            raise RuntimeError("Job runner has not been attached.")

        self._runner.enqueue(saved.job_id)
        return saved

    def get_job(self, job_id: str) -> SubtitleJob:
        job = self.job_repository.get(job_id)
        if not job:
            raise ApiError(code="JOB_NOT_FOUND", message="Job not found", status_code=404)
        return job

    def get_track_by_fingerprint(self, fingerprint: str) -> SubtitleTrackRecord | None:
        return self.track_repository.get_by_fingerprint(fingerprint)

    def get_subtitle_by_track_id(self, track_id: str) -> dict[str, object]:
        track = self.track_repository.get(track_id)
        if not track:
            raise ApiError(code="JOB_NOT_FOUND", message="Subtitle track not found", status_code=404)
        return self.storage.read_subtitle(track.track_id)

    def get_subtitle_for_job(self, job_id: str) -> dict[str, object]:
        job = self.get_job(job_id)
        if job.status != JobStatus.READY or not job.track_id:
            raise ApiError(
                code="SUBTITLE_NOT_READY",
                message="Subtitle is not ready yet",
                status_code=409,
                details={"jobId": job_id, "status": job.status.value},
            )
        return self.get_subtitle_by_track_id(job.track_id)

    async def process_job(self, job_id: str) -> None:
        job = self.get_job(job_id)
        audio_path: Path | None = None
        try:
            await self._advance(job, JobStep.EXTRACTING_AUDIO, 15, "Extracting audio")
            if not job.storage_path:
                raise ApiError(
                    code="JOB_NOT_FOUND",
                    message="Uploaded source video is missing",
                    status_code=500,
                )
            audio_path = await self.subtitle_pipeline.extract_audio(
                job_id=job.job_id,
                video_path=Path(job.storage_path),
            )

            await self._advance(job, JobStep.TRANSCRIBING, 46, "Japanese ASR in progress")
            transcript_segments = await self.subtitle_pipeline.transcribe(
                job_id=job.job_id,
                audio_path=audio_path,
                duration_ms=job.duration_ms,
            )

            await self._advance(job, JobStep.TRANSLATING, 78, "Translating into zh-Hans")
            translation_segments = await self.subtitle_pipeline.translate(
                job_id=job.job_id,
                transcript_segments=transcript_segments,
            )

            await self._advance(job, JobStep.COMPOSING_SUBTITLE, 92, "Composing subtitle cues")

            track_id = self._track_id()
            subtitle_document = await self.subtitle_pipeline.compose(
                job_id=job.job_id,
                track_id=track_id,
                video_fingerprint=job.video_fingerprint,
                source_lang=job.source_lang,
                target_lang=job.target_lang,
                transcript_segments=transcript_segments,
                translation_segments=translation_segments,
            )
            subtitle_path = self.storage.write_subtitle(subtitle_document)
            track = SubtitleTrackRecord(
                track_id=track_id,
                video_fingerprint=job.video_fingerprint,
                source_lang=job.source_lang,
                target_lang=job.target_lang,
                cue_count=len(subtitle_document.cues),
                storage_path=str(subtitle_path),
            )
            self.track_repository.save(track)

            job.status = JobStatus.READY
            job.step = JobStep.READY
            job.progress = 100
            job.message = "Subtitle is ready"
            job.track_id = track_id
            job.updated_at = utc_now_iso()
            self.job_repository.save(job)
        except ApiError as exc:
            job.status = JobStatus.FAILED
            job.step = JobStep.FAILED
            job.progress = 100
            job.message = "Job failed"
            job.error_code = exc.code
            job.error_message = exc.message
            job.updated_at = utc_now_iso()
            self.job_repository.save(job)
        except Exception as exc:  # pragma: no cover - defensive fallback
            job.status = JobStatus.FAILED
            job.step = JobStep.FAILED
            job.progress = 100
            job.message = "Job failed"
            job.error_code = "TRANSCRIBE_FAILED"
            job.error_message = str(exc)
            job.updated_at = utc_now_iso()
            self.job_repository.save(job)
        finally:
            self.storage.cleanup_path(job.storage_path)
            self.storage.cleanup_path(audio_path)

    async def _advance(self, job: SubtitleJob, step: JobStep, progress: int, message: str) -> None:
        job.status = JobStatus.PROCESSING
        job.step = step
        job.progress = progress
        job.message = message
        job.updated_at = utc_now_iso()
        self.job_repository.save(job)
        await asyncio.sleep(self.step_delay_ms / 1000)

    def _validate_file(self, *, upload_file: UploadFile, filename: str, size_bytes: int) -> None:
        extension = Path(filename).suffix.lower()
        if extension != ".mp4":
            raise ApiError(
                code="UNSUPPORTED_FILE_TYPE",
                message="Only local mp4 files are supported in V1",
                status_code=400,
            )

        content_type = (upload_file.content_type or "").lower()
        if content_type and "mp4" not in content_type:
            raise ApiError(
                code="UNSUPPORTED_FILE_TYPE",
                message="Uploaded content type is not mp4",
                status_code=400,
                details={"contentType": content_type},
            )

        if size_bytes > self.max_upload_bytes:
            raise ApiError(
                code="FILE_TOO_LARGE",
                message="Uploaded file exceeds the configured size limit",
                status_code=413,
                details={"maxUploadBytes": self.max_upload_bytes},
            )

    @staticmethod
    def _job_id() -> str:
        return f"job_{uuid4().hex[:12]}"

    @staticmethod
    def _track_id() -> str:
        return f"sub_{uuid4().hex[:12]}"
