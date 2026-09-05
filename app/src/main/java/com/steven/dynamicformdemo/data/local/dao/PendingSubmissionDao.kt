package com.steven.dynamicformdemo.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.steven.dynamicformdemo.data.local.entities.PendingSubmissionEntity
import com.steven.dynamicformdemo.data.local.entities.SyncStatus

@Dao
interface PendingSubmissionDao {

    @Query(
        """
        SELECT * FROM pending_submissions
        ORDER BY createdAtUtc DESC
        """
    )
    suspend fun getAllSubmissions(): List<PendingSubmissionEntity>

    @Query(
        """
        SELECT * FROM pending_submissions
        WHERE syncStatus = :pendingStatus
           OR syncStatus = :failedStatus
        ORDER BY createdAtUtc ASC
        """
    )
    suspend fun getSubmissionsWaitingForSync(
        pendingStatus: String = SyncStatus.PENDING,
        failedStatus: String = SyncStatus.FAILED
    ): List<PendingSubmissionEntity>

    @Query(
        """
        SELECT COUNT(*) FROM pending_submissions
        WHERE syncStatus = :pendingStatus
           OR syncStatus = :failedStatus
        """
    )
    suspend fun countSubmissionsWaitingForSync(
        pendingStatus: String = SyncStatus.PENDING,
        failedStatus: String = SyncStatus.FAILED
    ): Int

    /*
        A Syncing row means the previous process started an upload but never
        recorded the outcome. On the next worker run we move it back to Pending.
        The stable clientSubmissionId makes replay safe against a Cloud commit
        whose response was lost before the process stopped.
    */
    @Query(
        """
        UPDATE pending_submissions
        SET syncStatus = :pendingStatus,
            failureReason = :recoveryReason
        WHERE syncStatus = :syncingStatus
        """
    )
    suspend fun recoverInterruptedSyncs(
        syncingStatus: String = SyncStatus.SYNCING,
        pendingStatus: String = SyncStatus.PENDING,
        recoveryReason: String = "Previous sync was interrupted. Safe retry is pending."
    ): Int

    @Query(
        """
        SELECT * FROM pending_submissions
        WHERE localSubmissionId = :localSubmissionId
        LIMIT 1
        """
    )
    suspend fun getSubmissionByLocalId(
        localSubmissionId: String
    ): PendingSubmissionEntity?

    @Upsert
    suspend fun upsertSubmission(
        submission: PendingSubmissionEntity
    )

    @Query(
        """
        UPDATE pending_submissions
        SET syncStatus = :syncStatus,
            serverSubmissionId = :serverSubmissionId,
            lastSyncAttemptUtc = :lastSyncAttemptUtc,
            failureReason = :failureReason
        WHERE localSubmissionId = :localSubmissionId
        """
    )
    suspend fun updateSyncStatus(
        localSubmissionId: String,
        syncStatus: String,
        serverSubmissionId: String?,
        lastSyncAttemptUtc: String?,
        failureReason: String?
    )

    @Query(
        """
        DELETE FROM pending_submissions
        WHERE syncStatus = :syncedStatus
        """
    )
    suspend fun deleteSyncedSubmissions(
        syncedStatus: String = SyncStatus.SYNCED
    ): Int
}
