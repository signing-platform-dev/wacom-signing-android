package com.steven.dynamicformdemo.data

internal const val SIGNER_NAME_PREFILL_SOURCE = "signer.name"

/**
 * Prefills only fields that the published form version explicitly binds to the
 * signing job's customer/signer name. Labels are intentionally ignored so
 * witness, guardian, relationship-manager and other name-like fields are never
 * guessed by the client.
 *
 * Returned values are normal editable initial answers; no field is locked by
 * this semantic binding alone.
 */
internal fun semanticSignerNamePrefill(
    form: FormDefinition,
    customerName: String?
): Map<String, String> {
    val signerName = customerName?.trim().orEmpty()
    if (signerName.isBlank()) return emptyMap()

    return form.fields
        .filter { field -> field.prefillSource == SIGNER_NAME_PREFILL_SOURCE }
        .associate { field -> field.id to signerName }
}
