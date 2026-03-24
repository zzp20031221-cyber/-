from app.workers.celery_app import celery_app


@celery_app.task(name="subtitle.process")
def process_subtitle_job(job_id: str) -> str:
    """Celery hook placeholder for the production pipeline.

    The initial scaffold uses the in-process runner for easier local setup.
    Replace this task body with a call into the real pipeline service when
    Redis, PostgreSQL, FFmpeg, and model runtimes are ready.
    """

    return job_id
