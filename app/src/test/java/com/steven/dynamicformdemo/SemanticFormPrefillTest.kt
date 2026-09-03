package com.steven.dynamicformdemo

import com.steven.dynamicformdemo.data.FormDefinition
import com.steven.dynamicformdemo.data.FormField
import com.steven.dynamicformdemo.data.semanticSignerNamePrefill
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SemanticFormPrefillTest {
    @Test
    fun legacyFormWithoutBindingIsNotPrefilled() {
        val form = FormDefinition(
            formId = "legacy",
            title = "Legacy form",
            version = 1,
            fields = listOf(
                FormField("customerName", "Customer name", "text", true),
                FormField("witnessName", "Witness name", "text", false)
            )
        )

        assertTrue(semanticSignerNamePrefill(form, "Ama Mensah").isEmpty())
    }

    @Test
    fun onlyExplicitlyBoundNameFieldIsPrefilled() {
        val form = FormDefinition(
            formId = "kyc",
            title = "KYC",
            version = 2,
            fields = listOf(
                FormField(
                    id = "customerName",
                    label = "Customer full name",
                    type = "text",
                    required = true,
                    prefillSource = "signer.name"
                ),
                FormField("witnessName", "Witness full name", "text", false),
                FormField("guardianName", "Guardian name", "text", false)
            )
        )

        val answers = semanticSignerNamePrefill(form, "  Ama Mensah  ")

        assertEquals(mapOf("customerName" to "Ama Mensah"), answers)
    }

    @Test
    fun explicitlyBoundFieldsRemainNormalEditableInitialAnswers() {
        val form = FormDefinition(
            formId = "dual-display",
            title = "Dual display",
            version = 1,
            fields = listOf(
                FormField("customerName", "Customer name", "text", true, prefillSource = "signer.name"),
                FormField("confirmationName", "Confirm signing name", "text", true, prefillSource = "signer.name")
            )
        )

        assertEquals(
            mapOf(
                "customerName" to "Kwame Asante",
                "confirmationName" to "Kwame Asante"
            ),
            semanticSignerNamePrefill(form, "Kwame Asante")
        )
    }
}
