@file:OptIn(kotlinx.serialization.InternalSerializationApi::class)

package com.steven.dynamicformdemo.data

import kotlinx.serialization.Serializable

@Serializable
data class FormListItem(
    val id: Int = 0,
    val formId: String,
    val title: String,
    val version: Int,
    val isActive: Boolean = true,
    val createdAtUtc: String = ""
)