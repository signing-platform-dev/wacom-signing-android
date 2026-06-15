package com.steven.dynamicformdemo.presentation.navigation

object AppRoutes {
    const val FORM_SELECTION = "form-selection"
    const val SIGNING_JOBS = "signing-jobs"
    const val SUBMISSION_HISTORY = "submission-history"
    const val PENDING_SYNC = "pending-sync"
    const val DRAFTS = "drafts"
    const val SETTINGS = "settings"

    const val DYNAMIC_FORM = "dynamic-form/{formId}"
    const val DRAFT_FORM = "draft-form/{draftId}"
    const val SIGNING_JOB_FORM = "signing-job-form/{jobId}"

    fun dynamicForm(formId: String): String {
        return "dynamic-form/$formId"
    }

    fun draftForm(draftId: String): String {
        return "draft-form/$draftId"
    }

    fun signingJobForm(jobId: String): String {
        return "signing-job-form/$jobId"
    }
}