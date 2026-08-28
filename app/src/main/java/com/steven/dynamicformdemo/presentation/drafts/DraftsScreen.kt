package com.steven.dynamicformdemo.presentation.drafts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.steven.dynamicformdemo.data.FormDraftListItem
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
fun DraftsScreen(
    onOpenForms: () -> Unit,
    onOpenPendingSync: () -> Unit,
    onResumeDraft: (String) -> Unit,
    viewModel: DraftsViewModel = viewModel()
) {
    val uiState = viewModel.uiState

    SigningAdaptiveLazyScreen(
        modifier = Modifier.background(MaterialTheme.colorScheme.background)
    ) {
        item {
            SigningHeaderCard(
                label = "Offline Work",
                title = "Drafts",
                subtitle = "Resume partially completed forms saved on this tablet.",
                metrics = listOf(
                    SigningMetric("Saved", uiState.draftCount.toString()),
                    SigningMetric("Forms", uiState.formDraftCount.toString()),
                    SigningMetric("Jobs", uiState.jobDraftCount.toString())
                )
            )
        }

        item {
            SigningCard {
                SigningSectionHeader(
                    title = "Filter drafts",
                    subtitle = "${uiState.filteredDrafts.size} of ${uiState.drafts.size} draft(s) match."
                )
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Search drafts") },
                    placeholder = { Text("Form title, form ID, or draft ID...") }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = onOpenForms) { Text("Forms") }
                    OutlinedButton(onClick = viewModel::loadDrafts, enabled = !uiState.isLoading) {
                        Text(if (uiState.isLoading) "Loading..." else "Refresh")
                    }
                    OutlinedButton(onClick = onOpenPendingSync) { Text("Pending Sync") }
                    TextButton(
                        onClick = viewModel::clearActionMessage,
                        enabled = !uiState.actionMessage.isNullOrBlank()
                    ) { Text("Clear") }
                }
                uiState.actionMessage?.takeIf { it.isNotBlank() }?.let {
                    SigningStatusPill(it, SigningStatusTone.Info)
                }
            }
        }

        if (!uiState.errorMessage.isNullOrBlank()) {
            item {
                SigningCard {
                    SigningStatusPill("Error", SigningStatusTone.Error)
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        if (!uiState.isLoading && uiState.errorMessage.isNullOrBlank() && uiState.filteredDrafts.isEmpty()) {
            item {
                SigningEmptyStateCard(
                    title = "No drafts found",
                    message = if (uiState.searchQuery.isBlank()) {
                        "No drafts have been saved yet."
                    } else {
                        "No drafts match '${uiState.searchQuery}'."
                    }
                )
            }
        }

        items(uiState.filteredDrafts, key = { it.draftId }) { draft ->
            DraftRow(
                draft = draft,
                onResume = { onResumeDraft(draft.draftId) },
                onDelete = { viewModel.deleteDraft(draft.draftId) }
            )
        }
    }
}

@Composable
private fun DraftRow(
    draft: FormDraftListItem,
    onResume: () -> Unit,
    onDelete: () -> Unit
) {
    SigningCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = draft.formTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "${draft.formId} • ${shortId(draft.draftId)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            SigningStatusPill(
                text = draft.sourceType,
                tone = if (draft.sourceType.equals("SigningJob", true)) {
                    SigningStatusTone.Warning
                } else {
                    SigningStatusTone.Info
                },
                compact = true
            )
        }

        SigningDivider()
        SigningInfoRow("Version", draft.formVersion.toString())
        SigningInfoRow("Answers", draft.answerCount.toString())
        draft.jobId?.takeIf { it.isNotBlank() }?.let {
            SigningInfoRow("Signing Job", shortId(it))
        }
        SigningInfoRow("Updated", formatDateForCard(draft.updatedAtUtc))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(onClick = onResume, modifier = Modifier.weight(1f)) {
                Text("Resume", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f)) {
                Text("Delete")
            }
        }
    }
}

private fun shortId(value: String): String =
    if (value.length <= 12) value else value.take(8) + "..."

private fun formatDateForCard(value: String): String =
    if (value.isBlank()) "Not yet" else value.take(19).replace("T", " ")
