package com.steven.dynamicformdemo.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_submissions")
data class PendingSubmissionEntity(
    @PrimaryKey
    val localSubmissionId: String,
    val serverSubmissionId: String?,
    val jobId: String?,
    val formId: String,
    val formVersion: Int,
    val answersJson: String,
    val evidenceJson: String?,
    val signaturePath: String?,
    val syncStatus: String,
    val createdAtUtc: String,
    val lastSyncAttemptUtc: String?,
    val failureReason: String?
)
