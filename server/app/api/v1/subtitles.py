from fastapi import APIRouter, Depends

from app.api.deps import get_container
from app.container import ServiceContainer
from app.schemas.subtitles import FingerprintLookupResponse

router = APIRouter(prefix="/v1/subtitles", tags=["subtitles"])


@router.get("/by-fingerprint/{fingerprint}", response_model=FingerprintLookupResponse)
def get_subtitle_by_fingerprint(
    fingerprint: str,
    container: ServiceContainer = Depends(get_container),
) -> FingerprintLookupResponse:
    track = container.job_service.get_track_by_fingerprint(fingerprint)
    if not track:
        return FingerprintLookupResponse(exists=False)

    return FingerprintLookupResponse(
        exists=True,
        trackId=track.track_id,
        status=track.status,
        downloadUrl=f"/v1/subtitles/{track.track_id}",
    )


@router.get("/{trackId}")
def get_subtitle(
    trackId: str,
    container: ServiceContainer = Depends(get_container),
) -> dict[str, object]:
    return container.job_service.get_subtitle_by_track_id(trackId)
