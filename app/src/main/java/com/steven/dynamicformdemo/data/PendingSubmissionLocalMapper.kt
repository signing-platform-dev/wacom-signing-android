package com.steven.dynamicformdemo.data

import com.steven.dynamicformdemo.data.local.entities.PendingSubmissionEntity
import com.steven.dynamicformdemo.data.local.entities.SyncStatus
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant

object PendingSubmissionLocalMapper {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun FormSubmission.toPendingSubmissionEntity(
        localSubmissionId: String,
        jobId: String?,
        failureReason: String?
    ): PendingSubmissionEntity {
        val now = Instant.now().toString()

        /*
            The repository historically generated localSubmissionId only after
            the first network failure. Stage 4E instead keeps the UUID that was
            already sent to Cloud on that first attempt. This closes the
            "server committed but response was lost" duplication window without
            requiring a Room schema change.
        */
        val durableSubmissionId = clientSubmissionId.ifBlank {
            localSubmissionId
        }

        return PendingSubmissionEntity(
            localSubmissionId = durableSubmissionId,
            serverSubmissionId = null,
            jobId = jobId,
            formId = formId,
            formVersion = formVersion,
            answersJson = json.encodeToString(answers),
            signaturePath = null,
            syncStatus = SyncStatus.PENDING,
            createdAtUtc = now,
            lastSyncAttemptUtc = null,
            failureReason = failureReason
        )
    }

    fun PendingSubmissionEntity.toFormSubmission(): FormSubmission {
        val answers = json.decodeFromString<Map<String, String>>(answersJson)

        return FormSubmission(
            formId = formId,
            formVersion = formVersion,
            answers = answers,
            jobId = jobId,
            clientSubmissionId = localSubmissionId
        )
    }

    fun PendingSubmissionEntity.toPendingSubmissionListItem(): PendingSubmissionListItem {
        val answers = runCatching {
            json.decodeFromString<Map<String, String>>(answersJson)
        }.getOrDefault(emptyMap())

        val answerCount = answers.values.count { value ->
            value.isNotBlank()
        }

        return PendingSubmissionListItem(
            localSubmissionId = localSubmissionId,
            serverSubmissionId = serverSubmissionId,
            jobId = jobId,
            formId = formId,
            formVersion = formVersion,
            answerCount = answerCount,
            syncStatus = syncStatus,
            createdAtUtc = createdAtUtc,
            lastSyncAttemptUtc = lastSyncAttemptUtc,
            failureReason = failureReason
        )
    }
}
