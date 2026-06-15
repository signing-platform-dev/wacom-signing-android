package com.steven.dynamicformdemo.data

import com.steven.dynamicformdemo.data.local.entities.SigningJobEntity
import java.time.Instant

object SigningJobLocalMapper {

    fun SigningJobEntity.toSigningJobListItem(): SigningJobListItem {
        return SigningJobListItem(
            jobId = jobId,
            externalReference = externalReference,
            formId = formId,
            title = title,
            customerName = customerName,
            status = status,
            createdAtUtc = createdAtUtc,
            updatedAtUtc = updatedAtUtc
        )
    }

    fun SigningJobEntity.toSigningJobDetails(): SigningJobDetails {
        return SigningJobDetails(
            jobId = jobId,
            externalReference = externalReference,
            formId = formId,
            title = title,
            customerName = customerName,
            status = status,
            originalFileName = originalFileName,
            signedFileName = signedFileName,
            failureReason = failureReason,
            createdAtUtc = createdAtUtc,
            updatedAtUtc = updatedAtUtc,
            pickedUpAtUtc = pickedUpAtUtc,
            completedAtUtc = completedAtUtc
        )
    }

    fun SigningJobListItem.toEntity(
        existingEntity: SigningJobEntity? = null
    ): SigningJobEntity {
        val now = Instant.now().toString()

        return SigningJobEntity(
            jobId = jobId,
            externalReference = externalReference,
            formId = formId,
            title = title,
            customerName = customerName,
            status = status,
            originalFileName = existingEntity?.originalFileName,
            signedFileName = existingEntity?.signedFileName,
            failureReason = existingEntity?.failureReason,
            createdAtUtc = createdAtUtc,
            updatedAtUtc = updatedAtUtc,
            pickedUpAtUtc = existingEntity?.pickedUpAtUtc,
            completedAtUtc = existingEntity?.completedAtUtc,
            dueAtUtc = existingEntity?.dueAtUtc,
            lastUpdatedUtc = now
        )
    }

    fun SigningJobDetails.toEntity(
        existingEntity: SigningJobEntity? = null
    ): SigningJobEntity {
        val now = Instant.now().toString()

        return SigningJobEntity(
            jobId = jobId,
            externalReference = externalReference,
            formId = formId,
            title = title,
            customerName = customerName,
            status = status,
            originalFileName = originalFileName,
            signedFileName = signedFileName,
            failureReason = failureReason,
            createdAtUtc = createdAtUtc,
            updatedAtUtc = updatedAtUtc,
            pickedUpAtUtc = pickedUpAtUtc,
            completedAtUtc = completedAtUtc,
            dueAtUtc = existingEntity?.dueAtUtc,
            lastUpdatedUtc = now
        )
    }
}