package com.steven.dynamicformdemo.presentation.pendingsync

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.data.PendingSubmissionListItem
import com.steven.dynamicformdemo.presentation.common.SigningCard
import com.steven.dynamicformdemo.presentation.common.SigningDivider
import com.steven.dynamicformdemo.presentation.common.SigningEmptyStateCard
import com.steven.dynamicformdemo.presentation.common.SigningHeaderCard
import com.steven.dynamicformdemo.presentation.common.SigningInfoRow
import com.steven.dynamicformdemo.presentation.common.SigningMetric
import com.steven.dynamicformdemo.presentation.common.SigningSectionHeader
import com.steven.dynamicformdemo.presentation.common.SigningSpacing
import com.steven.dynamicformdemo.presentation.common.SigningStatusPill
import com.steven.dynamicformdemo.presentation.common.SigningStatusTone

@Composable
fun PendingSyncScreen(
    submissions: List<PendingSubmissionListItem>,
    waitingCount: Int,
    failedCount: Int,
    syncedCount: Int,
    searchQuery: String,
    showWaitingOnly: Boolean,
    isSyncing: Boolean,
    syncMessage: String?,
    onSearchQueryChange: (String) -> Unit,
    onShowWaitingOnlyChange: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onSyncNow: () -> Unit,
    onClearSyncedItems: () -> Unit
) {
    val syncableCount = waitingCount + failedCount

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(SigningSpacing.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(SigningSpacing.SectionGap)
    ) {
        item {
            SigningHeaderCard(
                label = "Offline Work",
                title = "Pending Sync",
                subtitle = "Offline form submissions and offline completed signing jobs waiting to upload.",
                metrics = listOf(
                    SigningMetric(
                        label = "Waiting",
                        value = waitingCount.toString()
                    ),
                    SigningMetric(
                        label = "Failed",
                        value = failedCount.toString()
                    ),
                    SigningMetric(
                        label = "Synced",
                        value = syncedCount.toString()
                    )
                )
            )
        }

        item {
            PendingSyncActionCard(
                waitingCount = waitingCount,
                failedCount = failedCount,
                syncedCount = syncedCount,
                isSyncing = isSyncing,
                syncMessage = syncMessage,
                onSyncNow = onSyncNow,
                onClearSyncedItems = onClearSyncedItems
            )
        }

        item {
            PendingSyncSearchCard(
                resultCount = submissions.size,
                searchQuery = searchQuery,
                showWaitingOnly = showWaitingOnly,
                onSearchQueryChange = onSearchQueryChange,
                onShowWaitingOnlyChange = onShowWaitingOnlyChange,
                onRefresh = onRefresh
            )
        }

        if (submissions.isEmpty()) {
            item {
                EmptyPendingSyncCard(
                    searchQuery = searchQuery,
                    showWaitingOnly = showWaitingOnly
                )
            }
        }

        if (syncableCount > 0) {
            item {
                SigningCard {
                    SigningSectionHeader(
                        title = "Local work waiting",
                        subtitle = "$syncableCount item(s) still need to reach the backend. This can include normal forms and signing jobs completed offline."
                    )
                }
            }
        }

        items(
            items = submissions,
            key = { submission ->
                submission.localSubmissionId
            }
        ) { submission ->
            PendingSubmissionCard(
                submission = submission
            )
        }
    }
}

@Composable
private fun PendingSyncActionCard(
    waitingCount: Int,
    failedCount: Int,
    syncedCount: Int,
    isSyncing: Boolean,
    syncMessage: String?,
    onSyncNow: () -> Unit,
    onClearSyncedItems: () -> Unit
) {
    val syncableCount = waitingCount + failedCount

    SigningCard {
        SigningSectionHeader(
            title = "Sync Control",
            subtitle = "Send offline forms and completed signing jobs to the backend."
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onSyncNow,
                enabled = !isSyncing && syncableCount > 0,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = when {
                        isSyncing -> "Syncing..."
                        syncableCount > 0 -> "Sync Now"
                        else -> "Nothing to Sync"
                    },
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onClearSyncedItems,
                enabled = !isSyncing && syncedCount > 0,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Clear Synced",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (failedCount > 0) {
            SigningStatusPill(
                text = "$failedCount failed item(s) can be retried with Sync Now.",
                tone = SigningStatusTone.Error
            )
        }

        if (!syncMessage.isNullOrBlank()) {
            SigningStatusPill(
                text = syncMessage,
                tone = SigningStatusTone.Info
            )
        }
    }
}

@Composable
private fun PendingSyncSearchCard(
    resultCount: Int,
    searchQuery: String,
    showWaitingOnly: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onShowWaitingOnlyChange: (Boolean) -> Unit,
    onRefresh: () -> Unit
) {
    SigningCard {
        SigningSectionHeader(
            title = "Find Offline Work",
            subtitle = "$resultCount item(s) match your search and filter."
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = {
                Text("Search pending sync")
            },
            placeholder = {
                Text("Example: form ID, signing job ID, local ID, status")
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = showWaitingOnly,
                onClick = {
                    onShowWaitingOnlyChange(!showWaitingOnly)
                },
                label = {
                    Text("Waiting / Failed only")
                }
            )

            TextButton(
                onClick = {
                    onSearchQueryChange("")
                },
                enabled = searchQuery.isNotBlank()
            ) {
                Text("Clear Search")
            }

            TextButton(
                onClick = onRefresh
            ) {
                Text("Refresh")
            }
        }
    }
}

@Composable
private fun EmptyPendingSyncCard(
    searchQuery: String,
    showWaitingOnly: Boolean
) {
    val searchText = if (searchQuery.isBlank()) {
        "No search text was entered."
    } else {
        "Search text: $searchQuery."
    }

    val filterText = if (showWaitingOnly) {
        "You are showing only offline work that still needs attention."
    } else {
        "You are showing all offline submission records, including synced ones."
    }

    SigningEmptyStateCard(
        title = "No pending sync items found",
        message = "$searchText $filterText"
    )
}

@Composable
private fun PendingSubmissionCard(
    submission: PendingSubmissionListItem
) {
    val isSigningJobSubmission = !submission.jobId.isNullOrBlank()

    SigningCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = if (isSigningJobSubmission) {
                        "Signing Job Submission"
                    } else {
                        "Form Submission"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF202124), // SigningCard is always white; don't use theme colors that flip in dark mode
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Form ID: ${submission.formId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF5B6472)
                )

                Text(
                    text = "Local ID: ${shortId(submission.localSubmissionId)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF5B6472)
                )
            }

            SigningStatusPill(
                text = normalizeSyncStatus(submission.syncStatus),
                tone = syncStatusTone(submission.syncStatus)
            )
        }

        SigningDivider()

        if (isSigningJobSubmission) {
            SigningInfoRow(
                label = "Signing Job",
                value = shortId(submission.jobId.orEmpty())
            )
        }

        SigningInfoRow(
            label = "Form Version",
            value = submission.formVersion.toString()
        )

        SigningInfoRow(
            label = "Answers",
            value = submission.answerCount.toString()
        )

        if (!submission.serverSubmissionId.isNullOrBlank()) {
            SigningInfoRow(
                label = "Server ID",
                value = shortId(submission.serverSubmissionId)
            )
        }

        SigningInfoRow(
            label = "Created",
            value = formatDateForCard(submission.createdAtUtc)
        )

        SigningInfoRow(
            label = "Last Attempt",
            value = formatDateForCard(submission.lastSyncAttemptUtc.orEmpty())
        )

        if (!submission.failureReason.isNullOrBlank()) {
            SigningInfoRow(
                label = "Reason",
                value = submission.failureReason
            )
        }
    }
}

private fun syncStatusTone(status: String): SigningStatusTone {
    return when {
        status.equals("Synced", ignoreCase = true) -> SigningStatusTone.Success
        status.equals("Failed", ignoreCase = true) -> SigningStatusTone.Error
        status.equals("Syncing", ignoreCase = true) -> SigningStatusTone.Info
        status.equals("Pending", ignoreCase = true) -> SigningStatusTone.Warning
        else -> SigningStatusTone.Neutral
    }
}

private fun normalizeSyncStatus(status: String): String {
    return when {
        status.equals("Pending", ignoreCase = true) -> "Waiting"
        status.equals("Syncing", ignoreCase = true) -> "Syncing"
        status.equals("Synced", ignoreCase = true) -> "Synced"
        status.equals("Failed", ignoreCase = true) -> "Failed"
        status.isBlank() -> "Unknown"
        else -> status
    }
}

private fun shortId(value: String): String {
    if (value.length <= 12) {
        return value
    }

    return value.take(8) + "..."
}

private fun formatDateForCard(value: String): String {
    if (value.isBlank()) {
        return "Not yet"
    }

    return value.take(19).replace("T", " ")
}