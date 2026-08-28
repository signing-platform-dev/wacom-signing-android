package com.steven.dynamicformdemo.presentation.signingjobs

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.auth.AuthSessionManager
import com.steven.dynamicformdemo.data.RealFormRepository
import com.steven.dynamicformdemo.data.SigningJobListItem
import com.steven.dynamicformdemo.presentation.common.SigningAdaptiveLazyScreen
import com.steven.dynamicformdemo.presentation.common.SigningCard
import com.steven.dynamicformdemo.presentation.common.SigningHeaderCard
import com.steven.dynamicformdemo.presentation.common.SigningMetric
import com.steven.dynamicformdemo.presentation.common.SigningSectionHeader
import com.steven.dynamicformdemo.presentation.common.SigningStatusPill
import com.steven.dynamicformdemo.presentation.common.SigningStatusTone
import com.steven.dynamicformdemo.ui.theme.DynamicFormDemoTheme
import kotlinx.coroutines.launch

class SigningJobsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AuthSessionManager.initialize(applicationContext)
        RealFormRepository.initialize(applicationContext)

        setContent {
            DynamicFormDemoTheme {
                Surface {
                    SigningJobsScreen(
                        onClose = { finish() },
                        onOpenJob = { jobId ->
                            startActivity(SigningJobFormActivity.createIntent(this, jobId))
                        }
                    )
                }
            }
        }
    }

    companion object {
        fun createIntent(context: Context): Intent = Intent(context, SigningJobsActivity::class.java)
    }
}

@Composable
fun SigningJobsScreen(
    onClose: () -> Unit,
    onOpenJob: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var initialLoading by remember { mutableStateOf(true) }
    var refreshing by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf("") }
    var refreshError by remember { mutableStateOf("") }
    var jobs by remember { mutableStateOf<List<SigningJobListItem>>(emptyList()) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedStatusFilter by rememberSaveable { mutableStateOf(JobStatusFilter.ACTIVE) }

    suspend fun loadJobs(isRefresh: Boolean) {
        if (isRefresh) {
            refreshing = true
            refreshError = ""
        } else {
            initialLoading = true
            loadError = ""
        }

        try {
            jobs = RealFormRepository.getSigningJobs()
        } catch (ex: Exception) {
            val message = ex.message ?: "Could not load signing requests."
            if (isRefresh && jobs.isNotEmpty()) refreshError = message else loadError = message
        } finally {
            initialLoading = false
            refreshing = false
        }
    }

    LaunchedEffect(Unit) { loadJobs(isRefresh = false) }

    val activeCount = jobs.count { isActiveServerState(it.status) }
    val completedCount = jobs.count { it.status.equals("Completed", true) }
    val failedCount = jobs.count { it.status.equals("Failed", true) }
    val filteredJobs = jobs
        .filter { matchesStatusFilter(it, selectedStatusFilter) }
        .filter { matchesSearchQuery(it, searchQuery) }

    SigningAdaptiveLazyScreen(
        modifier = Modifier.background(MaterialTheme.colorScheme.background)
    ) { isExpanded ->
        item {
            SigningHeaderCard(
                label = "Assigned Work",
                title = "Signing Jobs",
                subtitle = "Open active signing requests and track the authoritative server status.",
                metrics = listOf(
                    SigningMetric("Active", activeCount.toString()),
                    SigningMetric("Completed", completedCount.toString()),
                    SigningMetric("Failed", failedCount.toString())
                )
            )
        }

        item {
            SigningJobsFilterPanel(
                searchQuery = searchQuery,
                selectedStatusFilter = selectedStatusFilter,
                resultCount = filteredJobs.size,
                refreshing = refreshing,
                onSearchChange = { searchQuery = it },
                onFilterChange = { selectedStatusFilter = it },
                onClear = { searchQuery = "" },
                onRefresh = { scope.launch { loadJobs(isRefresh = true) } }
            )
        }

        if (initialLoading) {
            item {
                SigningCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator()
                        Column {
                            Text(
                                "Loading signing requests",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Getting the latest server-assigned work.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (loadError.isNotBlank() && jobs.isEmpty()) {
            item {
                SigningMessageCard(
                    title = "Could not load assigned work",
                    message = loadError,
                    tone = SigningStatusTone.Error
                )
            }
        }

        if (refreshError.isNotBlank() && jobs.isNotEmpty()) {
            item {
                SigningMessageCard(
                    title = "Latest refresh failed",
                    message = "Previously loaded signing requests remain visible. $refreshError",
                    tone = SigningStatusTone.Warning
                )
            }
        }

        if (!initialLoading && loadError.isBlank() && filteredJobs.isEmpty()) {
            item {
                SigningMessageCard(
                    title = "No signing requests found",
                    message = if (searchQuery.isBlank()) {
                        "There are no requests matching the ${selectedStatusFilter.label} filter."
                    } else {
                        "No request matches '$searchQuery' with the ${selectedStatusFilter.label} filter."
                    },
                    tone = SigningStatusTone.Neutral
                )
            }
        }

        if (filteredJobs.isNotEmpty()) {
            item {
                Text(
                    text = "Signing Requests",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Black
                )
            }

            if (isExpanded) {
                item { SigningJobsTableHeader() }
            }

            items(filteredJobs, key = { it.jobId }) { job ->
                SigningJobRow(
                    job = job,
                    isExpanded = isExpanded,
                    onOpenJob = { onOpenJob(job.jobId) }
                )
            }
        }

        if (!isExpanded) {
            item {
                OutlinedButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
                    Text("Back to Forms")
                }
            }
        }
    }
}

@Composable
private fun SigningJobsFilterPanel(
    searchQuery: String,
    selectedStatusFilter: JobStatusFilter,
    resultCount: Int,
    refreshing: Boolean,
    onSearchChange: (String) -> Unit,
    onFilterChange: (JobStatusFilter) -> Unit,
    onClear: () -> Unit,
    onRefresh: () -> Unit
) {
    SigningCard {
        SigningSectionHeader(
            title = "Filter signing jobs",
            subtitle = "$resultCount loaded request(s) match the current search and filter."
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Search signing jobs") },
            placeholder = { Text("Title, customer, job ID, form ID, or reference...") }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            listOf(
                JobStatusFilter.ACTIVE,
                JobStatusFilter.PENDING,
                JobStatusFilter.IN_PROGRESS,
                JobStatusFilter.COMPLETED,
                JobStatusFilter.FAILED,
                JobStatusFilter.ALL
            ).forEach { filter ->
                FilterChip(
                    selected = selectedStatusFilter == filter,
                    onClick = { onFilterChange(filter) },
                    label = { Text(filter.label) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onClear, enabled = searchQuery.isNotBlank()) {
                Text("Clear")
            }
            Button(onClick = onRefresh, enabled = !refreshing) {
                Text(if (refreshing) "Refreshing..." else "Refresh", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SigningJobsTableHeader() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TableLabel("REQUEST", Modifier.weight(0.42f))
            TableLabel("FORM", Modifier.weight(0.20f))
            TableLabel("STATUS", Modifier.weight(0.18f))
            TableLabel("ACTION", Modifier.weight(0.20f))
        }
    }
}

@Composable
private fun TableLabel(text: String, modifier: Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Black
    )
}

@Composable
fun SigningJobCard(job: SigningJobListItem, onOpenJob: () -> Unit) {
    SigningJobRow(job = job, isExpanded = false, onOpenJob = onOpenJob)
}

@Composable
private fun SigningJobRow(
    job: SigningJobListItem,
    isExpanded: Boolean,
    onOpenJob: () -> Unit
) {
    val status = canonicalServerStatus(job.status)
    val canOpen = status == "Pending" || status == "InProgress"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        if (isExpanded) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(0.42f)) {
                    Text(
                        text = job.title,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = job.customerName?.takeIf { it.isNotBlank() } ?: shortId(job.jobId),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = job.formId,
                    modifier = Modifier.weight(0.20f),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                Row(modifier = Modifier.weight(0.18f)) {
                    SigningStatusPill(status, statusTone(status), compact = true)
                }
                Row(modifier = Modifier.weight(0.20f)) {
                    Button(onClick = onOpenJob, enabled = canOpen) {
                        Text(if (canOpen) "Open" else "Closed")
                    }
                }
            }
        } else {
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
                            job.title,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${job.formId} • ${job.customerName.orEmpty()}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    SigningStatusPill(status, statusTone(status), compact = true)
                }

                job.externalReference?.takeIf { it.isNotBlank() }?.let { reference ->
                    Text(
                        text = "Reference: $reference",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = onOpenJob,
                    enabled = canOpen,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (canOpen) "Open Signing Job" else "Terminal Record")
                }
            }
        }
    }
}

@Composable
private fun SigningMessageCard(
    title: String,
    message: String,
    tone: SigningStatusTone
) {
    SigningCard {
        SigningStatusPill(text = title, tone = tone)
        Text(
            text = message,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

private enum class JobStatusFilter(val label: String) {
    ACTIVE("Active"),
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    ALL("All")
}

private fun matchesStatusFilter(job: SigningJobListItem, filter: JobStatusFilter): Boolean {
    val status = canonicalServerStatus(job.status)
    return when (filter) {
        JobStatusFilter.ACTIVE -> status == "Pending" || status == "InProgress"
        JobStatusFilter.PENDING -> status == "Pending"
        JobStatusFilter.IN_PROGRESS -> status == "InProgress"
        JobStatusFilter.COMPLETED -> status == "Completed"
        JobStatusFilter.FAILED -> status == "Failed"
        JobStatusFilter.ALL -> true
    }
}

private fun matchesSearchQuery(job: SigningJobListItem, query: String): Boolean {
    val needle = query.trim()
    if (needle.isBlank()) return true

    return listOf(
        job.title,
        job.customerName.orEmpty(),
        job.jobId,
        job.formId,
        job.externalReference.orEmpty(),
        job.status
    ).any { it.contains(needle, ignoreCase = true) }
}

private fun isActiveServerState(status: String): Boolean {
    val normalized = canonicalServerStatus(status)
    return normalized == "Pending" || normalized == "InProgress"
}

private fun canonicalServerStatus(status: String): String {
    return when {
        status.equals("Pending", true) -> "Pending"
        status.equals("InProgress", true) || status.equals("In Progress", true) -> "InProgress"
        status.equals("Completed", true) -> "Completed"
        status.equals("Failed", true) -> "Failed"
        status.equals("Cancelled", true) -> "Cancelled"
        else -> status.ifBlank { "Unknown" }
    }
}

private fun statusTone(status: String): SigningStatusTone {
    return when (status) {
        "Completed" -> SigningStatusTone.Success
        "Failed" -> SigningStatusTone.Error
        "Cancelled" -> SigningStatusTone.Neutral
        "Pending" -> SigningStatusTone.Warning
        "InProgress" -> SigningStatusTone.Info
        else -> SigningStatusTone.Neutral
    }
}

private fun shortId(value: String): String {
    return if (value.length <= 12) value else value.take(8) + "..."
}
