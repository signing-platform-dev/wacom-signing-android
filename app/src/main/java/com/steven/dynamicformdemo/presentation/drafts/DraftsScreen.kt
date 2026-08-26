package com.steven.dynamicformdemo.presentation.drafts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.Color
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
import com.steven.dynamicformdemo.presentation.common.SigningSpacing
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
    ) { isExpanded ->
        item {
            SigningHeaderCard(
                label = "Offline Work",
                title = "Drafts",
                subtitle = "Resume partially completed forms and continue them later.",
                metrics = listOf(
                    SigningMetric(
                        label = "Saved Drafts",
                        value = uiState.draftCount.toString()
                    ),
                    SigningMetric(
                        label = "Form Drafts",
                        value = uiState.formDraftCount.toString()
                    ),
                    SigningMetric(
                        label = "Job Drafts",
                        value = uiState.jobDraftCount.toString()
                    )
                )
            )
        }

        item {
            DraftsActionCard(
                isLoading = uiState.isLoading,
                searchQuery = uiState.searchQuery,
                resultCount = uiState.filteredDrafts.size,
                totalCount = uiState.drafts.size,
                actionMessage = uiState.actionMessage,
                onSearchQueryChange = viewModel::updateSearchQuery,
                onRefresh = viewModel::loadDrafts,
                onOpenForms = onOpenForms,
                onOpenPendingSync = onOpenPendingSync,
                onClearActionMessage = viewModel::clearActionMessage
            )
        }

        if (!uiState.errorMessage.isNullOrBlank()) {
            item {
                SigningCard {
                    SigningStatusPill(
                        text = "Error",
                        tone = SigningStatusTone.Error
                    )

                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (!uiState.isLoading && uiState.errorMessage.isNullOrBlank() && uiState.filteredDrafts.isEmpty()) {
            item {
                DraftsEmptyCard(
                    searchQuery = uiState.searchQuery
                )
            }
        }

        if (isExpanded) {
            items(
                items = uiState.filteredDrafts.chunked(2),
                key = { row -> row.first().draftId }
            ) { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SigningSpacing.SectionGap)
                ) {
                    row.forEach { draft ->
                        Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            DraftCard(
                                draft = draft,
                                onResumeDraft = {
                                    onResumeDraft(draft.draftId)
                                },
                                onDeleteDraft = {
                                    viewModel.deleteDraft(draft.draftId)
                                }
                            )
                        }
                    }

                    if (row.size == 1) {
                        Spacer(
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else {
            items(
                items = uiState.filteredDrafts,
                key = { draft ->
                    draft.draftId
                }
            ) { draft ->
                DraftCard(
                    draft = draft,
                    onResumeDraft = {
                        onResumeDraft(draft.draftId)
                    },
                    onDeleteDraft = {
                        viewModel.deleteDraft(draft.draftId)
                    }
                )
            }
        }
    }
}

@Composable
private fun DraftsActionCard(
    isLoading: Boolean,
    searchQuery: String,
    resultCount: Int,
    totalCount: Int,
    actionMessage: String?,
    onSearchQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onOpenForms: () -> Unit,
    onOpenPendingSync: () -> Unit,
    onClearActionMessage: () -> Unit
) {
    SigningCard {
        SigningSectionHeader(
            title = "Draft Controls",
            subtitle = "$resultCount of $totalCount draft(s) match your current search."
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = {
                Text("Search drafts")
            },
            placeholder = {
                Text("Example: form title, form ID, draft ID")
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onOpenForms,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Open Forms",
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onRefresh,
                modifier = Modifier.weight(1f),
                enabled = !isLoading
            ) {
                Text(
                    text = if (isLoading) {
                        "Loading..."
                    } else {
                        "Refresh Drafts"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onOpenPendingSync,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Pending Sync",
                    fontWeight = FontWeight.Bold
                )
            }

            TextButton(
                onClick = onClearActionMessage,
                modifier = Modifier.weight(1f),
                enabled = !actionMessage.isNullOrBlank()
            ) {
                Text("Clear Message")
            }
        }

        if (!actionMessage.isNullOrBlank()) {
            SigningStatusPill(
                text = actionMessage,
                tone = SigningStatusTone.Info
            )
        }
    }
}

@Composable
private fun DraftsEmptyCard(
    searchQuery: String
) {
    val message = if (searchQuery.isBlank()) {
        "No drafts have been saved yet. Open a form, fill some answers, then press Save Draft."
    } else {
        "No drafts match your search: $searchQuery"
    }

    SigningEmptyStateCard(
        title = "No drafts found",
        message = message
    )
}

@Composable
private fun DraftCard(
    draft: FormDraftListItem,
    onResumeDraft: () -> Unit,
    onDeleteDraft: () -> Unit
) {
    SigningCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = draft.formTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF202124),
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Draft ID: ${shortId(draft.draftId)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF5B6472)
                )
            }

            SigningStatusPill(
                text = draft.sourceType,
                tone = if (draft.sourceType.equals("SigningJob", ignoreCase = true)) {
                    SigningStatusTone.Warning
                } else {
                    SigningStatusTone.Info
                }
            )
        }

        SigningDivider()

        SigningInfoRow(
            label = "Form ID",
            value = draft.formId
        )

        SigningInfoRow(
            label = "Version",
            value = draft.formVersion.toString()
        )

        SigningInfoRow(
            label = "Answers",
            value = draft.answerCount.toString()
        )

        if (!draft.jobId.isNullOrBlank()) {
            SigningInfoRow(
                label = "Signing Job",
                value = shortId(draft.jobId)
            )
        }

        SigningInfoRow(
            label = "Created",
            value = formatDateForCard(draft.createdAtUtc)
        )

        SigningInfoRow(
            label = "Updated",
            value = formatDateForCard(draft.updatedAtUtc)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onResumeDraft,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Resume Draft",
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onDeleteDraft,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Delete Draft",
                    fontWeight = FontWeight.Bold
                )
            }
        }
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
