package com.steven.dynamicformdemo.data

data class PendingSubmissionListItem(
    val localSubmissionId: String,
    val serverSubmissionId: String?,
    val jobId: String?,
    val formId: String,
    val formVersion: Int,
    val answerCount: Int,
    val syncStatus: String,
    val createdAtUtc: String,
    val lastSyncAttemptUtc: String?,
    val failureReason: String?
)