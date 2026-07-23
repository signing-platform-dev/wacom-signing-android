package com.steven.dynamicformdemo.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.data.DraftRepository
import com.steven.dynamicformdemo.data.FormDefinition
import com.steven.dynamicformdemo.data.FormField
import com.steven.dynamicformdemo.data.FormSubmission
import com.steven.dynamicformdemo.data.SubmissionResponse
import com.steven.dynamicformdemo.presentation.preview.FormPreviewScreen
import com.steven.dynamicformdemo.presentation.success.SubmissionSuccessScreen
import com.steven.dynamicformdemo.wacom.WacomSignatureCapture
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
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

private val CalmWarningSoft = Color(0xFFEAF2FA)
private val CalmWarningText = Color(0xFF243B63)

private val CalmErrorSoft = Color(0xFFFCF2F1)
private val CalmErrorText = Color(0xFF7F1D1D)

/*
    All the Cards on this screen use a hardcoded white background (CalmCardBackground)
    regardless of light/dark system theme. But OutlinedTextField's default text/label
    colors come from MaterialTheme.colorScheme, which DOES flip for dark mode — meaning
    on a device in system dark mode, typed text becomes near-white on a white card
    (unreadable/washed out). This pins the field colors explicitly so they always look
    right against our hardcoded white cards, independent of system theme.
*/
@Composable
private fun signingTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = CalmMainText,
    unfocusedTextColor = CalmMainText,
    disabledTextColor = CalmMutedText,
    focusedBorderColor = CalmPrimary,
    unfocusedBorderColor = CalmCardBorder,
    focusedLabelColor = CalmPrimaryDark,
    unfocusedLabelColor = CalmSecondaryText,
    cursorColor = CalmPrimaryDark
)

@Composable
fun DynamicFormScreen(
    form: FormDefinition,
    onSubmit: suspend (FormSubmission) -> SubmissionResponse,
    onFinished: () -> Unit,
    onBack: () -> Unit,
    initialAnswers: Map<String, String> = emptyMap(),
    existingDraftId: String? = null,
    draftJobId: String? = null,
    draftSourceType: String = "Form"
) {
    val context = LocalContext.current

    var answers by rememberSaveable(
        form.formId,
        form.version,
        existingDraftId
    ) {
        mutableStateOf(initialAnswers)
    }

    var lastSavedAnswers by rememberSaveable(
        form.formId,
        form.version,
        existingDraftId
    ) {
        mutableStateOf(cleanAnswerMap(initialAnswers))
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

    var isSavingDraft by rememberSaveable {
        mutableStateOf(false)
    }

    var submitError by rememberSaveable {
        mutableStateOf("")
    }

    var draftMessage by rememberSaveable(
        existingDraftId
    ) {
        mutableStateOf(
            if (existingDraftId.isNullOrBlank()) {
                ""
            } else {
                "Draft loaded. Continue editing and save again when ready."
            }
        )
    }

    var currentDraftId by rememberSaveable(
        existingDraftId
    ) {
        mutableStateOf(existingDraftId)
    }

    var activeSignatureFieldId by remember {
        mutableStateOf<String?>(null)
    }

    var showLeaveWarning by rememberSaveable {
        mutableStateOf(false)
    }

    val cleanedCurrentAnswers = cleanAnswerMap(answers)

    val answeredCount = form.fields.count { field ->
        !answers[field.id].isNullOrBlank()
    }

    val hasAnyAnswer = answers.any { entry ->
        entry.value.isNotBlank()
    }

    val hasUnsavedChanges = cleanedCurrentAnswers != lastSavedAnswers

    fun requestLeaveForm() {
        if (hasUnsavedChanges && !isSubmitting && !isSavingDraft) {
            showLeaveWarning = true
        } else {
            onBack()
        }
    }

    fun saveDraftNow(
        afterSaved: (() -> Unit)? = null
    ) {
        if (!hasAnyAnswer) {
            draftMessage = ""
            submitError = "Enter at least one answer before saving a draft."
            return
        }

        coroutineScope.launch {
            try {
                isSavingDraft = true
                submitError = ""
                draftMessage = ""

                DraftRepository.initialize(context.applicationContext)

                val cleanedAnswers = cleanAnswerMap(answers)

                val savedDraftId = DraftRepository.saveDraft(
                    form = form,
                    answers = cleanedAnswers,
                    existingDraftId = currentDraftId,
                    jobId = draftJobId,
                    sourceType = draftSourceType
                )

                currentDraftId = savedDraftId
                lastSavedAnswers = cleanedAnswers
                draftMessage = "Draft saved. You can find it from the Drafts screen."

                afterSaved?.invoke()
            } catch (e: Exception) {
                submitError = e.message ?: "Could not save draft."
            } finally {
                isSavingDraft = false
            }
        }
    }

    val signatureCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val fieldId = activeSignatureFieldId
        activeSignatureFieldId = null

        val captureResult = WacomSignatureCapture.readCaptureResult(result, context)

        if (fieldId != null && captureResult.signatureAnswer != null) {
            answers = answers + (fieldId to captureResult.signatureAnswer)
            errors = errors - fieldId
            submitError = ""
            draftMessage = ""

            // --- TEMPORARY DEBUG: view the raw rendered PNG directly ---
            val imgBase64 = WacomSignatureCapture.extractVisibleSignaturePngBase64(captureResult.signatureAnswer)
            if (imgBase64 != null) {
                val bytes = android.util.Base64.decode(imgBase64, android.util.Base64.NO_WRAP)
                val debugFile = java.io.File(context.getExternalFilesDir(null), "signature_debug.png")
                debugFile.writeBytes(bytes)
                android.util.Log.d("SigDebug", "Saved ${bytes.size} bytes to ${debugFile.absolutePath}")
            } else {
                android.util.Log.d("SigDebug", "imageBase64 was null — render produced nothing")
            }
            // --- END TEMPORARY DEBUG ---
        }
    }

    fun launchWacomSignatureCapture(fieldId: String) {
        try {
            val activity = WacomSignatureCapture.findActivity(context)

            if (activity == null) {
                submitError = "Could not open signature capture from this screen."
                return
            }

            if (!WacomSignatureCapture.isConfigured()) {
                submitError = "Wacom license is missing. Add it to local.properties."
                return
            }

            val signerName = resolveSignerName(answers)
            val reason = "Signing ${form.title}"

            activeSignatureFieldId = fieldId

            val intent = WacomSignatureCapture.createCaptureIntent(
                activity = activity,
                who = signerName,
                why = reason
            )

            signatureCaptureLauncher.launch(intent)
        } catch (e: Exception) {
            activeSignatureFieldId = null
            submitError = e.message ?: "Could not start Wacom signature capture."
        }
    }

    if (showLeaveWarning) {
        UnsavedAnswersDialog(
            isSavingDraft = isSavingDraft,
            onDismiss = {
                showLeaveWarning = false
            },
            onSaveDraftAndLeave = {
                saveDraftNow(
                    afterSaved = {
                        showLeaveWarning = false
                        onBack()
                    }
                )
            },
            onLeaveWithoutSaving = {
                showLeaveWarning = false
                onBack()
            }
        )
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
            onBackToForms = {
                pendingSubmission = null
                requestLeaveForm()
            },
            onConfirmSubmit = {
                coroutineScope.launch {
                    try {
                        isSubmitting = true
                        submitError = ""

                        val response = onSubmit(submissionToPreview)

                        currentDraftId?.let { draftId ->
                            runCatching {
                                DraftRepository.initialize(context.applicationContext)
                                DraftRepository.deleteDraft(draftId)
                            }
                        }

                        currentDraftId = null
                        lastSavedAnswers = emptyMap()
                        successResponse = response
                        pendingSubmission = null
                    } catch (e: Exception) {
                        submitError = e.message ?: "Submission failed. Please try again."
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
            .background(CalmPageBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        OutlinedButton(
            onClick = {
                requestLeaveForm()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Back",
                color = CalmPrimaryDark,
                fontWeight = FontWeight.Bold
            )
        }

        FormHeaderCard(
            title = form.title,
            subtitle = "Form ID: ${form.formId}",
            version = form.version,
            answeredCount = answeredCount,
            totalCount = form.fields.size,
            hasUnsavedChanges = hasUnsavedChanges
        )

        form.fields.forEachIndexed { index, field ->
            FieldCard(
                index = index + 1,
                field = field
            ) {
                RenderField(
                    field = field,
                    value = answers[field.id] ?: "",
                    error = errors[field.id],
                    onValueChange = { newValue ->
                        answers = answers + (field.id to newValue)
                        errors = errors - field.id
                        submitError = ""
                        draftMessage = ""
                    },
                    onCaptureSignature = {
                        launchWacomSignatureCapture(field.id)
                    }
                )
            }
        }

        if (draftMessage.isNotBlank()) {
            DraftMessageCard(message = draftMessage)
        }

        if (submitError.isNotBlank()) {
            ErrorCard(message = submitError)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    saveDraftNow()
                },
                enabled = !isSubmitting && !isSavingDraft,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (isSavingDraft) {
                        "Saving..."
                    } else {
                        "Save Draft"
                    },
                    color = CalmPrimaryDark,
                    fontWeight = FontWeight.Bold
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
                    draftMessage = ""

                    if (validationErrors.isEmpty()) {
                        val submission = FormSubmission(
                            formId = form.formId,
                            formVersion = form.version,
                            answers = cleanAnswerMap(answers)
                        )

                        pendingSubmission = submission
                    } else {
                        submitError = "Please fix the highlighted fields before reviewing."
                    }
                },
                enabled = !isSubmitting && !isSavingDraft,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Review Answers",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun UnsavedAnswersDialog(
    isSavingDraft: Boolean,
    onDismiss: () -> Unit,
    onSaveDraftAndLeave: () -> Unit,
    onLeaveWithoutSaving: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Unsaved answers",
                color = CalmMainText,
                fontWeight = FontWeight.Black
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "You have answers that have not been saved as a draft.",
                    color = CalmMainText,
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Save a draft before leaving, or leave without saving.",
                    color = CalmSecondaryText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onSaveDraftAndLeave,
                enabled = !isSavingDraft
            ) {
                Text(
                    text = if (isSavingDraft) {
                        "Saving..."
                    } else {
                        "Save Draft"
                    },
                    color = CalmPrimaryDark,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(
                    onClick = onLeaveWithoutSaving,
                    enabled = !isSavingDraft
                ) {
                    Text(
                        text = "Leave Without Saving",
                        color = CalmErrorText,
                        fontWeight = FontWeight.Bold
                    )
                }

                TextButton(
                    onClick = onDismiss,
                    enabled = !isSavingDraft
                ) {
                    Text(
                        text = "Cancel",
                        color = CalmSecondaryText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        containerColor = CalmCardBackground,
        titleContentColor = CalmMainText,
        textContentColor = CalmMainText
    )
}

@Composable
private fun FormHeaderCard(
    title: String,
    subtitle: String,
    version: Int,
    answeredCount: Int,
    totalCount: Int,
    hasUnsavedChanges: Boolean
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
                    Text(
                        text = if (hasUnsavedChanges) {
                            "Unsaved Changes"
                        } else {
                            "Secure Form"
                        }
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (hasUnsavedChanges) {
                        CalmWarningSoft
                    } else {
                        Color.White.copy(alpha = 0.14f)
                    },
                    labelColor = if (hasUnsavedChanges) {
                        CalmWarningText
                    } else {
                        Color.White
                    }
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (hasUnsavedChanges) {
                        CalmWarningText.copy(alpha = 0.18f)
                    } else {
                        Color.White.copy(alpha = 0.24f)
                    }
                )
            )

            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Black
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.88f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeaderMetric(
                    label = "Answered",
                    value = "$answeredCount/$totalCount",
                    modifier = Modifier.weight(1f)
                )

                HeaderMetric(
                    label = "Version",
                    value = version.toString(),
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
        color = Color.White.copy(alpha = 0.12f)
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
fun FieldCard(
    index: Int,
    field: FormField,
    content: @Composable ColumnScope.() -> Unit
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
                        .size(44.dp)
                        .background(
                            color = CalmPrimarySoft,
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = index.toString(),
                        color = CalmPrimaryDark,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = field.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = CalmMainText,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = buildFieldMetaText(field),
                        style = MaterialTheme.typography.bodySmall,
                        color = CalmSecondaryText
                    )
                }
            }

            HorizontalDivider(
                color = CalmCardBorder
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content
            )
        }
    }
}

@Composable
fun RenderField(
    field: FormField,
    value: String,
    error: String?,
    onValueChange: (String) -> Unit,
    onCaptureSignature: (() -> Unit)? = null
) {
    when (field.type) {
        "text" -> {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = {
                    Text(
                        text = if (field.required) "${field.label} *" else field.label,
                        color = CalmSecondaryText
                    )
                },
                isError = error != null,
                supportingText = {
                    if (error != null) {
                        Text(
                            text = error,
                            color = CalmErrorText
                        )
                    }
                },
                colors = signingTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        "number" -> {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = {
                    Text(
                        text = if (field.required) "${field.label} *" else field.label,
                        color = CalmSecondaryText
                    )
                },
                isError = error != null,
                supportingText = {
                    if (error != null) {
                        Text(
                            text = error,
                            color = CalmErrorText
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                colors = signingTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        "date" -> {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = {
                    Text(
                        text = if (field.required) "${field.label} *" else field.label,
                        color = CalmSecondaryText
                    )
                },
                isError = error != null,
                supportingText = {
                    if (error != null) {
                        Text(
                            text = error,
                            color = CalmErrorText
                        )
                    } else {
                        Text(
                            text = "Use format: YYYY-MM-DD",
                            color = CalmMutedText
                        )
                    }
                },
                colors = signingTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        "multiline" -> {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = {
                    Text(
                        text = if (field.required) "${field.label} *" else field.label,
                        color = CalmSecondaryText
                    )
                },
                isError = error != null,
                supportingText = {
                    if (error != null) {
                        Text(
                            text = error,
                            color = CalmErrorText
                        )
                    }
                },
                minLines = 4,
                colors = signingTextFieldColors(),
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
            SignatureField(
                field = field,
                value = value,
                error = error,
                onCaptureSignature = onCaptureSignature
            )
        }

        else -> {
            Text(
                text = "Unsupported field type: ${field.type}",
                color = CalmErrorText
            )
        }
    }
}

@Composable
private fun SignatureField(
    field: FormField,
    value: String,
    error: String?,
    onCaptureSignature: (() -> Unit)?
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = if (field.required) "${field.label} *" else field.label,
            style = MaterialTheme.typography.titleSmall,
            color = CalmMainText,
            fontWeight = FontWeight.Bold
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = if (value.isBlank()) {
                CalmSoftGray
            } else {
                CalmPrimarySoft
            },
            border = BorderStroke(
                width = 1.dp,
                color = if (value.isBlank()) {
                    CalmCardBorder
                } else {
                    CalmPrimary.copy(alpha = 0.28f)
                }
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (value.isBlank()) {
                        "No signature captured yet."
                    } else {
                        "Wacom signature captured successfully."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (value.isBlank()) {
                        CalmSecondaryText
                    } else {
                        CalmPrimaryDark
                    },
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedButton(
                    onClick = {
                        onCaptureSignature?.invoke()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (value.isBlank()) {
                            "Capture Signature"
                        } else {
                            "Recapture Signature"
                        },
                        color = CalmPrimaryDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (error != null) {
            Text(
                text = error,
                color = CalmErrorText
            )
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

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (field.required) "${field.label} *" else field.label,
            style = MaterialTheme.typography.titleSmall,
            color = CalmMainText,
            fontWeight = FontWeight.Bold
        )

        OutlinedButton(
            onClick = {
                expanded = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (selectedValue.isBlank()) {
                    "Choose option"
                } else {
                    selectedValue
                },
                color = CalmPrimaryDark
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            containerColor = Color(0xFFFFFFFF) // menu options use hardcoded dark text below;
            // force a white background so it stays readable
            // regardless of system light/dark mode
        ) {
            field.options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            color = CalmMainText
                        )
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
                color = CalmErrorText
            )
        }
    }
}

@Composable
private fun DraftMessageCard(
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = CalmSuccessSoft
        ),
        border = BorderStroke(
            width = 1.dp,
            color = CalmSuccessText.copy(alpha = 0.16f)
        )
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(16.dp),
            color = CalmSuccessText,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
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

fun resolveSignerName(
    answers: Map<String, String>
): String {
    val possibleNameKeys = listOf(
        "fullName",
        "patientName",
        "customerName",
        "name"
    )

    possibleNameKeys.forEach { key ->
        val value = answers[key]?.trim()

        if (!value.isNullOrBlank()) {
            return value
        }
    }

    return "Signer"
}

private fun cleanAnswerMap(
    answers: Map<String, String>
): Map<String, String> {
    return answers
        .mapValues { entry ->
            entry.value.trim()
        }
        .filter { entry ->
            entry.value.isNotBlank()
        }
}

private fun buildFieldMetaText(
    field: FormField
): String {
    val requiredText = if (field.required) "Required" else "Optional"
    return "$requiredText • ${field.type}"
}