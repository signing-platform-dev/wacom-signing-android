package com.steven.dynamicformdemo.data

object RealFormRepository {

    private val apiService = RetrofitInstance.api

    suspend fun getForms(): List<FormListItem> {
        return apiService.getForms()
    }

    suspend fun getForm(formId: String): FormDefinition {
        return apiService.getForm(formId)
    }

    suspend fun submitForm(submission: FormSubmission): SubmissionResponse {
        return apiService.submitForm(submission)
    }
}