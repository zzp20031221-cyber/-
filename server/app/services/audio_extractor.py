import asyncio
import subprocess
from pathlib import Path

from app.core.errors import ApiError
from app.services.storage import FileStorage


class AudioExtractor:
    def __init__(
        self,
        *,
        storage: FileStorage,
        mode: str = "mock",
        ffmpeg_binary: str = "ffmpeg",
    ) -> None:
        self.storage = storage
        self.mode = mode
        self.ffmpeg_binary = ffmpeg_binary

    async def extract(self, *, job_id: str, video_path: Path) -> Path:
        if self.mode == "mock":
            return await self._mock_extract(job_id=job_id, video_path=video_path)
        return await asyncio.to_thread(self._ffmpeg_extract, job_id, video_path)

    async def _mock_extract(self, *, job_id: str, video_path: Path) -> Path:
        destination = self.storage.audio_dir / f"{job_id}.wav"
        destination.write_text(
            f"mock wav extracted from {video_path.name}\n",
            encoding="utf-8",
        )
        return destination

    def _ffmpeg_extract(self, job_id: str, video_path: Path) -> Path:
        destination = self.storage.audio_dir / f"{job_id}.wav"
        result = subprocess.run(
            [
                self.ffmpeg_binary,
                "-y",
                "-i",
                str(video_path),
                "-vn",
                "-ac",
                "1",
                "-ar",
                "16000",
                "-c:a",
                "pcm_s16le",
                str(destination),
            ],
            capture_output=True,
            text=True,
            check=False,
        )
        if result.returncode != 0:
            raise ApiError(
                code="AUDIO_EXTRACT_FAILED",
                message="Failed to extract wav audio via FFmpeg",
                status_code=500,
                details={"stderr": result.stderr[-1000:]},
            )
        return destination
