import json
from pathlib import Path

from fastapi import UploadFile

from app.models.subtitle import SubtitleDocument


class FileStorage:
    def __init__(self, root: Path) -> None:
        self.root = root
        self.upload_dir = self.root / "uploads"
        self.audio_dir = self.root / "audio"
        self.subtitle_dir = self.root / "subtitles"
        self.meta_dir = self.root / "meta"
        for directory in (self.root, self.upload_dir, self.audio_dir, self.subtitle_dir, self.meta_dir):
            directory.mkdir(parents=True, exist_ok=True)

    async def save_upload(self, job_id: str, upload_file: UploadFile) -> Path:
        suffix = Path(upload_file.filename or "video.mp4").suffix or ".mp4"
        destination = self.upload_dir / f"{job_id}{suffix}"
        with destination.open("wb") as output:
            while chunk := await upload_file.read(1024 * 1024):
                output.write(chunk)
        await upload_file.close()
        return destination

    def write_subtitle(self, subtitle: SubtitleDocument) -> Path:
        destination = self.subtitle_dir / f"{subtitle.track_id}.json"
        destination.write_text(
            json.dumps(subtitle.to_api_dict(), ensure_ascii=False, indent=2),
            encoding="utf-8",
        )
        return destination

    def read_subtitle(self, track_id: str) -> dict[str, object]:
        destination = self.subtitle_dir / f"{track_id}.json"
        return json.loads(destination.read_text(encoding="utf-8"))

    def write_artifact(self, job_id: str, filename: str, payload: object) -> Path:
        destination_dir = self.meta_dir / job_id
        destination_dir.mkdir(parents=True, exist_ok=True)
        destination = destination_dir / filename
        destination.write_text(
            json.dumps(payload, ensure_ascii=False, indent=2),
            encoding="utf-8",
        )
        return destination

    def cleanup_path(self, path: str | Path | None) -> None:
        if not path:
            return
        candidate = Path(path)
        if candidate.exists():
            candidate.unlink(missing_ok=True)
