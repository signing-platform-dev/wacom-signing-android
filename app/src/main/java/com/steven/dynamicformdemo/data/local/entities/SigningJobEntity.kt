package com.steven.dynamicformdemo.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "signing_jobs")
data class SigningJobEntity(
    @PrimaryKey
    val jobId: String,
    val externalReference: String?,
    val formId: String,
    val title: String,
    val customerName: String?,
    val status: String,
    val originalFileName: String?,
    val signedFileName: String?,
    val failureReason: String?,
    val createdAtUtc: String,
    val updatedAtUtc: String,
    val pickedUpAtUtc: String?,
    val completedAtUtc: String?,
    val dueAtUtc: String?,
    val lastUpdatedUtc: String
)