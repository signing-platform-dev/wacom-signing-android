package com.steven.dynamicformdemo.presentation.formselection

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.auth.AuthSessionManager
import com.steven.dynamicformdemo.data.FormListItem
import com.steven.dynamicformdemo.presentation.common.SigningAdaptiveScrollableScreen
import com.steven.dynamicformdemo.presentation.common.SigningEmptyStateCard
import com.steven.dynamicformdemo.presentation.common.SigningHeaderCard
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
            label = "Field Workspace",
            title = "Forms",
            subtitle = "Choose a form, capture the required information and submit the record securely."
        )

        SummaryMetrics(
            loaded = allFormCount,
            active = activeFormCount,
            matching = forms.size,
            isExpanded = isExpanded
        )

        FormsFilterPanel(
            searchQuery = searchQuery,
            showOnlyActive = showOnlyActive,
            onSearchQueryChange = onSearchQueryChange,
            onShowOnlyActiveChange = onShowOnlyActiveChange,
            onRefresh = onRefresh
        )

        Text(
            text = "Available Forms",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Black
        )
        Text(
            text = "${forms.size} form(s) match your current search/filter.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (forms.isEmpty()) {
            SigningEmptyStateCard(
                title = "No forms found",
                message = if (searchQuery.isBlank()) {
                    "No forms match the current status filter."
                } else {
                    "No forms match '$searchQuery'. Clear the search or refresh the list."
                }
            )
        } else {
            FormsTable(
                forms = forms,
                onFormSelected = onFormSelected,
                isExpanded = isExpanded
            )
        }

        if (!isExpanded) {
            // Keep these routes reachable on unusually narrow layouts as a fallback;
            // the normal DTH-A116 path uses the hamburger drawer in the app bar.
            CompactWorkLinks(
                onOpenSigningJobs = onOpenSigningJobs,
                onOpenSubmissionHistory = onOpenSubmissionHistory,
                onOpenPendingSync = onOpenPendingSync
            )
        }
    }
}

@Composable
private fun SummaryMetrics(
    loaded: Int,
    active: Int,
    matching: Int,
    isExpanded: Boolean
) {
    if (isExpanded) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryMetricCard("Loaded Forms", loaded.toString(), Modifier.weight(1f))
            SummaryMetricCard("Active", active.toString(), Modifier.weight(1f))
            SummaryMetricCard("Matching", matching.toString(), Modifier.weight(1f))
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryMetricCard("Loaded Forms", loaded.toString())
            SummaryMetricCard("Active", active.toString())
            SummaryMetricCard("Matching", matching.toString())
        }
    }
}

@Composable
private fun SummaryMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun FormsFilterPanel(
    searchQuery: String,
    showOnlyActive: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onShowOnlyActiveChange: (Boolean) -> Unit,
    onRefresh: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Filter forms",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Black
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search Forms") },
                placeholder = { Text("Search by title, form ID, or version...") }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = showOnlyActive,
                    onClick = { onShowOnlyActiveChange(!showOnlyActive) },
                    label = { Text("Active only") }
                )

                TextButton(
                    onClick = { onSearchQueryChange("") },
                    enabled = searchQuery.isNotBlank()
                ) {
                    Text("Clear")
                }

                Button(onClick = onRefresh) {
                    Text("Refresh", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FormsTable(
    forms: List<FormListItem>,
    onFormSelected: (FormListItem) -> Unit,
    isExpanded: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        if (isExpanded) {
            FormsTableHeader()
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }

        forms.forEachIndexed { index, form ->
            if (isExpanded) {
                FormTableRow(form = form, onClick = { onFormSelected(form) })
            } else {
                CompactFormRow(form = form, onClick = { onFormSelected(form) })
            }

            if (index != forms.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun FormsTableHeader() {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TableHeaderText("FORM", Modifier.weight(0.48f))
            TableHeaderText("VERSION", Modifier.weight(0.14f))
            TableHeaderText("STATUS", Modifier.weight(0.18f))
            TableHeaderText("ACTION", Modifier.weight(0.20f))
        }
    }
}

@Composable
private fun TableHeaderText(text: String, modifier: Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Black
    )
}

@Composable
private fun FormTableRow(
    form: FormListItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(0.48f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = form.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = form.formId,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = "v${form.version}",
            modifier = Modifier.weight(0.14f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )

        Row(modifier = Modifier.weight(0.18f)) {
            SigningStatusPill(
                text = if (form.isActive) "Active" else "Inactive",
                tone = if (form.isActive) SigningStatusTone.Success else SigningStatusTone.Neutral,
                compact = true
            )
        }

        Row(modifier = Modifier.weight(0.20f)) {
            Button(onClick = onClick, enabled = form.isActive) {
                Text("Open", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CompactFormRow(
    form: FormListItem,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = form.title,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${form.formId} • v${form.version}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            SigningStatusPill(
                text = if (form.isActive) "Active" else "Inactive",
                tone = if (form.isActive) SigningStatusTone.Success else SigningStatusTone.Neutral,
                compact = true
            )
        }
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            enabled = form.isActive
        ) {
            Text("Open Form", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CompactWorkLinks(
    onOpenSigningJobs: () -> Unit,
    onOpenSubmissionHistory: () -> Unit,
    onOpenPendingSync: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(onClick = onOpenSigningJobs, modifier = Modifier.weight(1f)) {
            Text("Jobs")
        }
        OutlinedButton(onClick = onOpenSubmissionHistory, modifier = Modifier.weight(1f)) {
            Text("History")
        }
        OutlinedButton(onClick = onOpenPendingSync, modifier = Modifier.weight(1f)) {
            Text("Sync")
        }
    }
}
