package com.steven.dynamicformdemo.data

import android.content.Context
import com.steven.dynamicformdemo.data.FormDraftLocalMapper.toFormDraftListItem
import com.steven.dynamicformdemo.data.local.AppDatabase
import com.steven.dynamicformdemo.data.local.entities.FormDraftEntity
import java.time.Instant
import java.util.UUID
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object DraftRepository {

    private var database: AppDatabase? = null

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun initialize(context: Context) {
        database = AppDatabase.getInstance(context.applicationContext)
    }

    private fun getDatabase(): AppDatabase {
        return database ?: throw IllegalStateException(
            "DraftRepository has not been initialized. Call DraftRepository.initialize(context) first."
        )
    }

    suspend fun getDrafts(): List<FormDraftListItem> {
        return getDatabase()
            .formDraftDao()
            .getAllDrafts()
            .map { entity ->
                entity.toFormDraftListItem()
            }
    }

    suspend fun countDrafts(): Int {
        return getDatabase()
            .formDraftDao()
            .countDrafts()
    }

    suspend fun deleteDraft(
        draftId: String
    ): Int {
        return getDatabase()
            .formDraftDao()
            .deleteDraftById(draftId)
    }

    suspend fun getDraftAnswers(
        draftId: String
    ): Map<String, String> {
        val draft = getDatabase()
            .formDraftDao()
            .getDraftById(draftId)
            ?: throw IllegalStateException("Draft was not found.")

        return try {
            json.decodeFromString<Map<String, String>>(draft.answersJson)
        } catch (_: Exception) {
            emptyMap()
        }
    }

    suspend fun getDraftById(
        draftId: String
    ): FormDraftListItem {
        val draft = getDatabase()
            .formDraftDao()
            .getDraftById(draftId)
            ?: throw IllegalStateException("Draft was not found.")

        return draft.toFormDraftListItem()
    }

    suspend fun saveDraft(
        form: FormDefinition,
        answers: Map<String, String>,
        existingDraftId: String? = null,
        jobId: String? = null,
        sourceType: String = "Form"
    ): String {
        val draftDao = getDatabase().formDraftDao()

        val cleanExistingDraftId = existingDraftId
            ?.takeIf { value ->
                value.isNotBlank()
            }

        val draftId = cleanExistingDraftId ?: UUID.randomUUID().toString()
        val now = Instant.now().toString()

        val existingDraft = cleanExistingDraftId?.let { id ->
            draftDao.getDraftById(id)
        }

        val draft = FormDraftEntity(
            draftId = draftId,
            formId = form.formId,
            formTitle = form.title,
            formVersion = form.version,
            jobId = jobId,
            sourceType = sourceType,
            answersJson = json.encodeToString(answers),
            createdAtUtc = existingDraft?.createdAtUtc ?: now,
            updatedAtUtc = now
        )

        draftDao.upsertDraft(draft)

        return draftId
    }
}