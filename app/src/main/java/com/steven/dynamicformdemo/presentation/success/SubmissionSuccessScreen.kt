package com.steven.dynamicformdemo.presentation.success

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.data.RealFormRepository
import com.steven.dynamicformdemo.data.SubmissionResponse
import com.steven.dynamicformdemo.presentation.common.SigningAdaptivePair
import com.steven.dynamicformdemo.presentation.common.SigningAdaptiveScrollableScreen
import com.steven.dynamicformdemo.presentation.common.SigningLayout
import com.steven.dynamicformdemo.presentation.common.SigningStatusPill
import com.steven.dynamicformdemo.presentation.common.SigningStatusTone
import com.steven.dynamicformdemo.presentation.pdfpreview.PdfPreviewActivity
import com.steven.dynamicformdemo.presentation.submissionhistory.SubmissionHistoryActivity

@Composable
fun SubmissionSuccessScreen(
    response: SubmissionResponse,
    onBackToForms: () -> Unit
) {
    val context = LocalContext.current
    val isSavedOffline = RealFormRepository.isSavedOfflineResponse(response)

    fun openSubmissionPdfInsideApp() {
        val intent = PdfPreviewActivity.createIntent(
            context = context,
            submissionId = response.submissionId
        )

        context.startActivity(intent)
    }

    fun openSubmissionHistory() {
        val intent = SubmissionHistoryActivity.createIntent(
            context = context
        )

        context.startActivity(intent)
    }

    SigningAdaptiveScrollableScreen(
        modifier = Modifier.background(MaterialTheme.colorScheme.surface),
        maxContentWidth = SigningLayout.MaxLoginWidth
    ) { isExpanded ->
        ReceiptHeader(
            isSavedOffline = isSavedOffline
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SigningStatusPill(
                    text = if (isSavedOffline) {
                        "Saved Offline"
                    } else {
                        response.status.ifBlank { "Submitted" }
                    },
                    tone = if (isSavedOffline) {
                        SigningStatusTone.Warning
                    } else {
                        SigningStatusTone.Success
                    }
                )

                Text(
                    text = response.message,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                if (isSavedOffline) {
                    Text(
                        text = "This record is stored on this tablet and still needs to sync before its server PDF can be opened.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                HorizontalDivider()

                Text(
                    text = if (isSavedOffline) {
                        "Local Submission ID"
                    } else {
                        "Submission ID"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )

                SelectionContainer {
                    Text(
                        text = response.submissionId,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        SigningAdaptivePair(
            isExpanded = isExpanded,
            first = {
                Button(
                    onClick = {
                        openSubmissionPdfInsideApp()
                    },
                    enabled = !isSavedOffline && response.submissionId.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isSavedOffline) {
                            "PDF Available After Sync"
                        } else {
                            "View This PDF"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            second = {
                OutlinedButton(
                    onClick = {
                        openSubmissionHistory()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "View Submission History",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )

        OutlinedButton(
            onClick = onBackToForms,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to Home")
        }
    }
}

@Composable
private fun ReceiptHeader(
    isSavedOffline: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier.size(60.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f)
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isSavedOffline) "!" else "✓",
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (isSavedOffline) {
                        "Saved on This Tablet"
                    } else {
                        "Submission Successful"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = if (isSavedOffline) {
                        "The backend was unavailable, so this submission was saved locally for later sync."
                    } else {
                        "The form was submitted to the backend. You can now preview the generated PDF record."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.86f)
                )
            }
        }
    }
}
