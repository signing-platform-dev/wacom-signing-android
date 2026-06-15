@file:OptIn(kotlinx.serialization.InternalSerializationApi::class)

package com.steven.dynamicformdemo.data

import kotlinx.serialization.Serializable

@Serializable
data class UpdateSigningJobStatusRequest(
    val status: String,
    val signedFileName: String? = null,
    val failureReason: String? = null
)