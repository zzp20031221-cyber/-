from fastapi import FastAPI, Request
from fastapi.responses import JSONResponse

from app.api.router import router
from app.container import build_container
from app.core.config import get_settings
from app.core.errors import ApiError

default_settings = get_settings()


def create_app(settings_override=None) -> FastAPI:
    settings = settings_override or default_settings
    app = FastAPI(title=settings.app_name, version="0.1.0")
    app.state.container = build_container(settings)

    @app.exception_handler(ApiError)
    async def api_error_handler(_: Request, exc: ApiError) -> JSONResponse:
        return JSONResponse(
            status_code=exc.status_code,
            content={
                "code": exc.code,
                "message": exc.message,
                "details": exc.details,
            },
        )

    @app.get("/health")
    async def health() -> dict[str, str]:
        return {"status": "ok"}

    app.include_router(router)
    return app


app = create_app()
