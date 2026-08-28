package com.steven.dynamicformdemo.presentation.preview

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.data.FormDefinition
import com.steven.dynamicformdemo.data.FormField
import com.steven.dynamicformdemo.data.FormSubmission
import com.steven.dynamicformdemo.presentation.common.SigningAdaptiveScrollableScreen
import com.steven.dynamicformdemo.presentation.common.SigningCard
import com.steven.dynamicformdemo.presentation.common.SigningHeaderCard
import com.steven.dynamicformdemo.presentation.common.SigningMetric
import com.steven.dynamicformdemo.presentation.common.SigningStatusPill
import com.steven.dynamicformdemo.presentation.common.SigningStatusTone
import com.steven.dynamicformdemo.wacom.WacomSignatureCapture

@Composable
fun FormPreviewScreen(
    form: FormDefinition,
    submission: FormSubmission,
    isSubmitting: Boolean,
    errorMessage: String?,
    onBackToEdit: () -> Unit,
    onBackToForms: () -> Unit,
    onConfirmSubmit: () -> Unit
) {
    val answeredCount = form.fields.count { !submission.answers[it.id].isNullOrBlank() }

    SigningAdaptiveScrollableScreen(
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedButton(
            onClick = onBackToEdit,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to Edit", fontWeight = FontWeight.Bold)
        }

        SigningHeaderCard(
            label = "Review Mode",
            title = "Review Form",
            subtitle = form.title,
            metrics = listOf(
                SigningMetric("Answers", "$answeredCount/${form.fields.size}"),
                SigningMetric("Version", form.version.toString())
            )
        )

        Text(
            text = "Review each answer carefully before final submission.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        form.fields.forEach { field ->
            val rawAnswer = submission.answers[field.id].orEmpty()
            PreviewAnswerCard(
                field = field,
                answer = getPreviewDisplayAnswer(field, rawAnswer),
                rawAnswer = rawAnswer,
                hasAnswer = rawAnswer.isNotBlank()
            )
        }

        errorMessage?.let { ErrorCard(it) }

        FinalConfirmationCard(
            isSubmitting = isSubmitting,
            onBackToForms = onBackToForms,
            onConfirmSubmit = onConfirmSubmit
        )
    }
}

@Composable
fun PreviewAnswerCard(
    field: FormField,
    answer: String,
    rawAnswer: String,
    hasAnswer: Boolean
) {
    SigningCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = field.label.take(1).uppercase(),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Black
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = field.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Type: ${field.type}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SigningStatusPill(
                text = if (hasAnswer) "Done" else "Empty",
                tone = if (hasAnswer) SigningStatusTone.Success else SigningStatusTone.Neutral,
                compact = true
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        if (field.type == "signature" && isWacomSignatureAnswer(rawAnswer)) {
            SignaturePreviewNotice(
                imageBase64 = WacomSignatureCapture.extractVisibleSignaturePngBase64(rawAnswer)
            )
        } else {
            Text(
                text = answer,
                style = MaterialTheme.typography.bodyLarge,
                color = if (hasAnswer) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                fontWeight = if (hasAnswer) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun SignaturePreviewNotice(imageBase64: String?) {
    val imageBitmap = remember(imageBase64) { decodePngBase64ToImageBitmap(imageBase64) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (imageBitmap != null) "Signature captured with preview" else "Signature captured",
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Black
            )

            if (imageBitmap != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = "Captured signature",
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 90.dp, max = 180.dp)
                            .padding(12.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            } else {
                Text(
                    text = "Signature data was captured. A visible preview is not available on this screen.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun FinalConfirmationCard(
    isSubmitting: Boolean,
    onBackToForms: () -> Unit,
    onConfirmSubmit: () -> Unit
) {
    SigningCard {
        Text(
            text = "Final confirmation",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Black
        )
        Text(
            text = "After confirmation, the app will submit this form to the backend. If the backend is unavailable, it may be saved on this tablet for later sync.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onBackToForms,
                modifier = Modifier.weight(1f),
                enabled = !isSubmitting
            ) { Text("Cancel") }

            Button(
                onClick = onConfirmSubmit,
                modifier = Modifier.weight(1f),
                enabled = !isSubmitting
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text("Submitting...", modifier = Modifier.padding(start = 8.dp))
                } else {
                    Text("Submit", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ErrorCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.22f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                "Submission problem",
                color = MaterialTheme.colorScheme.onErrorContainer,
                fontWeight = FontWeight.Bold
            )
            Text(message, color = MaterialTheme.colorScheme.onErrorContainer)
        }
    }
}

fun getPreviewDisplayAnswer(field: FormField, rawAnswer: String): String {
    if (rawAnswer.isBlank()) return "No answer"
    if (field.type == "signature") return WacomSignatureCapture.getSignatureDisplayText(rawAnswer)
    return rawAnswer
}

private fun isWacomSignatureAnswer(rawAnswer: String): Boolean {
    return rawAnswer.startsWith(WacomSignatureCapture.SIGNATURE_PREFIX) ||
        rawAnswer.startsWith(WacomSignatureCapture.SIGNATURE_JSON_PREFIX)
}

private fun decodePngBase64ToImageBitmap(imageBase64: String?): ImageBitmap? {
    if (imageBase64.isNullOrBlank()) return null

    return try {
        val bytes = Base64.decode(imageBase64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}
