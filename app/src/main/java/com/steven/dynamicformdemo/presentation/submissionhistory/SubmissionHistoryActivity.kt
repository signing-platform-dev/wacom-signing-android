package com.steven.dynamicformdemo.presentation.submissionhistory

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import com.steven.dynamicformdemo.auth.AuthSessionManager
import com.steven.dynamicformdemo.data.FormSubmissionListItem
import com.steven.dynamicformdemo.data.RealFormRepository
import com.steven.dynamicformdemo.presentation.common.SigningAdaptiveLazyScreen
import com.steven.dynamicformdemo.presentation.common.SigningCard
import com.steven.dynamicformdemo.presentation.common.SigningEmptyStateCard
import com.steven.dynamicformdemo.presentation.common.SigningHeaderCard
import com.steven.dynamicformdemo.presentation.common.SigningInfoRow
import com.steven.dynamicformdemo.presentation.common.SigningMetric
import com.steven.dynamicformdemo.presentation.common.SigningSectionHeader
import com.steven.dynamicformdemo.presentation.common.SigningSpacing
import com.steven.dynamicformdemo.presentation.common.SigningStatusPill
import com.steven.dynamicformdemo.presentation.common.SigningStatusTone
import com.steven.dynamicformdemo.presentation.pdfpreview.PdfPreviewActivity
import com.steven.dynamicformdemo.ui.theme.DynamicFormDemoTheme
import kotlinx.coroutines.launch

class SubmissionHistoryActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AuthSessionManager.initialize(applicationContext)
        RealFormRepository.initialize(applicationContext)

        setContent {
            DynamicFormDemoTheme {
                Surface {
                    SubmissionHistoryScreen(
                        onClose = {
                            finish()
                        }
                    )
                }
            }
        }
    }

    companion object {
        fun createIntent(context: Context): Intent {
            return Intent(context, SubmissionHistoryActivity::class.java)
        }
    }
}

@Composable
fun SubmissionHistoryScreen(
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var isLoading by remember {
        mutableStateOf(true)
    }

    var isRefreshing by remember {
        mutableStateOf(false)
    }

    var loadErrorMessage by remember {
        mutableStateOf("")
    }

    var refreshErrorMessage by remember {
        mutableStateOf("")
    }

    var submissions by remember {
        mutableStateOf<List<FormSubmissionListItem>>(emptyList())
    }

    suspend fun loadSubmissions(isRefresh: Boolean = false) {
        if (isRefresh) {
            isRefreshing = true
            refreshErrorMessage = ""
        } else {
            isLoading = true
            loadErrorMessage = ""
        }

        try {
            submissions = RealFormRepository
                .getSubmissions()
                .sortedByDescending { it.submittedAtUtc }
        } catch (ex: Exception) {
            val message = ex.message ?: "Could not load submission history."

            if (isRefresh && submissions.isNotEmpty()) {
                refreshErrorMessage = message
            } else {
                loadErrorMessage = message
            }
        } finally {
            if (isRefresh) {
                isRefreshing = false
            } else {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadSubmissions()
    }

    SigningAdaptiveLazyScreen(
        modifier = Modifier.background(MaterialTheme.colorScheme.background)
    ) { isExpanded ->
        item {
            OutlinedButton(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Back to Home",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            SigningHeaderCard(
                label = "Server Records",
                title = "Submission History",
                subtitle = "Review submissions by signer and open their generated PDF records.",
                metrics = listOf(
                    SigningMetric(
                        label = "Loaded Records",
                        value = submissions.size.toString()
                    )
                )
            )
        }

        item {
            SigningCard {
                SigningSectionHeader(
                    title = "History Controls",
                    subtitle = "Refresh the backend record list without discarding the currently displayed records if the refresh fails."
                )

                Button(
                    onClick = {
                        coroutineScope.launch {
                            loadSubmissions(isRefresh = true)
                        }
                    },
                    enabled = !isLoading && !isRefreshing,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isRefreshing) {
                            "Refreshing..."
                        } else {
                            "Refresh Submission History"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                if (refreshErrorMessage.isNotBlank()) {
                    SigningStatusPill(
                        text = "Refresh failed. Existing records remain visible: $refreshErrorMessage",
                        tone = SigningStatusTone.Error
                    )
                }
            }
        }

        if (isLoading) {
            item {
                SubmissionHistoryLoadingCard()
            }
        } else if (loadErrorMessage.isNotBlank()) {
            item {
                SubmissionHistoryLoadErrorCard(
                    message = loadErrorMessage,
                    onRetry = {
                        coroutineScope.launch {
                            loadSubmissions()
                        }
                    }
                )
            }
        } else if (submissions.isEmpty()) {
            item {
                SigningEmptyStateCard(
                    title = "No server submissions found",
                    message = "No submitted records are currently returned for this tenant."
                )
            }
        } else if (isExpanded) {
            items(
                items = submissions.chunked(2),
                key = { row -> row.first().submissionId }
            ) { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SigningSpacing.SectionGap)
                ) {
                    row.forEach { submission ->
                        Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            SubmissionHistoryCard(
                                submission = submission,
                                onViewPdf = {
                                    openSubmissionPdf(
                                        context = context,
                                        submissionId = submission.submissionId
                                    )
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
                items = submissions,
                key = { submission -> submission.submissionId }
            ) { submission ->
                SubmissionHistoryCard(
                    submission = submission,
                    onViewPdf = {
                        openSubmissionPdf(
                            context = context,
                            submissionId = submission.submissionId
                        )
                    }
                )
            }
        }
    }
}

private fun openSubmissionPdf(
    context: Context,
    submissionId: String
) {
    val intent = PdfPreviewActivity.createIntent(
        context = context,
        submissionId = submissionId
    )

    context.startActivity(intent)
}

@Composable
private fun SubmissionHistoryLoadingCard() {
    SigningCard {
        SigningSectionHeader(
            title = "Loading submission history",
            subtitle = "Retrieving submitted records from the backend."
        )

        CircularProgressIndicator()
    }
}

@Composable
private fun SubmissionHistoryLoadErrorCard(
    message: String,
    onRetry: () -> Unit
) {
    SigningCard {
        SigningStatusPill(
            text = "Could not load submission history",
            tone = SigningStatusTone.Error
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )

        Button(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Try Again",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SubmissionHistoryCard(
    submission: FormSubmissionListItem,
    onViewPdf: () -> Unit
) {
    val signerName = submission.signerName?.trim().orEmpty()

    SigningCard {
        SigningSectionHeader(
            title = signerName.ifBlank { submission.formId },
            subtitle = if (signerName.isBlank()) {
                "${submission.formId} · submitted ${formatDateForCard(submission.submittedAtUtc)}"
            } else {
                "${submission.formId} · submitted ${formatDateForCard(submission.submittedAtUtc)}"
            }
        )

        SigningStatusPill(
            text = "Server Record",
            tone = SigningStatusTone.Info
        )

        SigningInfoRow(
            label = "Signer",
            value = signerName.ifBlank { "Unnamed / legacy record" }
        )

        SigningInfoRow(
            label = "Form Version",
            value = submission.formVersion.toString()
        )

        SigningInfoRow(
            label = "Submitted",
            value = formatDateForCard(submission.submittedAtUtc)
        )

        Text(
            text = "Submission ID",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )

        SelectionContainer {
            Text(
                text = submission.submissionId,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Button(
            onClick = onViewPdf,
            enabled = submission.submissionId.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "View PDF",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun formatDateForCard(value: String): String {
    if (value.isBlank()) {
        return "Unknown"
    }

    return value.take(19).replace("T", " ")
}