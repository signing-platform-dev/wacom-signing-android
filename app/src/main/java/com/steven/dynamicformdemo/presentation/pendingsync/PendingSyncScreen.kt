package com.steven.dynamicformdemo.presentation.pendingsync

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.data.PendingSubmissionListItem
import com.steven.dynamicformdemo.presentation.common.SigningAdaptiveLazyScreen
import com.steven.dynamicformdemo.presentation.common.SigningCard
import com.steven.dynamicformdemo.presentation.common.SigningDivider
import com.steven.dynamicformdemo.presentation.common.SigningEmptyStateCard
import com.steven.dynamicformdemo.presentation.common.SigningHeaderCard
import com.steven.dynamicformdemo.presentation.common.SigningInfoRow
import com.steven.dynamicformdemo.presentation.common.SigningMetric
import com.steven.dynamicformdemo.presentation.common.SigningSectionHeader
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

    SigningAdaptiveLazyScreen(
        modifier = Modifier.background(MaterialTheme.colorScheme.background)
    ) {
        item {
            SigningHeaderCard(
                label = "Offline Work",
                title = "Pending Sync",
                subtitle = "Review work saved on this tablet and upload it when the backend is reachable.",
                metrics = listOf(
                    SigningMetric("Waiting", waitingCount.toString()),
                    SigningMetric("Failed", failedCount.toString()),
                    SigningMetric("Synced", syncedCount.toString())
                )
            )
        }

        item {
            SigningCard {
                SigningSectionHeader(
                    title = "Filter offline work",
                    subtitle = "${submissions.size} item(s) match your current search and filter."
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Search pending sync") },
                    placeholder = { Text("Form ID, signing job ID, local ID, or status...") }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = showWaitingOnly,
                        onClick = { onShowWaitingOnlyChange(!showWaitingOnly) },
                        label = { Text("Waiting / Failed") }
                    )
                    TextButton(
                        onClick = { onSearchQueryChange("") },
                        enabled = searchQuery.isNotBlank()
                    ) { Text("Clear") }
                    OutlinedButton(onClick = onRefresh) { Text("Refresh") }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onSyncNow,
                        enabled = !isSyncing && syncableCount > 0,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            when {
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
                    ) { Text("Clear Synced") }
                }

                if (failedCount > 0) {
                    SigningStatusPill(
                        "$failedCount failed item(s) can be retried.",
                        SigningStatusTone.Error
                    )
                }
                syncMessage?.takeIf { it.isNotBlank() }?.let {
                    SigningStatusPill(it, SigningStatusTone.Info)
                }
            }
        }

        if (submissions.isEmpty()) {
            item {
                SigningEmptyStateCard(
                    title = "No pending sync items found",
                    message = if (searchQuery.isBlank()) {
                        if (showWaitingOnly) "No offline work currently needs attention." else "No offline submission records are stored on this tablet."
                    } else {
                        "No offline work matches '$searchQuery'."
                    }
                )
            }
        }

        items(submissions, key = { it.localSubmissionId }) { submission ->
            PendingSubmissionRow(submission)
        }
    }
}

@Composable
private fun PendingSubmissionRow(submission: PendingSubmissionListItem) {
    val isSigningJob = !submission.jobId.isNullOrBlank()

    SigningCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isSigningJob) "Signing Job Submission" else "Form Submission",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "${submission.formId} • ${shortId(submission.localSubmissionId)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            SigningStatusPill(
                text = normalizeSyncStatus(submission.syncStatus),
                tone = syncStatusTone(submission.syncStatus),
                compact = true
            )
        }

        SigningDivider()
        if (isSigningJob) {
            SigningInfoRow("Signing Job", shortId(submission.jobId.orEmpty()))
        }
        SigningInfoRow("Version", submission.formVersion.toString())
        SigningInfoRow("Answers", submission.answerCount.toString())
        submission.serverSubmissionId?.takeIf { it.isNotBlank() }?.let {
            SigningInfoRow("Server ID", shortId(it))
        }
        SigningInfoRow("Created", formatDateForCard(submission.createdAtUtc))
        submission.failureReason?.takeIf { it.isNotBlank() }?.let {
            SigningInfoRow("Reason", it)
        }
    }
}

private fun syncStatusTone(status: String): SigningStatusTone = when {
    status.equals("Synced", true) -> SigningStatusTone.Success
    status.equals("Failed", true) -> SigningStatusTone.Error
    status.equals("Syncing", true) -> SigningStatusTone.Info
    status.equals("Pending", true) -> SigningStatusTone.Warning
    else -> SigningStatusTone.Neutral
}

private fun normalizeSyncStatus(status: String): String = when {
    status.equals("Pending", true) -> "Waiting"
    status.equals("Syncing", true) -> "Syncing"
    status.equals("Synced", true) -> "Synced"
    status.equals("Failed", true) -> "Failed"
    status.isBlank() -> "Unknown"
    else -> status
}

private fun shortId(value: String): String =
    if (value.length <= 12) value else value.take(8) + "..."

private fun formatDateForCard(value: String): String =
    if (value.isBlank()) "Not yet" else value.take(19).replace("T", " ")
