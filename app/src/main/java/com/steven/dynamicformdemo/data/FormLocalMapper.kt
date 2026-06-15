package com.steven.dynamicformdemo.data

import com.steven.dynamicformdemo.data.local.entities.FormDefinitionEntity
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.time.Instant

object FormLocalMapper {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val formFieldListSerializer = ListSerializer(FormField.serializer())

    fun FormDefinitionEntity.toFormListItem(): FormListItem {
        return FormListItem(
            id = 0,
            formId = formId,
            title = title,
            version = version,
            isActive = isActive,
            createdAtUtc = createdAtUtc
        )
    }

    fun FormDefinitionEntity.toFormDefinition(): FormDefinition {
        val fields = json.decodeFromString(
            deserializer = formFieldListSerializer,
            string = fieldsJson
        )

        return FormDefinition(
            formId = formId,
            title = title,
            version = version,
            fields = fields
        )
    }

    fun FormDefinition.toEntity(
        existingEntity: FormDefinitionEntity? = null,
        listItem: FormListItem? = null
    ): FormDefinitionEntity {
        val now = Instant.now().toString()

        val fieldsJson = json.encodeToString(
            serializer = formFieldListSerializer,
            value = fields
        )

        return FormDefinitionEntity(
            formId = formId,
            title = title,
            version = version,
            fieldsJson = fieldsJson,
            isActive = listItem?.isActive ?: existingEntity?.isActive ?: true,
            createdAtUtc = listItem?.createdAtUtc
                ?: existingEntity?.createdAtUtc
                ?: now,
            lastUpdatedUtc = now
        )
    }
}