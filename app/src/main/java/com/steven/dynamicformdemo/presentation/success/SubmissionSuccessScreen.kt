package com.steven.dynamicformdemo.presentation.success

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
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
import com.steven.dynamicformdemo.presentation.common.SigningCard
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

    SigningAdaptiveScrollableScreen(
        maxContentWidth = SigningLayout.MaxLoginWidth
    ) { isExpanded ->
        ReceiptHeader(isSavedOffline = isSavedOffline)

        SigningCard {
            SigningStatusPill(
                text = if (isSavedOffline) "Saved Offline" else response.status.ifBlank { "Submitted" },
                tone = if (isSavedOffline) SigningStatusTone.Warning else SigningStatusTone.Success
            )

            Text(
                text = response.message,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            if (isSavedOffline) {
                Text(
                    text = "This record is stored on this tablet and still needs to sync before its server PDF can be opened.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = if (isSavedOffline) "Local Submission ID" else "Submission ID",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )

            SelectionContainer {
                Text(
                    text = response.submissionId,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        SigningAdaptivePair(
            isExpanded = isExpanded,
            first = {
                Button(
                    onClick = {
                        context.startActivity(
                            PdfPreviewActivity.createIntent(context, response.submissionId)
                        )
                    },
                    enabled = !isSavedOffline && response.submissionId.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isSavedOffline) "PDF Available After Sync" else "View This PDF",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            second = {
                OutlinedButton(
                    onClick = {
                        context.startActivity(SubmissionHistoryActivity.createIntent(context))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View Submission History", fontWeight = FontWeight.Bold)
                }
            }
        )

        OutlinedButton(
            onClick = onBackToForms,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to Forms")
        }
    }
}

@Composable
private fun ReceiptHeader(isSavedOffline: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(14.dp),
                color = if (isSavedOffline) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.tertiaryContainer
                }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (isSavedOffline) "!" else "✓",
                        color = if (isSavedOffline) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Text(
                text = if (isSavedOffline) "Saved on This Tablet" else "Submission Successful",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Black
            )

            Text(
                text = if (isSavedOffline) {
                    "The backend was unavailable, so this submission was saved locally for later sync."
                } else {
                    "The form was submitted to the backend. You can now preview the generated PDF record."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
