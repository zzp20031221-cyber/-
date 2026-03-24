# Server

FastAPI V1 服务端骨架，已经包含：

- `/v1/subtitles/by-fingerprint/{fingerprint}`
- `POST /v1/jobs`
- `GET /v1/jobs/{jobId}`
- `GET /v1/jobs/{jobId}/subtitle`
- `GET /v1/subtitles/{trackId}`
- 音频抽取 -> 日语转写 -> 中文翻译 -> 字幕合成 的可替换流水线

当前默认使用进程内任务执行器模拟完整链路，便于本地联调。
后续替换点已经预留在 `app/services/audio_extractor.py`、`app/services/transcriber.py`、`app/services/translator.py`、`app/services/subtitle_composer.py` 与 `app/workers/`。

## 启动

```bash
pip install -e .[dev]
uvicorn app.main:app --reload
```

## 目录

```text
server/
  app/
    api/
    core/
    models/
    repositories/
    schemas/
    services/
    workers/
  tests/
```
