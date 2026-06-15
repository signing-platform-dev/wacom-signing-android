package com.steven.dynamicformdemo.presentation.preview

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import com.steven.dynamicformdemo.wacom.WacomSignatureCapture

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

private val CalmErrorSoft = Color(0xFFFCF2F1)
private val CalmErrorText = Color(0xFF7F1D1D)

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
    val answeredCount = form.fields.count { field ->
        !submission.answers[field.id].isNullOrBlank()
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
            onClick = onBackToEdit,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Back to Edit",
                color = CalmPrimaryDark,
                fontWeight = FontWeight.Bold
            )
        }

        PreviewHeader(
            form = form,
            answeredCount = answeredCount,
            totalFieldCount = form.fields.size
        )

        Text(
            text = "Review each answer carefully before final submission.",
            style = MaterialTheme.typography.bodyMedium,
            color = CalmSecondaryText
        )

        HorizontalDivider(
            color = CalmCardBorder
        )

        form.fields.forEach { field ->
            val rawAnswer = submission.answers[field.id].orEmpty()
            val displayAnswer = getPreviewDisplayAnswer(
                field = field,
                rawAnswer = rawAnswer
            )

            PreviewAnswerCard(
                field = field,
                answer = displayAnswer,
                rawAnswer = rawAnswer,
                hasAnswer = rawAnswer.isNotBlank()
            )
        }

        if (errorMessage != null) {
            ErrorCard(message = errorMessage)
        }

        FinalConfirmationCard(
            isSubmitting = isSubmitting,
            onBackToForms = onBackToForms,
            onConfirmSubmit = onConfirmSubmit
        )
    }
}

@Composable
private fun PreviewHeader(
    form: FormDefinition,
    answeredCount: Int,
    totalFieldCount: Int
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
                    Text("Review Mode")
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
                text = "Review Form",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Black
            )

            Text(
                text = form.title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.9f),
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeaderMetric(
                    label = "Answers",
                    value = "$answeredCount/$totalFieldCount",
                    modifier = Modifier.weight(1f)
                )

                HeaderMetric(
                    label = "Version",
                    value = form.version.toString(),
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
        shape = RoundedCornerShape(18.dp),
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
fun PreviewAnswerCard(
    field: FormField,
    answer: String,
    rawAnswer: String,
    hasAnswer: Boolean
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            color = CalmPrimarySoft,
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = field.label.take(1).uppercase(),
                        color = CalmPrimaryDark,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = field.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = CalmMainText,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "Type: ${field.type}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CalmSecondaryText
                    )
                }

                AssistChip(
                    onClick = {},
                    label = {
                        Text(if (hasAnswer) "Done" else "Empty")
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (hasAnswer) {
                            CalmSuccessSoft
                        } else {
                            CalmSoftGray
                        },
                        labelColor = if (hasAnswer) {
                            CalmSuccessText
                        } else {
                            CalmSecondaryText
                        }
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (hasAnswer) {
                            CalmSuccessText.copy(alpha = 0.16f)
                        } else {
                            CalmCardBorder
                        }
                    )
                )
            }

            HorizontalDivider(
                color = CalmCardBorder
            )

            if (field.type == "signature" && isWacomSignatureAnswer(rawAnswer)) {
                SignaturePreviewNotice(
                    imageBase64 = WacomSignatureCapture.extractVisibleSignaturePngBase64(rawAnswer)
                )
            } else {
                Text(
                    text = answer,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (hasAnswer) {
                        CalmMainText
                    } else {
                        CalmMutedText
                    },
                    fontWeight = if (hasAnswer) {
                        FontWeight.SemiBold
                    } else {
                        FontWeight.Normal
                    }
                )
            }
        }
    }
}

@Composable
private fun SignaturePreviewNotice(
    imageBase64: String?
) {
    val imageBitmap = remember(imageBase64) {
        decodePngBase64ToImageBitmap(imageBase64)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CalmPrimarySoft,
        border = BorderStroke(
            width = 1.dp,
            color = CalmPrimary.copy(alpha = 0.22f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (imageBitmap != null) {
                    "Wacom signature captured with visible image"
                } else {
                    "Wacom signature captured securely"
                },
                color = CalmPrimaryDark,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Black
            )

            if (imageBitmap != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(
                        width = 1.dp,
                        color = CalmCardBorder
                    )
                ) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = "Captured signature",
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(
                                min = 90.dp,
                                max = 180.dp
                            )
                            .padding(14.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            } else {
                Text(
                    text = "The secure Wacom signature data is stored. The visible PNG image was not generated yet.",
                    color = CalmSecondaryText,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Final confirmation",
                style = MaterialTheme.typography.titleMedium,
                color = CalmMainText,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "After confirmation, the form will be submitted to the backend and a PDF record can be generated.",
                style = MaterialTheme.typography.bodyMedium,
                color = CalmSecondaryText
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onBackToForms,
                    modifier = Modifier.weight(1f),
                    enabled = !isSubmitting
                ) {
                    Text(
                        text = "Cancel",
                        color = CalmPrimaryDark,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onConfirmSubmit,
                    modifier = Modifier.weight(1f),
                    enabled = !isSubmitting
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Text(
                            text = "Submit",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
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
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Submission problem",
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

fun getPreviewDisplayAnswer(
    field: FormField,
    rawAnswer: String
): String {
    if (rawAnswer.isBlank()) {
        return "No answer"
    }

    if (field.type == "signature") {
        return WacomSignatureCapture.getSignatureDisplayText(rawAnswer)
    }

    return rawAnswer
}

private fun isWacomSignatureAnswer(
    rawAnswer: String
): Boolean {
    return rawAnswer.startsWith(WacomSignatureCapture.SIGNATURE_PREFIX) ||
            rawAnswer.startsWith(WacomSignatureCapture.SIGNATURE_JSON_PREFIX)
}

private fun decodePngBase64ToImageBitmap(
    imageBase64: String?
): ImageBitmap? {
    if (imageBase64.isNullOrBlank()) {
        return null
    }

    return try {
        val bytes = Base64.decode(
            imageBase64,
            Base64.DEFAULT
        )

        BitmapFactory
            .decodeByteArray(
                bytes,
                0,
                bytes.size
            )
            ?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}