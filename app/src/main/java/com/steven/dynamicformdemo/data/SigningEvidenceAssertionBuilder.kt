package com.steven.dynamicformdemo.data

import com.steven.dynamicformdemo.wacom.WacomSignatureCapture
import java.security.MessageDigest
import java.util.Base64

/**
 * Derives only evidence that the Android app can reproduce exactly from the
 * submission payload. It intentionally does not invent human identity,
 * consent wording, or device/installation identity.
 */
object SigningEvidenceAssertionBuilder {

    fun attachIfAbsent(submission: FormSubmission): FormSubmission {
        if (submission.evidence != null) return submission
        return submission.copy(
            evidence = fromAnswers(submission.answers)
        )
    }

    fun fromAnswers(answers: Map<String, String>): SigningEvidenceAssertion? {
        val captures = answers.entries.mapNotNull { entry ->
            val payload = WacomSignatureCapture.parseSignatureAnswer(entry.value)
                ?: return@mapNotNull null
            val evidenceBytes = decodeBase64(payload.evidenceBase64)
                ?: return@mapNotNull null
            if (evidenceBytes.isEmpty()) return@mapNotNull null

            val imageBytes = payload.imageBase64
                ?.let(::decodeBase64)
                ?.takeIf { it.isNotEmpty() }

            SigningWacomCaptureAssertion(
                format = payload.evidenceFormat,
                evidenceSha256 = sha256(evidenceBytes),
                visibleRepresentationSha256 = imageBytes?.let(::sha256),
                evidenceReference = "form-answer:${entry.key}"
            )
        }

        // Do not guess which signature is the terminal signer if the form has
        // more than one captured-signature answer.
        if (captures.size != 1) return null

        return SigningEvidenceAssertion(
            wacomCapture = captures.single()
        )
    }

    private fun decodeBase64(value: String): ByteArray? {
        if (value.isBlank()) return null
        return runCatching {
            Base64.getDecoder().decode(value)
        }.getOrNull()
    }

    private fun sha256(value: ByteArray): String {
        return MessageDigest.getInstance("SHA-256")
            .digest(value)
            .joinToString(separator = "") { byte -> "%02x".format(byte) }
    }
}
