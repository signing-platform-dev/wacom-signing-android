package com.steven.dynamicformdemo.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.steven.dynamicformdemo.data.local.entities.FormDraftEntity

@Dao
interface FormDraftDao {

    @Query(
        """
        SELECT * FROM form_drafts
        ORDER BY updatedAtUtc DESC
        """
    )
    suspend fun getAllDrafts(): List<FormDraftEntity>

    @Query(
        """
        SELECT * FROM form_drafts
        WHERE draftId = :draftId
        LIMIT 1
        """
    )
    suspend fun getDraftById(
        draftId: String
    ): FormDraftEntity?

    @Query(
        """
        SELECT COUNT(*) FROM form_drafts
        """
    )
    suspend fun countDrafts(): Int

    @Upsert
    suspend fun upsertDraft(
        draft: FormDraftEntity
    )

    @Query(
        """
        DELETE FROM form_drafts
        WHERE draftId = :draftId
        """
    )
    suspend fun deleteDraftById(
        draftId: String
    ): Int

    @Query(
        """
        DELETE FROM form_drafts
        WHERE formId = :formId
          AND formVersion = :formVersion
        """
    )
    suspend fun deleteDraftsForFormVersion(
        formId: String,
        formVersion: Int
    ): Int
}