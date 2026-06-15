package com.steven.dynamicformdemo.data

data class FormDraftListItem(
    val draftId: String,
    val formId: String,
    val formTitle: String,
    val formVersion: Int,
    val jobId: String?,
    val sourceType: String,
    val answerCount: Int,
    val createdAtUtc: String,
    val updatedAtUtc: String
)