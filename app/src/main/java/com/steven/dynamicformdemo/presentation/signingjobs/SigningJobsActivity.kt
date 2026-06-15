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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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

class SigningJobsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AuthSessionManager.initialize(applicationContext)
        RealFormRepository.initialize(applicationContext)

        setContent {
            DynamicFormDemoTheme {
                Surface {
                    SigningJobsScreen(
                        onClose = {
                            finish()
                        },
                        onOpenJob = { jobId ->
                            val intent = SigningJobFormActivity.createIntent(
                                context = this,
                                jobId = jobId
                            )

                            startActivity(intent)
                        }
                    )
                }
            }
        }
    }

    companion object {
        fun createIntent(context: Context): Intent {
            return Intent(context, SigningJobsActivity::class.java)
        }
    }
}

@Composable
fun SigningJobsScreen(
    onClose: () -> Unit,
    onOpenJob: (String) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    var isLoading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    var jobs by remember {
        mutableStateOf<List<SigningJobListItem>>(emptyList())
    }

    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    var selectedStatusFilter by rememberSaveable {
        mutableStateOf(JobStatusFilter.ACTIVE)
    }

    suspend fun loadJobs() {
        try {
            isLoading = true
            errorMessage = ""

            jobs = RealFormRepository.getSigningJobs()
        } catch (ex: Exception) {
            errorMessage = ex.message ?: "Could not load signing jobs."
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        loadJobs()
    }

    val activeJobCount = jobs.count { job ->
        isActiveJob(job.status)
    }

    val pendingSyncCount = jobs.count { job ->
        job.status.equals("PendingSync", ignoreCase = true)
    }

    val completedJobCount = jobs.count { job ->
        job.status.equals("Completed", ignoreCase = true)
    }

    val failedJobCount = jobs.count { job ->
        job.status.equals("Failed", ignoreCase = true)
    }

    val filteredJobs = jobs
        .filter { job ->
            matchesStatusFilter(
                job = job,
                filter = selectedStatusFilter
            )
        }
        .filter { job ->
            matchesSearchQuery(
                job = job,
                query = searchQuery
            )
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CalmPageBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        OutlinedButton(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Back to Home",
                color = CalmPrimaryDark,
                fontWeight = FontWeight.Bold
            )
        }

        SigningJobsHeaderCard(
            activeJobCount = activeJobCount,
            pendingSyncCount = pendingSyncCount,
            completedJobCount = completedJobCount,
            failedJobCount = failedJobCount
        )

        SigningJobsSearchCard(
            searchQuery = searchQuery,
            selectedStatusFilter = selectedStatusFilter,
            resultCount = filteredJobs.size,
            isLoading = isLoading,
            onSearchQueryChange = {
                searchQuery = it
            },
            onStatusFilterChange = {
                selectedStatusFilter = it
            },
            onClearSearch = {
                searchQuery = ""
            },
            onRefresh = {
                coroutineScope.launch {
                    loadJobs()
                }
            }
        )

        if (isLoading) {
            LoadingJobsCard()
        }

        if (errorMessage.isNotBlank()) {
            ErrorCard(message = errorMessage)
        }

        if (!isLoading && errorMessage.isBlank() && filteredJobs.isEmpty()) {
            EmptyJobsCard(
                searchQuery = searchQuery,
                selectedStatusFilter = selectedStatusFilter
            )
        }

        filteredJobs.forEach { job ->
            SigningJobCard(
                job = job,
                onOpenJob = {
                    onOpenJob(job.jobId)
                }
            )
        }
    }
}

@Composable
private fun SigningJobsHeaderCard(
    activeJobCount: Int,
    pendingSyncCount: Int,
    completedJobCount: Int,
    failedJobCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = CalmPrimaryDark
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.22f)
                )
            ) {
                Text(
                    text = "Signing Jobs",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Assigned Work",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Search by job title, job ID, customer, external reference, form ID, or status.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HeaderMetric(
                    label = "Active",
                    value = activeJobCount.toString(),
                    modifier = Modifier.weight(1f)
                )

                HeaderMetric(
                    label = "Sync",
                    value = pendingSyncCount.toString(),
                    modifier = Modifier.weight(1f)
                )

                HeaderMetric(
                    label = "Done",
                    value = completedJobCount.toString(),
                    modifier = Modifier.weight(1f)
                )

                HeaderMetric(
                    label = "Failed",
                    value = failedJobCount.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeaderMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.12f),
        border = BorderStroke(
            width = 1.dp,
            color = Color.White.copy(alpha = 0.16f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = value,
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black
            )

            Text(
                text = label,
                color = Color.White.copy(alpha = 0.78f),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun SigningJobsSearchCard(
    searchQuery: String,
    selectedStatusFilter: JobStatusFilter,
    resultCount: Int,
    isLoading: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onStatusFilterChange: (JobStatusFilter) -> Unit,
    onClearSearch: () -> Unit,
    onRefresh: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = CalmCardBackground
        ),
        border = BorderStroke(
            width = 1.dp,
            color = CalmCardBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionHeader(
                title = "Find a Signing Job",
                subtitle = "$resultCount job(s) match your search and filter."
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = {
                    Text(
                        text = "Search signing jobs",
                        color = CalmSecondaryText
                    )
                },
                placeholder = {
                    Text(
                        text = "Example: customer name, job ID, form ID, reference",
                        color = CalmMutedText
                    )
                }
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JobFilterChip(
                        text = "Active",
                        selected = selectedStatusFilter == JobStatusFilter.ACTIVE,
                        onClick = {
                            onStatusFilterChange(JobStatusFilter.ACTIVE)
                        }
                    )

                    JobFilterChip(
                        text = "Pending",
                        selected = selectedStatusFilter == JobStatusFilter.PENDING,
                        onClick = {
                            onStatusFilterChange(JobStatusFilter.PENDING)
                        }
                    )

                    JobFilterChip(
                        text = "In Progress",
                        selected = selectedStatusFilter == JobStatusFilter.IN_PROGRESS,
                        onClick = {
                            onStatusFilterChange(JobStatusFilter.IN_PROGRESS)
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JobFilterChip(
                        text = "Pending Sync",
                        selected = selectedStatusFilter == JobStatusFilter.PENDING_SYNC,
                        onClick = {
                            onStatusFilterChange(JobStatusFilter.PENDING_SYNC)
                        }
                    )

                    JobFilterChip(
                        text = "Failed",
                        selected = selectedStatusFilter == JobStatusFilter.FAILED,
                        onClick = {
                            onStatusFilterChange(JobStatusFilter.FAILED)
                        }
                    )

                    JobFilterChip(
                        text = "Completed",
                        selected = selectedStatusFilter == JobStatusFilter.COMPLETED,
                        onClick = {
                            onStatusFilterChange(JobStatusFilter.COMPLETED)
                        }
                    )

                    JobFilterChip(
                        text = "All",
                        selected = selectedStatusFilter == JobStatusFilter.ALL,
                        onClick = {
                            onStatusFilterChange(JobStatusFilter.ALL)
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onClearSearch,
                    enabled = searchQuery.isNotBlank()
                ) {
                    Text(
                        text = "Clear Search",
                        color = CalmPrimaryDark
                    )
                }

                TextButton(
                    onClick = onRefresh,
                    enabled = !isLoading
                ) {
                    Text(
                        text = if (isLoading) "Refreshing..." else "Refresh",
                        color = CalmPrimaryDark
                    )
                }
            }
        }
    }
}

@Composable
private fun JobFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = text,
                color = if (selected) {
                    CalmPrimaryDark
                } else {
                    CalmSecondaryText
                },
                fontWeight = if (selected) {
                    FontWeight.Bold
                } else {
                    FontWeight.SemiBold
                }
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = CalmPrimarySoft,
            selectedLabelColor = CalmPrimaryDark,
            containerColor = CalmCardBackground,
            labelColor = CalmSecondaryText
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = CalmCardBorder,
            selectedBorderColor = CalmPrimary.copy(alpha = 0.35f)
        )
    )
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = CalmMainText,
            fontWeight = FontWeight.Black
        )

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = CalmSecondaryText
        )
    }
}

@Composable
private fun LoadingJobsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = CalmCardBackground
        ),
        border = BorderStroke(
            width = 1.dp,
            color = CalmCardBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                color = CalmPrimary
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Loading signing jobs",
                    style = MaterialTheme.typography.titleMedium,
                    color = CalmMainText,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Please wait while the app gets the latest assigned work.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CalmSecondaryText
                )
            }
        }
    }
}

@Composable
private fun ErrorCard(
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = CalmErrorSoft
        ),
        border = BorderStroke(
            width = 1.dp,
            color = CalmErrorText.copy(alpha = 0.16f)
        )
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(16.dp),
            color = CalmErrorText,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun EmptyJobsCard(
    searchQuery: String,
    selectedStatusFilter: JobStatusFilter
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = CalmSoftGray
        ),
        border = BorderStroke(
            width = 1.dp,
            color = CalmCardBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "No signing jobs found",
                style = MaterialTheme.typography.titleMedium,
                color = CalmMainText,
                fontWeight = FontWeight.Bold
            )

            val searchText = if (searchQuery.isBlank()) {
                "No search text was entered."
            } else {
                "Search text: $searchQuery."
            }

            Text(
                text = "$searchText Current filter: ${selectedStatusFilter.label}.",
                style = MaterialTheme.typography.bodyMedium,
                color = CalmSecondaryText
            )
        }
    }
}

@Composable
fun SigningJobCard(
    job: SigningJobListItem,
    onOpenJob: () -> Unit
) {
    val canOpenJob = canOpenJob(job.status)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = CalmCardBackground
        ),
        border = BorderStroke(
            width = 1.dp,
            color = CalmCardBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = CalmPrimarySoft,
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = job.title.trim().take(1).ifBlank { "J" }.uppercase(),
                        color = CalmPrimaryDark,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = job.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = CalmMainText,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "Job ID: ${job.jobId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CalmSecondaryText
                    )
                }

                JobStatusPill(status = job.status)
            }

            HorizontalDivider(
                color = CalmCardBorder
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                JobInfoRow(
                    label = "Form",
                    value = job.formId
                )

                if (!job.customerName.isNullOrBlank()) {
                    JobInfoRow(
                        label = "Customer",
                        value = job.customerName
                    )
                }

                if (!job.externalReference.isNullOrBlank()) {
                    JobInfoRow(
                        label = "Reference",
                        value = job.externalReference
                    )
                }

                JobInfoRow(
                    label = "Created",
                    value = formatDateForCard(job.createdAtUtc)
                )

                JobInfoRow(
                    label = "Updated",
                    value = formatDateForCard(job.updatedAtUtc)
                )
            }

            Button(
                onClick = onOpenJob,
                enabled = canOpenJob,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = getJobButtonText(job.status),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun JobStatusPill(
    status: String
) {
    val colors = jobStatusColors(status)

    val displayText = if (status.equals("PendingSync", ignoreCase = true)) {
        "Pending Sync"
    } else if (status.equals("InProgress", ignoreCase = true)) {
        "In Progress"
    } else {
        status
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = colors.container,
        border = BorderStroke(
            width = 1.dp,
            color = colors.text.copy(alpha = 0.18f)
        )
    ) {
        Text(
            text = displayText,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            color = colors.text,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold
        )
    }
}

private data class JobPillColors(
    val container: Color,
    val text: Color
)

private fun jobStatusColors(
    status: String
): JobPillColors {
    return when {
        status.equals("Failed", ignoreCase = true) -> {
            JobPillColors(
                container = CalmErrorSoft,
                text = CalmErrorText
            )
        }

        status.equals("Completed", ignoreCase = true) -> {
            JobPillColors(
                container = CalmSuccessSoft,
                text = CalmSuccessText
            )
        }

        status.equals("PendingSync", ignoreCase = true) -> {
            JobPillColors(
                container = CalmInfoSoft,
                text = CalmInfoText
            )
        }

        status.equals("Pending", ignoreCase = true) ||
                status.equals("Assigned", ignoreCase = true) ||
                status.equals("InProgress", ignoreCase = true) ||
                status.equals("In Progress", ignoreCase = true) -> {
            JobPillColors(
                container = CalmInfoSoft,
                text = CalmInfoText
            )
        }

        else -> {
            JobPillColors(
                container = CalmNeutralSoft,
                text = CalmNeutralText
            )
        }
    }
}

@Composable
private fun JobInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "$label:",
            modifier = Modifier.weight(0.35f),
            style = MaterialTheme.typography.bodyMedium,
            color = CalmMutedText,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = value,
            modifier = Modifier.weight(0.65f),
            style = MaterialTheme.typography.bodyMedium,
            color = CalmMainText,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private enum class JobStatusFilter(
    val label: String
) {
    ACTIVE("Active"),
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    PENDING_SYNC("Pending Sync"),
    FAILED("Failed"),
    COMPLETED("Completed"),
    ALL("All")
}

private fun matchesStatusFilter(
    job: SigningJobListItem,
    filter: JobStatusFilter
): Boolean {
    return when (filter) {
        JobStatusFilter.ACTIVE -> {
            isActiveJob(job.status)
        }

        JobStatusFilter.PENDING -> {
            job.status.equals("Pending", ignoreCase = true) ||
                    job.status.equals("Assigned", ignoreCase = true)
        }

        JobStatusFilter.IN_PROGRESS -> {
            job.status.equals("InProgress", ignoreCase = true) ||
                    job.status.equals("In Progress", ignoreCase = true)
        }

        JobStatusFilter.PENDING_SYNC -> {
            job.status.equals("PendingSync", ignoreCase = true)
        }

        JobStatusFilter.FAILED -> {
            job.status.equals("Failed", ignoreCase = true)
        }

        JobStatusFilter.COMPLETED -> {
            job.status.equals("Completed", ignoreCase = true)
        }

        JobStatusFilter.ALL -> {
            true
        }
    }
}

private fun matchesSearchQuery(
    job: SigningJobListItem,
    query: String
): Boolean {
    val cleanQuery = query.trim()

    if (cleanQuery.isBlank()) {
        return true
    }

    return job.title.contains(cleanQuery, ignoreCase = true) ||
            job.jobId.contains(cleanQuery, ignoreCase = true) ||
            job.formId.contains(cleanQuery, ignoreCase = true) ||
            job.status.contains(cleanQuery, ignoreCase = true) ||
            job.customerName.orEmpty().contains(cleanQuery, ignoreCase = true) ||
            job.externalReference.orEmpty().contains(cleanQuery, ignoreCase = true)
}

private fun isActiveJob(
    status: String
): Boolean {
    return status.equals("Pending", ignoreCase = true) ||
            status.equals("Assigned", ignoreCase = true) ||
            status.equals("InProgress", ignoreCase = true) ||
            status.equals("In Progress", ignoreCase = true) ||
            status.equals("PendingSync", ignoreCase = true) ||
            status.equals("Failed", ignoreCase = true)
}

private fun canOpenJob(
    status: String
): Boolean {
    return status.equals("Pending", ignoreCase = true) ||
            status.equals("Assigned", ignoreCase = true) ||
            status.equals("InProgress", ignoreCase = true) ||
            status.equals("In Progress", ignoreCase = true) ||
            status.equals("Failed", ignoreCase = true)
}

private fun getJobButtonText(
    status: String
): String {
    return when {
        status.equals("Pending", ignoreCase = true) -> "Start Job"
        status.equals("Assigned", ignoreCase = true) -> "Start Job"
        status.equals("InProgress", ignoreCase = true) -> "Continue Job"
        status.equals("In Progress", ignoreCase = true) -> "Continue Job"
        status.equals("PendingSync", ignoreCase = true) -> "Waiting for Sync"
        status.equals("Failed", ignoreCase = true) -> "Retry Job"
        status.equals("Completed", ignoreCase = true) -> "Job Completed"
        status.equals("Cancelled", ignoreCase = true) -> "Job Cancelled"
        else -> "Open Job"
    }
}

private fun formatDateForCard(value: String): String {
    if (value.isBlank()) {
        return "Unknown"
    }

    return value.take(10)
}