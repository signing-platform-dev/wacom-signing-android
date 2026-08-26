package com.steven.dynamicformdemo.presentation.dynamicform

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.steven.dynamicformdemo.data.FormSubmission
import com.steven.dynamicformdemo.data.RealFormRepository
import com.steven.dynamicformdemo.data.SigningEvidenceAssertionBuilder
import com.steven.dynamicformdemo.data.SubmissionResponse
import kotlinx.coroutines.launch

class DynamicFormViewModel : ViewModel() {

    var uiState by mutableStateOf(DynamicFormUiState())
        private set

    private var loadedFormId: String? = null

    fun loadForm(formId: String) {
        if (loadedFormId == formId && uiState.form != null) {
            return
        }

        loadedFormId = formId

        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                val form = RealFormRepository.getForm(formId)

                uiState = uiState.copy(
                    form = form,
                    isLoading = false,
                    errorMessage = null
                )
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = "Could not load this form: ${e.message}"
                )
            }
        }
    }

    suspend fun submitForm(submission: FormSubmission): SubmissionResponse {
        uiState = uiState.copy(
            isSubmitting = true,
            errorMessage = null
        )

        return try {
            // Derive only reproducible Wacom hashes before the first network
            // attempt. If the repository saves offline, this same evidence
            // object is persisted and replayed rather than regenerated later.
            val submissionWithEvidence =
                SigningEvidenceAssertionBuilder.attachIfAbsent(submission)
            val response = RealFormRepository.submitForm(submissionWithEvidence)

            uiState = uiState.copy(
                isSubmitting = false,
                errorMessage = null
            )

            response
        } catch (e: Exception) {
            uiState = uiState.copy(
                isSubmitting = false,
                errorMessage = "Could not submit this form. Please try again."
            )

            throw e
        }
    }
}
