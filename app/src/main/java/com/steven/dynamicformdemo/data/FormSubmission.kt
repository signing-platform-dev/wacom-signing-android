@file:OptIn(kotlinx.serialization.InternalSerializationApi::class)
package com.steven.dynamicformdemo.data

import com.steven.dynamicformdemo.evidence.ClientSubmissionEvidence
import kotlinx.serialization.Serializable

@Serializable
data class FormSubmission(
    val formId: String,
    val formVersion: Int,
    val answers: Map<String, String>,
    val jobId: String? = null,
    val clientEvidence: ClientSubmissionEvidence? = null
)
