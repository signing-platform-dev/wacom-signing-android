package com.steven.dynamicformdemo.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "form_definitions",
    primaryKeys = ["formId", "version"]
)
data class FormDefinitionEntity(
    val formId: String,
    val title: String,
    val version: Int,
    val fieldsJson: String,
    val isActive: Boolean,
    val createdAtUtc: String,
    val lastUpdatedUtc: String
)