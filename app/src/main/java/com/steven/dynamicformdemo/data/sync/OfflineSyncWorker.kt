package com.steven.dynamicformdemo.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.steven.dynamicformdemo.auth.AuthSessionManager
import com.steven.dynamicformdemo.data.RealFormRepository

class OfflineSyncWorker(
    appContext: Context,
    workerParameters: WorkerParameters
) : CoroutineWorker(
    appContext,
    workerParameters
) {
    override suspend fun doWork(): Result {
        return try {
            AuthSessionManager.initialize(applicationContext)
            RealFormRepository.initialize(applicationContext)

            val token = AuthSessionManager.getToken()

            if (token.isNullOrBlank()) {
                return Result.retry()
            }

            val waitingCount = RealFormRepository.countSubmissionsWaitingForSync()

            if (waitingCount <= 0) {
                return Result.success()
            }

            val summary = RealFormRepository.syncPendingSubmissions()

            if (summary.failedCount > 0 && summary.syncedCount == 0) {
                Result.retry()
            } else {
                Result.success()
            }
        } catch (_: Exception) {
            Result.retry()
        }
    }
}