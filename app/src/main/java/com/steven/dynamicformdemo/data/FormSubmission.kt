@file:OptIn(kotlinx.serialization.InternalSerializationApi::class)
package com.steven.dynamicformdemo.data

import java.util.UUID
import kotlinx.serialization.Serializable

@Serializable
data class FormSubmission(
    val formId: String,
    val formVersion: Int,
    val answers: Map<String, String>,
    val jobId: String? = null,
    /*
        Generated when the logical submission object is created, before the
        first network attempt. If the server commits but the response is lost,
        the offline queue keeps this same UUID so Cloud can return the original
        result rather than creating a duplicate.
    */
    val clientSubmissionId: String = UUID.randomUUID().toString()
)
