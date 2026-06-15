package com.steven.dynamicformdemo.presentation.pendingsync

import com.steven.dynamicformdemo.data.PendingSubmissionListItem

data class PendingSyncUiState(
    val submissions: List<PendingSubmissionListItem> = emptyList(),
    val isLoading: Boolean = true,
    val isSyncing: Boolean = false,
    val errorMessage: String? = null,
    val syncMessage: String? = null,
    val searchQuery: String = "",
    val showWaitingOnly: Boolean = true
) {
    val filteredSubmissions: List<PendingSubmissionListItem>
        get() {
            val source = if (showWaitingOnly) {
                submissions.filter { submission ->
                    isWaitingForSync(submission.syncStatus)
                }
            } else {
                submissions
            }

            val query = searchQuery.trim()

            if (query.isBlank()) {
                return source
            }

            return source.filter { submission ->
                submission.localSubmissionId.contains(query, ignoreCase = true) ||
                        submission.serverSubmissionId.orEmpty().contains(query, ignoreCase = true) ||
                        submission.jobId.orEmpty().contains(query, ignoreCase = true) ||
                        submission.formId.contains(query, ignoreCase = true) ||
                        submission.syncStatus.contains(query, ignoreCase = true) ||
                        submission.failureReason.orEmpty().contains(query, ignoreCase = true)
            }
        }

    val waitingCount: Int
        get() = submissions.count { submission ->
            isWaitingForSync(submission.syncStatus)
        }

    val failedCount: Int
        get() = submissions.count { submission ->
            submission.syncStatus.equals("Failed", ignoreCase = true)
        }

    val syncedCount: Int
        get() = submissions.count { submission ->
            submission.syncStatus.equals("Synced", ignoreCase = true)
        }

    private fun isWaitingForSync(status: String): Boolean {
        return status.equals("Pending", ignoreCase = true) ||
                status.equals("Failed", ignoreCase = true) ||
                status.equals("Syncing", ignoreCase = true)
    }
}