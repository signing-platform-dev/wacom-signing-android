@file:OptIn(kotlinx.serialization.InternalSerializationApi::class)
package com.steven.dynamicformdemo.data
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val username: String,
    val password: String,
    val tenantSlug: String
)
