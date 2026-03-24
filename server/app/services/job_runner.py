import asyncio
from collections.abc import Awaitable, Callable


class InProcessJobRunner:
    def __init__(self, processor: Callable[[str], Awaitable[None]]) -> None:
        self._processor = processor
        self._tasks: dict[str, asyncio.Task[None]] = {}

    def enqueue(self, job_id: str) -> None:
        task = asyncio.create_task(self._processor(job_id))
        self._tasks[job_id] = task
        task.add_done_callback(lambda _: self._tasks.pop(job_id, None))
