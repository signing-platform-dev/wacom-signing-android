package com.steven.dynamicformdemo.presentation.drafts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.steven.dynamicformdemo.data.DraftRepository
import com.steven.dynamicformdemo.data.FormDefinition
import com.steven.dynamicformdemo.data.FormDraftListItem
import com.steven.dynamicformdemo.data.FormSubmission
import com.steven.dynamicformdemo.data.RealFormRepository
import com.steven.dynamicformdemo.data.SubmissionResponse
import com.steven.dynamicformdemo.data.UpdateSigningJobStatusRequest
import com.steven.dynamicformdemo.presentation.common.ErrorScreen
import com.steven.dynamicformdemo.presentation.common.LoadingScreen
import com.steven.dynamicformdemo.ui.DynamicFormScreen

private data class DraftFormRouteState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val form: FormDefinition? = null,
    val draft: FormDraftListItem? = null,
    val answers: Map<String, String> = emptyMap()
)

@Composable
fun DraftFormRoute(
    draftId: String,
    onFinished: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var state by remember {
        mutableStateOf(DraftFormRouteState())
    }

    LaunchedEffect(draftId) {
        try {
            state = DraftFormRouteState(
                isLoading = true
            )

            DraftRepository.initialize(context.applicationContext)

            val draft = DraftRepository.getDraftById(draftId)
            val answers = DraftRepository.getDraftAnswers(draftId)
            val form = RealFormRepository.getForm(draft.formId)

            if (
                draft.sourceType.equals("SigningJob", ignoreCase = true) &&
                !draft.jobId.isNullOrBlank()
            ) {
                runCatching {
                    RealFormRepository.updateSigningJobStatus(
                        jobId = draft.jobId,
                        request = UpdateSigningJobStatusRequest(
                            status = "InProgress"
                        )
                    )
                }
            }

            state = DraftFormRouteState(
                isLoading = false,
                form = form,
                draft = draft,
                answers = answers
            )
        } catch (ex: Exception) {
            state = DraftFormRouteState(
                isLoading = false,
                errorMessage = ex.message ?: "Could not open draft."
            )
        }
    }

    when {
        state.isLoading -> {
            LoadingScreen()
        }

        state.errorMessage != null -> {
            ErrorScreen(
                message = state.errorMessage ?: "Could not open draft."
            )
        }

        state.form != null && state.draft != null -> {
            val form = state.form ?: return
            val draft = state.draft ?: return

            DynamicFormScreen(
                form = form,
                initialAnswers = state.answers,
                existingDraftId = draft.draftId,
                draftJobId = draft.jobId,
                draftSourceType = draft.sourceType,
                onSubmit = { submission ->
                    submitDraftForm(
                        draft = draft,
                        submission = submission
                    )
                },
                onFinished = onFinished,
                onBack = onBack
            )
        }

        else -> {
            ErrorScreen(
                message = "Draft could not be loaded."
            )
        }
    }
}

private suspend fun submitDraftForm(
    draft: FormDraftListItem,
    submission: FormSubmission
): SubmissionResponse {
    try {
        val response = RealFormRepository.submitForm(submission)

        if (
            draft.sourceType.equals("SigningJob", ignoreCase = true) &&
            !draft.jobId.isNullOrBlank()
        ) {
            RealFormRepository.updateSigningJobStatus(
                jobId = draft.jobId,
                request = UpdateSigningJobStatusRequest(
                    status = "Completed",
                    signedFileName = "submission-${response.submissionId}.pdf"
                )
            )
        }

        return response
    } catch (ex: Exception) {
        if (
            draft.sourceType.equals("SigningJob", ignoreCase = true) &&
            !draft.jobId.isNullOrBlank()
        ) {
            runCatching {
                RealFormRepository.updateSigningJobStatus(
                    jobId = draft.jobId,
                    request = UpdateSigningJobStatusRequest(
                        status = "Failed",
                        failureReason = ex.message ?: "Submission failed."
                    )
                )
            }
        }

        throw ex
    }
}