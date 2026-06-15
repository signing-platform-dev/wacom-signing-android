@file:OptIn(kotlinx.serialization.InternalSerializationApi::class)

package com.steven.dynamicformdemo.data

import kotlinx.serialization.Serializable

@Serializable
data class SigningJobDetails(
    val jobId: String,
    val externalReference: String? = null,
    val formId: String,
    val title: String,
    val customerName: String? = null,
    val status: String,
    val originalFileName: String? = null,
    val signedFileName: String? = null,
    val failureReason: String? = null,
    val createdAtUtc: String,
    val updatedAtUtc: String,
    val pickedUpAtUtc: String? = null,
    val completedAtUtc: String? = null
)