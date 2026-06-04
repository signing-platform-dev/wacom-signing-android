package com.steven.dynamicformdemo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.data.FormDefinition
import com.steven.dynamicformdemo.data.FormField
import com.steven.dynamicformdemo.data.FormSubmission
import com.steven.dynamicformdemo.data.SubmissionResponse
import com.steven.dynamicformdemo.presentation.preview.FormPreviewScreen
import com.steven.dynamicformdemo.presentation.success.SubmissionSuccessScreen
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

@Composable
fun DynamicFormScreen(
    form: FormDefinition,
    onSubmit: suspend (FormSubmission) -> SubmissionResponse,
    onFinished: () -> Unit
) {
    var answers by rememberSaveable {
        mutableStateOf<Map<String, String>>(emptyMap())
    }

    var errors by rememberSaveable {
        mutableStateOf<Map<String, String>>(emptyMap())
    }

    val coroutineScope = rememberCoroutineScope()

    var pendingSubmission by remember {
        mutableStateOf<FormSubmission?>(null)
    }

    var successResponse by remember {
        mutableStateOf<SubmissionResponse?>(null)
    }

    var isSubmitting by rememberSaveable {
        mutableStateOf(false)
    }

    var submitError by rememberSaveable {
        mutableStateOf("")
    }

    val finalSuccessResponse = successResponse

    if (finalSuccessResponse != null) {
        SubmissionSuccessScreen(
            response = finalSuccessResponse,
            onBackToForms = onFinished
        )

        return
    }

    val submissionToPreview = pendingSubmission

    if (submissionToPreview != null) {
        FormPreviewScreen(
            form = form,
            submission = submissionToPreview,
            isSubmitting = isSubmitting,
            errorMessage = if (submitError.isBlank()) null else submitError,
            onBackToEdit = {
                pendingSubmission = null
                submitError = ""
            },
            onConfirmSubmit = {
                coroutineScope.launch {
                    try {
                        isSubmitting = true
                        submitError = ""

                        val response = onSubmit(submissionToPreview)

                        successResponse = response
                        pendingSubmission = null
                    } catch (e: Exception) {
                        submitError = "Submission failed. Please try again."
                    } finally {
                        isSubmitting = false
                    }
                }
            }
        )

        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = form.title,
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Form ID: ${form.formId} | Version: ${form.version}",
            style = MaterialTheme.typography.bodySmall
        )

        form.fields.forEach { field ->
            RenderField(
                field = field,
                value = answers[field.id] ?: "",
                error = errors[field.id],
                onValueChange = { newValue ->
                    answers = answers + (field.id to newValue)
                    errors = errors - field.id
                    submitError = ""
                }
            )
        }

        Button(
            onClick = {
                val validationErrors = validateForm(
                    form = form,
                    answers = answers
                )

                errors = validationErrors
                submitError = ""

                if (validationErrors.isEmpty()) {
                    val submission = FormSubmission(
                        formId = form.formId,
                        formVersion = form.version,
                        answers = answers
                    )

                    pendingSubmission = submission
                }
            },
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Review")
        }

        if (submitError.isNotBlank()) {
            Text(
                text = submitError,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun RenderField(
    field: FormField,
    value: String,
    error: String?,
    onValueChange: (String) -> Unit
) {
    when (field.type) {
        "text" -> {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = {
                    Text(if (field.required) "${field.label} *" else field.label)
                },
                isError = error != null,
                supportingText = {
                    if (error != null) Text(error)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        "number" -> {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = {
                    Text(if (field.required) "${field.label} *" else field.label)
                },
                isError = error != null,
                supportingText = {
                    if (error != null) Text(error)
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        "date" -> {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = {
                    Text(
                        if (field.required) "${field.label} *"
                        else "${field.label} (YYYY-MM-DD)"
                    )
                },
                isError = error != null,
                supportingText = {
                    if (error != null) Text(error)
                    else Text("Use format: YYYY-MM-DD")
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        "multiline" -> {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = {
                    Text(if (field.required) "${field.label} *" else field.label)
                },
                isError = error != null,
                supportingText = {
                    if (error != null) Text(error)
                },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }

        "select" -> {
            SimpleSelectField(
                field = field,
                selectedValue = value,
                error = error,
                onValueSelected = onValueChange
            )
        }

        "signature" -> {
            Button(
                onClick = {
                    onValueChange("SIGNATURE_CAPTURED_PLACEHOLDER")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Capture ${field.label}")
            }

            if (value.isNotBlank()) {
                Text("Signature status: $value")
            }

            if (error != null) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        else -> {
            Text("Unsupported field type: ${field.type}")
        }
    }
}

@Composable
fun SimpleSelectField(
    field: FormField,
    selectedValue: String,
    error: String?,
    onValueSelected: (String) -> Unit
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    Column {
        Text(
            text = if (field.required) "${field.label} *" else field.label,
            style = MaterialTheme.typography.bodyMedium
        )

        Button(
            onClick = {
                expanded = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (selectedValue.isBlank()) "Choose option" else selectedValue)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            field.options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(option)
                    },
                    onClick = {
                        onValueSelected(option)
                        expanded = false
                    }
                )
            }
        }

        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

fun validateForm(
    form: FormDefinition,
    answers: Map<String, String>
): Map<String, String> {
    val errors = mutableMapOf<String, String>()

    form.fields.forEach { field ->
        val answer = answers[field.id]?.trim()

        if (field.required && answer.isNullOrBlank()) {
            errors[field.id] = "${field.label} is required"
            return@forEach
        }

        if (!answer.isNullOrBlank()) {
            when (field.type) {
                "number" -> {
                    if (!answer.all { it.isDigit() }) {
                        errors[field.id] = "${field.label} must contain only numbers"
                    }
                }

                "date" -> {
                    if (!isValidDate(answer)) {
                        errors[field.id] =
                            "${field.label} must be a valid date in YYYY-MM-DD format"
                    }
                }
            }
        }
    }

    return errors
}

fun isValidDate(value: String): Boolean {
    return try {
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        LocalDate.parse(value, formatter)
        true
    } catch (ex: DateTimeParseException) {
        false
    }
}