package com.steven.dynamicformdemo.presentation.submissionhistory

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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.auth.AuthSessionManager
import com.steven.dynamicformdemo.data.FormSubmissionListItem
import com.steven.dynamicformdemo.data.RealFormRepository
import com.steven.dynamicformdemo.presentation.pdfpreview.PdfPreviewActivity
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

private val CalmErrorSoft = Color(0xFFFCF2F1)
private val CalmErrorText = Color(0xFF7F1D1D)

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

    var errorMessage by remember {
        mutableStateOf("")
    }

    var submissions by remember {
        mutableStateOf<List<FormSubmissionListItem>>(emptyList())
    }

    suspend fun loadSubmissions() {
        try {
            isLoading = true
            errorMessage = ""

            submissions = RealFormRepository
                .getSubmissions()
                .sortedByDescending { it.submittedAtUtc }
        } catch (ex: Exception) {
            errorMessage = ex.message ?: "Could not load submission history."
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        loadSubmissions()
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

        SubmissionHistoryHeader(
            submissionCount = submissions.size
        )

        Button(
            onClick = {
                coroutineScope.launch {
                    loadSubmissions()
                }
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (isLoading) "Refreshing..." else "Refresh Submissions",
                fontWeight = FontWeight.Bold
            )
        }

        HorizontalDivider(
            color = CalmCardBorder
        )

        if (isLoading) {
            LoadingSubmissionsCard()
        }

        if (errorMessage.isNotBlank()) {
            ErrorSubmissionsCard(
                message = errorMessage
            )
        }

        if (!isLoading && errorMessage.isBlank() && submissions.isEmpty()) {
            EmptySubmissionsCard()
        }

        submissions.forEach { submission ->
            SubmissionHistoryCard(
                submission = submission,
                onViewPdf = {
                    val intent = PdfPreviewActivity.createIntent(
                        context = context,
                        submissionId = submission.submissionId
                    )

                    context.startActivity(intent)
                }
            )
        }
    }
}

@Composable
private fun SubmissionHistoryHeader(
    submissionCount: Int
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AssistChip(
                onClick = {},
                label = {
                    Text("Backend Records")
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = Color.White.copy(alpha = 0.14f),
                    labelColor = Color.White
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.22f)
                )
            )

            Text(
                text = "Submission History",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Review previously submitted forms and open generated PDF records.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.88f)
            )

            Surface(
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
                        text = submissionCount.toString(),
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "Total submissions",
                        color = Color.White.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingSubmissionsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = CalmCardBackground
        ),
        border = BorderStroke(
            width = 1.dp,
            color = CalmCardBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(
                color = CalmPrimary
            )

            Text(
                text = "Loading submissions...",
                style = MaterialTheme.typography.bodyMedium,
                color = CalmSecondaryText
            )
        }
    }
}

@Composable
private fun ErrorSubmissionsCard(
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = CalmErrorSoft
        ),
        border = BorderStroke(
            width = 1.dp,
            color = CalmErrorText.copy(alpha = 0.16f)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Could not load submissions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = CalmErrorText
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = CalmErrorText
            )
        }
    }
}

@Composable
private fun EmptySubmissionsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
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
                text = "No submissions found",
                style = MaterialTheme.typography.titleMedium,
                color = CalmMainText,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "After a form or signing job is submitted, it will appear here.",
                style = MaterialTheme.typography.bodyMedium,
                color = CalmSecondaryText
            )
        }
    }
}

@Composable
fun SubmissionHistoryCard(
    submission: FormSubmissionListItem,
    onViewPdf: () -> Unit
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
                        text = submission.formId.take(1).uppercase(),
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
                        text = submission.formId,
                        style = MaterialTheme.typography.titleMedium,
                        color = CalmMainText,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "Submitted: ${formatDateForCard(submission.submittedAtUtc)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CalmSecondaryText
                    )
                }
            }

            HorizontalDivider(
                color = CalmCardBorder
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SubmissionInfoPill(
                    label = "Version",
                    value = submission.formVersion.toString(),
                    modifier = Modifier.weight(1f)
                )

                SubmissionInfoPill(
                    label = "PDF",
                    value = "Ready",
                    modifier = Modifier.weight(1f)
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Submission ID",
                    style = MaterialTheme.typography.bodySmall,
                    color = CalmMutedText,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = submission.submissionId,
                    style = MaterialTheme.typography.bodySmall,
                    color = CalmMainText
                )
            }

            Button(
                onClick = onViewPdf,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "View PDF",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SubmissionInfoPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = CalmPrimarySoft,
        border = BorderStroke(
            width = 1.dp,
            color = CalmPrimary.copy(alpha = 0.18f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = CalmSecondaryText
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = CalmPrimaryDark,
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