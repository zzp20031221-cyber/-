from fastapi import APIRouter, Depends, File, Form, UploadFile

from app.api.deps import get_container
from app.container import ServiceContainer
from app.schemas.jobs import CreateJobResponse, JobStatusResponse

router = APIRouter(prefix="/v1/jobs", tags=["jobs"])


@router.post("", response_model=CreateJobResponse)
async def create_job(
    file: UploadFile = File(...),
    fingerprint: str = Form(...),
    filename: str = Form(...),
    sizeBytes: int = Form(...),
    durationMs: int = Form(...),
    sourceLang: str = Form("ja"),
    targetLang: str = Form("zh-Hans"),
    container: ServiceContainer = Depends(get_container),
) -> CreateJobResponse:
    job = await container.job_service.create_job(
        upload_file=file,
        fingerprint=fingerprint,
        filename=filename,
        size_bytes=sizeBytes,
        duration_ms=durationMs,
        source_lang=sourceLang,
        target_lang=targetLang,
    )
    return CreateJobResponse(
        jobId=job.job_id,
        status=job.status.value,
        step=job.step.value,
        progress=job.progress,
    )


@router.get("/{jobId}", response_model=JobStatusResponse)
def get_job(
    jobId: str,
    container: ServiceContainer = Depends(get_container),
) -> JobStatusResponse:
    job = container.job_service.get_job(jobId)
    return JobStatusResponse(
        jobId=job.job_id,
        status=job.status.value,
        step=job.step.value,
        progress=job.progress,
        message=job.message,
        errorCode=job.error_code,
        errorMessage=job.error_message,
    )


@router.get("/{jobId}/subtitle")
def get_job_subtitle(
    jobId: str,
    container: ServiceContainer = Depends(get_container),
) -> dict[str, object]:
    return container.job_service.get_subtitle_for_job(jobId)
