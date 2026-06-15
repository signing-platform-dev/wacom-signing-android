package com.steven.dynamicformdemo.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.steven.dynamicformdemo.data.local.entities.SigningJobEntity

@Dao
interface SigningJobDao {

    @Query(
        """
        SELECT * FROM signing_jobs
        ORDER BY createdAtUtc DESC
        """
    )
    suspend fun getAllJobs(): List<SigningJobEntity>

    @Query(
        """
        SELECT * FROM signing_jobs
        WHERE status = 'Pending'
           OR status = 'Assigned'
           OR status = 'InProgress'
           OR status = 'In Progress'
           OR status = 'Failed'
           OR status = 'PendingSync'
        ORDER BY createdAtUtc DESC
        """
    )
    suspend fun getActiveJobs(): List<SigningJobEntity>

    @Query(
        """
        SELECT * FROM signing_jobs
        WHERE jobId = :jobId
        LIMIT 1
        """
    )
    suspend fun getJobById(
        jobId: String
    ): SigningJobEntity?

    @Upsert
    suspend fun upsertJob(
        job: SigningJobEntity
    )

    @Query(
        """
        UPDATE signing_jobs
        SET status = :status,
            signedFileName = :signedFileName,
            failureReason = :failureReason,
            updatedAtUtc = :updatedAtUtc,
            lastUpdatedUtc = :lastUpdatedUtc
        WHERE jobId = :jobId
        """
    )
    suspend fun updateJobStatus(
        jobId: String,
        status: String,
        signedFileName: String?,
        failureReason: String?,
        updatedAtUtc: String,
        lastUpdatedUtc: String
    )

    @Query(
        """
        DELETE FROM signing_jobs
        WHERE (status = :completedStatus OR status = :doneStatus)
          AND jobId NOT IN (:serverJobIds)
        """
    )
    suspend fun deleteCompletedJobsMissingFromServer(
        serverJobIds: List<String>,
        completedStatus: String = "Completed",
        doneStatus: String = "Done"
    ): Int

    @Query(
        """
        DELETE FROM signing_jobs
        WHERE status = :completedStatus
           OR status = :doneStatus
        """
    )
    suspend fun deleteAllCompletedJobs(
        completedStatus: String = "Completed",
        doneStatus: String = "Done"
    ): Int
}