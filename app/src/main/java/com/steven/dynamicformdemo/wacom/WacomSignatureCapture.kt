package com.steven.dynamicformdemo.wacom

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResult
import com.steven.dynamicformdemo.signature.SignatureCapture

/**
 * Compatibility facade for older Signy screens that still reference the old
 * Wacom-specific class name.
 *
 * New product code should use SignatureCapture. These methods now route through
 * the vendor-neutral provider registry, so changing the active hardware vendor
 * does not require rewriting the form workflow.
 */
@Deprecated("Use vendor-neutral SignatureCapture for new code.")
object WacomSignatureCapture {
    const val SIGNATURE_PREFIX = WacomSignatureCaptureProvider.SIGNATURE_PREFIX
    const val SIGNATURE_JSON_PREFIX = WacomSignatureCaptureProvider.SIGNATURE_JSON_PREFIX

    data class CaptureResult(
        val signatureAnswer: String?,
        val errorMessage: String?
    )

    data class SignaturePayload(
        val version: Int,
        val evidenceFormat: String,
        val evidenceBase64: String,
        val imageMimeType: String?,
        val imageBase64: String?
    )

    fun isConfigured(): Boolean = SignatureCapture.isConfigured()

    fun findActivity(context: Context): Activity? = SignatureCapture.findActivity(context)

    fun createCaptureIntent(
        activity: Activity,
        who: String,
        why: String
    ): Intent = SignatureCapture.createCaptureIntent(activity, who, why)

    fun readCaptureResult(result: ActivityResult, context: Context): CaptureResult {
        val captureResult = SignatureCapture.readCaptureResult(result, context)
        return CaptureResult(
            signatureAnswer = captureResult.signatureAnswer,
            errorMessage = captureResult.errorMessage
        )
    }

    /** Wacom-only parser retained for backwards compatibility with stored evidence. */
    fun parseSignatureAnswer(answer: String): SignaturePayload? {
        val payload = WacomSignatureCaptureProvider.parseSignatureAnswer(answer) ?: return null
        return SignaturePayload(
            version = payload.version,
            evidenceFormat = payload.evidenceFormat,
            evidenceBase64 = payload.evidenceBase64,
            imageMimeType = payload.imageMimeType,
            imageBase64 = payload.imageBase64
        )
    }

    fun hasVisibleSignatureImage(answer: String): Boolean {
        return !SignatureCapture.extractVisibleSignaturePngBase64(answer).isNullOrBlank()
    }

    fun extractVisibleSignaturePngBase64(answer: String): String? {
        return SignatureCapture.extractVisibleSignaturePngBase64(answer)
    }

    /** Wacom evidence extraction is retained only for legacy Wacom payload consumers. */
    fun extractEvidenceBase64(answer: String): String? {
        return WacomSignatureCaptureProvider.extractEvidenceBase64(answer)
    }

    fun getSignatureDisplayText(answer: String): String {
        return SignatureCapture.getSignatureDisplayText(answer)
    }
}
