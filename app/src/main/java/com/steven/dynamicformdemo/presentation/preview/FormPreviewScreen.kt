package com.steven.dynamicformdemo.presentation.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.data.FormDefinition
import com.steven.dynamicformdemo.data.FormSubmission

@Composable
fun FormPreviewScreen(
    form: FormDefinition,
    submission: FormSubmission,
    isSubmitting: Boolean,
    errorMessage: String?,
    onBackToEdit: () -> Unit,
    onConfirmSubmit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Review Form",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = form.title,
            style = MaterialTheme.typography.titleMedium
        )

        form.fields.forEach { field ->
            val rawAnswer = submission.answers[field.id].orEmpty()

            val displayAnswer = when {
                field.type == "signature" && rawAnswer.isNotBlank() -> {
                    "Signature captured"
                }

                rawAnswer.isBlank() -> {
                    "No answer"
                }

                else -> {
                    rawAnswer
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = field.label,
                        style = MaterialTheme.typography.titleSmall
                    )

                    Text(
                        text = displayAnswer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onBackToEdit,
                modifier = Modifier.weight(1f),
                enabled = !isSubmitting
            ) {
                Text("Back")
            }

            Button(
                onClick = onConfirmSubmit,
                modifier = Modifier.weight(1f),
                enabled = !isSubmitting
            ) {
                Text(
                    if (isSubmitting) "Submitting..." else "Confirm Submit"
                )
            }
        }
    }
}