package com.steven.dynamicformdemo.data

import kotlinx.serialization.Serializable

@Serializable
data class SubmissionResponse(
    val submissionId: String,
    val status: String,
    val message: String
)