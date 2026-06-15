@file:OptIn(kotlinx.serialization.InternalSerializationApi::class)

package com.steven.dynamicformdemo.data

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val token: String,
    val username: String,
    val displayName: String,
    val role: String,
    val permissions: List<String> = emptyList()
)