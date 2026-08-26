package com.steven.dynamicformdemo.presentation.signingjobs

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.auth.AuthSessionManager
import com.steven.dynamicformdemo.data.RealFormRepository
import com.steven.dynamicformdemo.data.SigningJobListItem
import com.steven.dynamicformdemo.presentation.common.SigningAdaptiveLazyScreen
import com.steven.dynamicformdemo.presentation.common.SigningAdaptivePair
import com.steven.dynamicformdemo.ui.theme.DynamicFormDemoTheme
import kotlinx.coroutines.launch

private val CalmPrimary = Color(0xFF4F7FAB)
private val CalmPrimaryDark = Color(0xFF243B63)
private val CalmPrimarySoft = Color(0xFFEAF2FA)
private val CalmPageBackground = Color(0xFFF7F9FC)
private val CalmCardBackground = Color(0xFFFFFFFF)
private val CalmCardBorder = Color(0xFFE1E6ED)
private val CalmSoftGray = Color(0xFFF0F3F7)
private val CalmMainText = Color(0xFF202124)
private val CalmSecondaryText = Color(0xFF5B6472)
private val CalmMutedText = Color(0xFF737B88)
private val CalmSuccessSoft = Color(0xFFF2F8F5)
private val CalmSuccessText = Color(0xFF14532D)
private val CalmInfoSoft = Color(0xFFEAF2FA)
private val CalmInfoText = Color(0xFF243B63)
private val CalmNeutralSoft = Color(0xFFF0F3F7)
private val CalmNeutralText = Color(0xFF3F4A5A)
private val CalmErrorSoft = Color(0xFFFCF2F1)
private val CalmErrorText = Color(0xFF7F1D1D)
private val CalmWarningSoft = Color(0xFFFFF7E8)
private val CalmWarningText = Color(0xFF7A4A00)

private val serverLifecycleStates = setOf(
    "Pending",
    "InProgress",
    "Completed",
    "Failed",
    "Cancelled"
)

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
    val coroutineScope = rememberCoroutineScope()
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
    val cancelledCount = jobs.count { it.status.equals("Cancelled", true) }
    val filteredJobs = jobs
        .filter { matchesStatusFilter(it, selectedStatusFilter) }
        .filter { matchesSearchQuery(it, searchQuery) }

    SigningAdaptiveLazyScreen(
        modifier = Modifier.background(CalmPageBackground)
    ) { isExpanded ->
        item {
            OutlinedButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
                Text("Back to Home", color = CalmPrimaryDark, fontWeight = FontWeight.Bold)
            }
        }

        item {
            HeaderCard(
                isExpanded = isExpanded,
                activeCount = activeCount,
                completedCount = completedCount,
                failedCount = failedCount,
                cancelledCount = cancelledCount
            )
        }

        item {
            SearchAndFilterCard(
                searchQuery = searchQuery,
                selectedStatusFilter = selectedStatusFilter,
                resultCount = filteredJobs.size,
                refreshing = refreshing,
                onSearchChange = { searchQuery = it },
                onFilterChange = { selectedStatusFilter = it },
                onClear = { searchQuery = "" },
                onRefresh = { coroutineScope.launch { loadJobs(isRefresh = true) } }
            )
        }

        if (initialLoading) {
            item { LoadingCard() }
        }

        if (loadError.isNotBlank() && jobs.isEmpty()) {
            item { MessageCard("Could not load assigned work", loadError, MessageTone.ERROR) }
        }

        if (refreshError.isNotBlank() && jobs.isNotEmpty()) {
            item {
                MessageCard(
                    "Latest refresh failed",
                    "The previously loaded signing requests are still shown. $refreshError",
                    MessageTone.WARNING
                )
            }
        }

        if (!initialLoading && loadError.isBlank() && filteredJobs.isEmpty()) {
            item {
                MessageCard(
                    "No signing requests found",
                    if (searchQuery.isBlank()) {
                        "There are no requests matching the ${selectedStatusFilter.label} filter."
                    } else {
                        "No request matches '$searchQuery' with the ${selectedStatusFilter.label} filter."
                    },
                    MessageTone.NEUTRAL
                )
            }
        }

        items(filteredJobs, key = { it.jobId }) { job ->
            SigningJobCard(job = job, onOpenJob = { onOpenJob(job.jobId) })
        }
    }
}

@Composable
private fun HeaderCard(
    isExpanded: Boolean,
    activeCount: Int,
    completedCount: Int,
    failedCount: Int,
    cancelledCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = CalmPrimaryDark)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Signing Requests", color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text("Assigned Work", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            Text(
                "Server workflow states are shown separately from local drafts and Pending Sync submissions.",
                color = Color.White.copy(alpha = 0.88f),
                style = MaterialTheme.typography.bodyMedium
            )

            SigningAdaptivePair(
                isExpanded = isExpanded,
                first = {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HeaderMetric("Active", activeCount, Modifier.weight(1f))
                        HeaderMetric("Completed", completedCount, Modifier.weight(1f))
                    }
                },
                second = {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HeaderMetric("Failed", failedCount, Modifier.weight(1f))
                        HeaderMetric("Cancelled", cancelledCount, Modifier.weight(1f))
                    }
                }
            )
        }
    }
}

@Composable
private fun HeaderMetric(label: String, value: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
    ) {
        Column(modifier = Modifier.padding(13.dp)) {
            Text(value.toString(), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
            Text(label, color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SearchAndFilterCard(
    searchQuery: String,
    selectedStatusFilter: JobStatusFilter,
    resultCount: Int,
    refreshing: Boolean,
    onSearchChange: (String) -> Unit,
    onFilterChange: (JobStatusFilter) -> Unit,
    onClear: () -> Unit,
    onRefresh: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CalmCardBackground),
        border = BorderStroke(1.dp, CalmCardBorder)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Find a Signing Request", style = MaterialTheme.typography.titleLarge, color = CalmMainText, fontWeight = FontWeight.Black)
            Text("$resultCount loaded request(s) match the current search and filter.", color = CalmSecondaryText)

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search signing requests") },
                placeholder = { Text("Title, customer, job ID, form ID, reference, or server status") }
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Filter(JobStatusFilter.ACTIVE, selectedStatusFilter, onFilterChange, Modifier.weight(1f))
                    Filter(JobStatusFilter.PENDING, selectedStatusFilter, onFilterChange, Modifier.weight(1f))
                    Filter(JobStatusFilter.IN_PROGRESS, selectedStatusFilter, onFilterChange, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Filter(JobStatusFilter.COMPLETED, selectedStatusFilter, onFilterChange, Modifier.weight(1f))
                    Filter(JobStatusFilter.FAILED, selectedStatusFilter, onFilterChange, Modifier.weight(1f))
                    Filter(JobStatusFilter.CANCELLED, selectedStatusFilter, onFilterChange, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    Filter(JobStatusFilter.ALL, selectedStatusFilter, onFilterChange, Modifier.weight(1f))
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton(onClick = onClear, enabled = searchQuery.isNotBlank()) { Text("Clear Search") }
                TextButton(onClick = onRefresh, enabled = !refreshing) { Text(if (refreshing) "Refreshing…" else "Refresh") }
            }
        }
    }
}

@Composable
private fun Filter(
    filter: JobStatusFilter,
    selected: JobStatusFilter,
    onSelect: (JobStatusFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        modifier = modifier,
        selected = selected == filter,
        onClick = { onSelect(filter) },
        label = { Text(filter.label, fontWeight = FontWeight.SemiBold) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CalmPrimarySoft),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected == filter,
            borderColor = CalmCardBorder,
            selectedBorderColor = CalmPrimary.copy(alpha = 0.4f)
        )
    )
}

@Composable
private fun LoadingCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CalmCardBackground),
        border = BorderStroke(1.dp, CalmCardBorder)
    ) {
        Row(modifier = Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(color = CalmPrimary)
            Column {
                Text("Loading signing requests", fontWeight = FontWeight.Bold, color = CalmMainText)
                Text("Getting the latest server-assigned work.", color = CalmSecondaryText)
            }
        }
    }
}

private enum class MessageTone { ERROR, WARNING, NEUTRAL }

@Composable
private fun MessageCard(title: String, message: String, tone: MessageTone) {
    val container = when (tone) {
        MessageTone.ERROR -> CalmErrorSoft
        MessageTone.WARNING -> CalmWarningSoft
        MessageTone.NEUTRAL -> CalmSoftGray
    }
    val text = when (tone) {
        MessageTone.ERROR -> CalmErrorText
        MessageTone.WARNING -> CalmWarningText
        MessageTone.NEUTRAL -> CalmNeutralText
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container),
        border = BorderStroke(1.dp, text.copy(alpha = 0.18f))
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = text, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
            Text(message, color = text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun SigningJobCard(job: SigningJobListItem, onOpenJob: () -> Unit) {
    val knownStatus = canonicalServerStatus(job.status)
    val canOpen = knownStatus == "Pending" || knownStatus == "InProgress"
    val terminal = knownStatus == "Completed" || knownStatus == "Failed" || knownStatus == "Cancelled"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CalmCardBackground),
        border = BorderStroke(1.dp, CalmCardBorder)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(48.dp).background(CalmPrimarySoft, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(job.title.trim().take(1).ifBlank { "S" }.uppercase(), color = CalmPrimaryDark, fontWeight = FontWeight.Black)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(job.title, style = MaterialTheme.typography.titleMedium, color = CalmMainText, fontWeight = FontWeight.Black)
                    Text("Job ID: ${job.jobId}", style = MaterialTheme.typography.bodySmall, color = CalmSecondaryText)
                }
                StatusPill(job.status)
            }

            HorizontalDivider(color = CalmCardBorder)
            InfoRow("Form", job.formId)
            if (!job.customerName.isNullOrBlank()) InfoRow("Customer", job.customerName)
            if (!job.externalReference.isNullOrBlank()) InfoRow("Reference", job.externalReference)
            InfoRow("Created", formatDateForCard(job.createdAtUtc))
            InfoRow("Updated", formatDateForCard(job.updatedAtUtc))

            if (knownStatus == null) {
                MessageCard(
                    "Unrecognized server status",
                    "This cached/request status is not part of the reviewed workflow contract. The app will not open or retry it automatically.",
                    MessageTone.WARNING
                )
            } else if (terminal) {
                Text(
                    "This is a terminal server record. It is not reopened or retried in place.",
                    color = CalmSecondaryText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(onClick = onOpenJob, enabled = canOpen, modifier = Modifier.fillMaxWidth()) {
                Text(
                    when (knownStatus) {
                        "Pending" -> "Start Signing"
                        "InProgress" -> "Continue Signing"
                        "Completed" -> "Completed"
                        "Failed" -> "Failed — New Request Required"
                        "Cancelled" -> "Cancelled"
                        else -> "Unavailable"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun StatusPill(status: String) {
    val canonical = canonicalServerStatus(status)
    val colors = when (canonical) {
        "Completed" -> CalmSuccessSoft to CalmSuccessText
        "Failed" -> CalmErrorSoft to CalmErrorText
        "Cancelled" -> CalmNeutralSoft to CalmNeutralText
        "Pending", "InProgress" -> CalmInfoSoft to CalmInfoText
        else -> CalmWarningSoft to CalmWarningText
    }
    Surface(shape = RoundedCornerShape(999.dp), color = colors.first, border = BorderStroke(1.dp, colors.second.copy(alpha = 0.18f))) {
        Text(
            text = when (canonical) {
                "InProgress" -> "In Progress"
                null -> "Unknown"
                else -> canonical
            },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            color = colors.second,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("$label:", modifier = Modifier.weight(0.35f), color = CalmMutedText, fontWeight = FontWeight.Bold)
        Text(value, modifier = Modifier.weight(0.65f), color = CalmMainText, fontWeight = FontWeight.SemiBold)
    }
}

private enum class JobStatusFilter(val label: String) {
    ACTIVE("Active"),
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    CANCELLED("Cancelled"),
    ALL("All")
}

private fun canonicalServerStatus(status: String): String? {
    return serverLifecycleStates.firstOrNull { it.equals(status.trim(), ignoreCase = true) }
}

private fun isActiveServerState(status: String): Boolean {
    val canonical = canonicalServerStatus(status)
    return canonical == "Pending" || canonical == "InProgress"
}

private fun matchesStatusFilter(job: SigningJobListItem, filter: JobStatusFilter): Boolean {
    val canonical = canonicalServerStatus(job.status)
    return when (filter) {
        JobStatusFilter.ACTIVE -> canonical == "Pending" || canonical == "InProgress"
        JobStatusFilter.PENDING -> canonical == "Pending"
        JobStatusFilter.IN_PROGRESS -> canonical == "InProgress"
        JobStatusFilter.COMPLETED -> canonical == "Completed"
        JobStatusFilter.FAILED -> canonical == "Failed"
        JobStatusFilter.CANCELLED -> canonical == "Cancelled"
        JobStatusFilter.ALL -> true
    }
}

private fun matchesSearchQuery(job: SigningJobListItem, query: String): Boolean {
    val clean = query.trim()
    if (clean.isBlank()) return true
    return job.title.contains(clean, true) ||
        job.jobId.contains(clean, true) ||
        job.formId.contains(clean, true) ||
        job.status.contains(clean, true) ||
        job.customerName.orEmpty().contains(clean, true) ||
        job.externalReference.orEmpty().contains(clean, true)
}

private fun formatDateForCard(value: String): String = if (value.isBlank()) "Unknown" else value.take(10)
