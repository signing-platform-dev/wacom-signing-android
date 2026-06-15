package com.steven.dynamicformdemo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.steven.dynamicformdemo.data.local.entities.FormDefinitionEntity

@Dao
interface FormDefinitionDao {

    @Query(
        """
        SELECT *
        FROM form_definitions
        ORDER BY title ASC, version DESC
        """
    )
    suspend fun getAllForms(): List<FormDefinitionEntity>

    @Query(
        """
        SELECT *
        FROM form_definitions
        WHERE isActive = 1
        ORDER BY title ASC, version DESC
        """
    )
    suspend fun getActiveForms(): List<FormDefinitionEntity>

    @Query(
        """
        SELECT *
        FROM form_definitions
        WHERE formId = :formId
        ORDER BY version DESC
        LIMIT 1
        """
    )
    suspend fun getLatestFormById(formId: String): FormDefinitionEntity?

    @Query(
        """
        SELECT *
        FROM form_definitions
        WHERE formId = :formId AND version = :version
        LIMIT 1
        """
    )
    suspend fun getFormByIdAndVersion(
        formId: String,
        version: Int
    ): FormDefinitionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertForm(form: FormDefinitionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertForms(forms: List<FormDefinitionEntity>)

    @Query(
        """
        DELETE FROM form_definitions
        WHERE formId = :formId
        """
    )
    suspend fun deleteFormsById(formId: String)

    @Query("DELETE FROM form_definitions")
    suspend fun deleteAllForms()
}