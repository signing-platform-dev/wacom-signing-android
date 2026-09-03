@file:OptIn(kotlinx.serialization.InternalSerializationApi::class)
package com.steven.dynamicformdemo.data

import kotlinx.serialization.Serializable

@Serializable
data class FormDefinition(
    val formId: String,
    val title: String,
    val version: Int,
    val fields: List<FormField>
)

@Serializable
data class FormField(
    val id: String,
    val label: String,
    val type: String,
    val required: Boolean,
    val options: List<String> = emptyList(),
    val prefillSource: String? = null
)
