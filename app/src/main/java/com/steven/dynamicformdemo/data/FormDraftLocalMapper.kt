package com.steven.dynamicformdemo.data

import com.steven.dynamicformdemo.data.local.entities.FormDraftEntity
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

object FormDraftLocalMapper {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    fun FormDraftEntity.toFormDraftListItem(): FormDraftListItem {
        val answerCount = try {
            json.decodeFromString<Map<String, String>>(answersJson)
                .count { entry ->
                    entry.value.isNotBlank()
                }
        } catch (_: Exception) {
            0
        }

        return FormDraftListItem(
            draftId = draftId,
            formId = formId,
            formTitle = formTitle,
            formVersion = formVersion,
            jobId = jobId,
            sourceType = sourceType,
            answerCount = answerCount,
            createdAtUtc = createdAtUtc,
            updatedAtUtc = updatedAtUtc
        )
    }
}