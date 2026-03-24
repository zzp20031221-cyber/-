from fastapi import APIRouter

from app.api.v1.jobs import router as jobs_router
from app.api.v1.subtitles import router as subtitles_router

router = APIRouter()
router.include_router(subtitles_router)
router.include_router(jobs_router)
