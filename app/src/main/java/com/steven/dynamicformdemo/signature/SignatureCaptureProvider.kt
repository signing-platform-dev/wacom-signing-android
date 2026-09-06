package com.steven.dynamicformdemo.signature

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResult

/**
 * Result returned by a hardware/software signature capture provider.
 *
 * The rest of the Signy application uses this type and does not need to know
 * which vendor supplied the capture SDK.
 */
data class SignatureCaptureResult(
    val signatureAnswer: String?,
    val errorMessage: String?
)

/**
 * Vendor-neutral boundary for handwritten signature capture.
 *
 * Vendor SDKs and vendor commercial licences belong behind implementations of
 * this interface. Tenant licensing/entitlements are a separate Signy platform
 * concern and must never be represented by a vendor licence string here.
 */
interface SignatureCaptureProvider {
    /** Stable internal identifier. Never used as a tenant licence or secret. */
    val providerId: String

    /** True only when this provider can safely capture a signature now. */
    fun isConfigured(): Boolean

    fun createCaptureIntent(
        activity: Activity,
        who: String,
        why: String
    ): Intent

    fun readCaptureResult(
        result: ActivityResult,
        context: Context
    ): SignatureCaptureResult

    /** Whether this provider knows how to read a previously stored answer. */
    fun canReadSignatureAnswer(answer: String): Boolean

    fun extractVisibleSignaturePngBase64(answer: String): String?

    /** Customer-facing text must stay vendor-neutral. */
    fun getSignatureDisplayText(answer: String): String
}
