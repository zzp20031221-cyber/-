from pydantic import BaseModel, ConfigDict


class CreateJobResponse(BaseModel):
    model_config = ConfigDict(use_enum_values=True)

    jobId: str
    status: str
    step: str
    progress: int


class JobStatusResponse(BaseModel):
    model_config = ConfigDict(use_enum_values=True)

    jobId: str
    status: str
    step: str
    progress: int
    message: str
    errorCode: str | None = None
    errorMessage: str | None = None


class ApiErrorResponse(BaseModel):
    code: str
    message: str
    details: dict[str, object] = {}
