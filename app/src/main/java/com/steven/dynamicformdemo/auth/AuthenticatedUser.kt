package com.steven.dynamicformdemo.auth

data class AuthenticatedUser(
    val username: String,
    val displayName: String,
    val role: String
)