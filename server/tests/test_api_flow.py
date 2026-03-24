import importlib.util
import sys
import tempfile
import time
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

FASTAPI_AVAILABLE = importlib.util.find_spec("fastapi") is not None

if FASTAPI_AVAILABLE:
    from fastapi.testclient import TestClient

    from app.core.config import Settings
    from app.main import create_app


@unittest.skipUnless(FASTAPI_AVAILABLE, "fastapi is not installed in the current environment")
class ApiFlowTest(unittest.TestCase):
    def test_end_to_end_job_flow(self) -> None:
        with tempfile.TemporaryDirectory() as tmpdir:
            settings = Settings(
                storage_root=Path(tmpdir) / "storage",
                subtitle_pipeline_mode="mock",
                pipeline_step_delay_ms=1,
            )
            client = TestClient(create_app(settings))

            response = client.post(
                "/v1/jobs",
                files={"file": ("sample.mp4", b"fake mp4 bytes", "video/mp4")},
                data={
                    "fingerprint": "fp_test_flow",
                    "filename": "sample.mp4",
                    "sizeBytes": "14",
                    "durationMs": "65000",
                    "sourceLang": "ja",
                    "targetLang": "zh-Hans",
                },
            )
            self.assertEqual(response.status_code, 200)
            job_id = response.json()["jobId"]

            job_payload: dict[str, object] = {}
            for _ in range(50):
                job_response = client.get(f"/v1/jobs/{job_id}")
                self.assertEqual(job_response.status_code, 200)
                job_payload = job_response.json()
                if job_payload["status"] == "READY":
                    break
                if job_payload["status"] == "FAILED":
                    self.fail(f"job unexpectedly failed: {job_payload}")
                time.sleep(0.02)
            else:
                self.fail(f"job did not reach READY state: {job_payload}")

            subtitle_response = client.get(f"/v1/jobs/{job_id}/subtitle")
            self.assertEqual(subtitle_response.status_code, 200)
            subtitle_payload = subtitle_response.json()
            self.assertEqual(subtitle_payload["videoFingerprint"], "fp_test_flow")
            self.assertEqual(subtitle_payload["sourceLang"], "ja")
            self.assertGreaterEqual(len(subtitle_payload["cues"]), 3)

            lookup_response = client.get("/v1/subtitles/by-fingerprint/fp_test_flow")
            self.assertEqual(lookup_response.status_code, 200)
            lookup_payload = lookup_response.json()
            self.assertTrue(lookup_payload["exists"])
            self.assertEqual(lookup_payload["status"], "READY")
