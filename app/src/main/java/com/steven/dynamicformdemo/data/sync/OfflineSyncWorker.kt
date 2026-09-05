package com.steven.dynamicformdemo.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.steven.dynamicformdemo.auth.AuthSessionManager
import com.steven.dynamicformdemo.data.RealFormRepository
import com.steven.dynamicformdemo.data.local.AppDatabase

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

            /*
                A process/power interruption can leave a row marked Syncing.
                Recover it before counting work. The same durable client UUID
                is replayed, so Cloud can return the original result if the
                earlier request actually committed.
            */
            AppDatabase
                .getInstance(applicationContext)
                .pendingSubmissionDao()
                .recoverInterruptedSyncs()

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
