@file:OptIn(kotlinx.serialization.InternalSerializationApi::class)

package com.steven.dynamicformdemo.data

import kotlinx.serialization.Serializable

@Serializable
data class SigningJobListItem(
    val jobId: String,
    val externalReference: String? = null,
    val formId: String,
    val title: String,
    val customerName: String? = null,
    val status: String,
    val createdAtUtc: String,
    val updatedAtUtc: String
)