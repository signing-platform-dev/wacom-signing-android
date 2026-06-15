package com.steven.dynamicformdemo.data

data class OfflineSyncSummary(
    val totalAttempted: Int,
    val syncedCount: Int,
    val failedCount: Int,
    val remainingWaitingCount: Int
)