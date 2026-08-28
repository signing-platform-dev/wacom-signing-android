package com.steven.dynamicformdemo.presentation.formselection

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.auth.AuthSessionManager
import com.steven.dynamicformdemo.data.FormListItem
import com.steven.dynamicformdemo.presentation.common.SigningAdaptivePair
import com.steven.dynamicformdemo.presentation.common.SigningAdaptiveScrollableScreen
import com.steven.dynamicformdemo.presentation.common.SigningCard
import com.steven.dynamicformdemo.presentation.common.SigningDivider
import com.steven.dynamicformdemo.presentation.common.SigningEmptyStateCard
import com.steven.dynamicformdemo.presentation.common.SigningHeaderCard
import com.steven.dynamicformdemo.presentation.common.SigningInfoPill
import com.steven.dynamicformdemo.presentation.common.SigningMetric
import com.steven.dynamicformdemo.presentation.common.SigningSectionHeader
import com.steven.dynamicformdemo.presentation.common.SigningStatusPill
import com.steven.dynamicformdemo.presentation.common.SigningStatusTone

@Composable
fun FormSelectionScreen(
    forms: List<FormListItem>,
    allFormCount: Int,
    activeFormCount: Int,
    searchQuery: String,
    showOnlyActive: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onShowOnlyActiveChange: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onFormSelected: (FormListItem) -> Unit,
    onOpenSigningJobs: () -> Unit,
    onOpenSubmissionHistory: () -> Unit,
    onOpenPendingSync: () -> Unit
) {
    val currentUser by AuthSessionManager::currentUser

    SigningAdaptiveScrollableScreen(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) { isExpanded ->
        SigningHeaderCard(
            label = currentUser?.role ?: "Mobile User",
            title = "Welcome, ${currentUser?.displayName ?: "Field Officer"}",
            subtitle = "Choose forms, open signing jobs, capture Wacom signatures, and submit records securely.",
            metrics = listOf(
                SigningMetric(
                    label = "Active Forms",
                    value = activeFormCount.toString()
                ),
                SigningMetric(
                    label = "All Forms",
                    value = allFormCount.toString()
                )
            )
        )

        SigningAdaptivePair(
            isExpanded = isExpanded,
            first = {
                WorkMenuCard(
                    onOpenSigningJobs = onOpenSigningJobs,
                    onOpenSubmissionHistory = onOpenSubmissionHistory,
                    onOpenPendingSync = onOpenPendingSync
                )
            },
            second = {
                FormSearchCard(
                    forms = forms,
                    searchQuery = searchQuery,
                    showOnlyActive = showOnlyActive,
                    onSearchQueryChange = onSearchQueryChange,
                    onShowOnlyActiveChange = onShowOnlyActiveChange,
                    onRefresh = onRefresh,
                    onFormSelected = onFormSelected
                )
            }
        )

        SigningSectionHeader(
            title = "Available Forms",
            subtitle = "${forms.size} form(s) match your current search/filter."
        )

        if (forms.isEmpty()) {
            EmptySearchResultsCard(
                searchQuery = searchQuery,
                showOnlyActive = showOnlyActive
            )
        } else {
            FormGrid(
                forms = forms,
                isExpanded = isExpanded,
                onFormSelected = onFormSelected
            )
        }
    }
}

@Composable
private fun FormGrid(
    forms: List<FormListItem>,
    isExpanded: Boolean,
    onFormSelected: (FormListItem) -> Unit
) {
    if (!isExpanded) {
        Column(
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            forms.forEach { form ->
                FormCard(
                    form = form,
                    onClick = {
                        onFormSelected(form)
                    }
                )
            }
        }
        return
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        forms.chunked(2).forEach { formRow ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.Top
            ) {
                formRow.forEach { form ->
                    FormCard(
                        form = form,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onFormSelected(form)
                        }
                    )
                }

                if (formRow.size == 1) {
                    Box(
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkMenuCard(
    onOpenSigningJobs: () -> Unit,
    onOpenSubmissionHistory: () -> Unit,
    onOpenPendingSync: () -> Unit
) {
    SigningCard {
        SigningSectionHeader(
            title = "Work Menu",
            subtitle = "Jump directly to the part of the app you need."
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {},
                modifier = Modifier.weight(1f),
                enabled = false
            ) {
                Text(
                    text = "Forms",
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onOpenSigningJobs,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Signing Jobs",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onOpenSubmissionHistory,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "History",
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onOpenPendingSync,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Pending Sync",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun FormSearchCard(
    forms: List<FormListItem>,
    searchQuery: String,
    showOnlyActive: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onShowOnlyActiveChange: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onFormSelected: (FormListItem) -> Unit
) {
    var chooserExpanded by rememberSaveable {
        mutableStateOf(false)
    }

    SigningCard {
        SigningSectionHeader(
            title = "Find a Form",
            subtitle = "Search by title, form ID, version, or status."
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = {
                Text("Search forms")
            },
            placeholder = {
                Text("Example: medical, customer-registration, v1")
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = showOnlyActive,
                onClick = {
                    onShowOnlyActiveChange(!showOnlyActive)
                },
                label = {
                    Text("Active only")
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

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = {
                    chooserExpanded = true
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = forms.isNotEmpty()
            ) {
                Text(
                    text = if (forms.isEmpty()) {
                        "No matching forms"
                    } else {
                        "Choose from matching forms"
                    },
                    fontWeight = FontWeight.Bold
                )
            }

            DropdownMenu(
                expanded = chooserExpanded,
                onDismissRequest = {
                    chooserExpanded = false
                }
            ) {
                forms.forEach { form ->
                    DropdownMenuItem(
                        text = {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = form.title,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "${form.formId} • Version ${form.version}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        onClick = {
                            chooserExpanded = false
                            onFormSelected(form)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptySearchResultsCard(
    searchQuery: String,
    showOnlyActive: Boolean
) {
    val activeText = if (showOnlyActive) {
        "You are currently showing active forms only."
    } else {
        "You are currently showing all forms."
    }

    val searchText = if (searchQuery.isBlank()) {
        "No search text was entered."
    } else {
        "Search text: $searchQuery."
    }

    SigningEmptyStateCard(
        title = "No forms found",
        message = "$searchText $activeText"
    )
}

@Composable
fun FormCard(
    form: FormListItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasCreatedDate = hasKnownDate(form.createdAtUtc)

    SigningCard(
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(50.dp),
                shape = RoundedCornerShape(17.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.11f)
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = form.title.trim().take(1).ifBlank { "?" }.uppercase(),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = form.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Form ID: ${form.formId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SigningStatusPill(
                text = if (form.isActive) "Active" else "Inactive",
                tone = if (form.isActive) {
                    SigningStatusTone.Success
                } else {
                    SigningStatusTone.Neutral
                }
            )
        }

        SigningDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SigningInfoPill(
                label = "Version",
                value = form.version.toString(),
                modifier = Modifier.weight(1f)
            )

            if (hasCreatedDate) {
                SigningInfoPill(
                    label = "Created",
                    value = formatDateForCard(form.createdAtUtc),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            enabled = form.isActive
        ) {
            Text(
                text = "Open Form",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun hasKnownDate(value: String): Boolean {
    return value.isNotBlank() &&
            !value.equals("Unknown", ignoreCase = true) &&
            !value.equals("null", ignoreCase = true)
}

private fun formatDateForCard(value: String): String {
    if (!hasKnownDate(value)) {
        return ""
    }

    return value.take(10)
}
