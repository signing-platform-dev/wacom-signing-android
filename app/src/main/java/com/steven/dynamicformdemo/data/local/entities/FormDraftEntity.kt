package com.steven.dynamicformdemo.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "form_drafts",
    indices = [
        Index(value = ["formId"]),
        Index(value = ["updatedAtUtc"])
    ]
)
data class FormDraftEntity(
    @PrimaryKey
    val draftId: String,
    val formId: String,
    val formTitle: String,
    val formVersion: Int,
    val jobId: String?,
    val sourceType: String,
    val answersJson: String,
    val createdAtUtc: String,
    val updatedAtUtc: String
)