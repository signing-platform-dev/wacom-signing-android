@file:OptIn(kotlinx.serialization.InternalSerializationApi::class)

package com.steven.dynamicformdemo.data

import kotlinx.serialization.Serializable

@Serializable
data class FormSubmissionListItem(
    val id: Int,
    val submissionId: String,
    val formId: String,
    val formVersion: Int,
    val answersJson: String = "",
    val signerName: String? = null,
    val submittedAtUtc: String
)