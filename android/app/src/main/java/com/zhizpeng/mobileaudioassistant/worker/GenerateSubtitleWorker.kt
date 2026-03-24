package com.zhizpeng.mobileaudioassistant.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class GenerateSubtitleWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        // Reserved for migrating long-running uploads and polling into WorkManager.
        return Result.success()
    }
}
