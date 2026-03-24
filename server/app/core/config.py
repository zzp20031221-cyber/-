from functools import lru_cache
from pathlib import Path

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    app_name: str = "Mobile Audio Assistant Server"
    api_prefix: str = "/v1"
    storage_root: Path = Path("storage")
    max_upload_bytes: int = 2 * 1024 * 1024 * 1024
    default_source_lang: str = "ja"
    default_target_lang: str = "zh-Hans"
    job_runner_mode: str = "in_process"
    subtitle_pipeline_mode: str = "mock"
    ffmpeg_binary: str = "ffmpeg"
    pipeline_step_delay_ms: int = 200
    redis_url: str = "redis://localhost:6379/0"

    model_config = SettingsConfigDict(env_file=".env", env_file_encoding="utf-8")


@lru_cache(maxsize=1)
def get_settings() -> Settings:
    return Settings()
