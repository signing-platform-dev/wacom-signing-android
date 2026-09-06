package com.steven.dynamicformdemo.signature

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import androidx.activity.result.ActivityResult

/**
 * Vendor-neutral entry point used by Signy's product flows.
 *
 * Forms, previews and other business screens should depend on this facade, not
 * directly on Wacom or any future capture vendor.
 */
object SignatureCapture {
    fun isConfigured(): Boolean = SignatureCaptureRegistry.activeProvider() != null

    fun selectProvider(providerId: String?) {
        SignatureCaptureRegistry.selectProvider(providerId)
    }

    fun findActivity(context: Context): Activity? {
        var currentContext = context

        while (currentContext is ContextWrapper) {
            if (currentContext is Activity) {
                return currentContext
            }

            currentContext = currentContext.baseContext
        }

        return null
    }

    fun createCaptureIntent(
        activity: Activity,
        who: String,
        why: String
    ): Intent {
        val provider = SignatureCaptureRegistry.activeProvider()
            ?: throw IllegalStateException(
                "Signature capture is not activated on this device. Contact your administrator."
            )

        return provider.createCaptureIntent(activity, who, why)
    }

    fun readCaptureResult(
        result: ActivityResult,
        context: Context
    ): SignatureCaptureResult {
        val provider = SignatureCaptureRegistry.activeProvider()
            ?: return SignatureCaptureResult(
                signatureAnswer = null,
                errorMessage = "Signature capture is not activated on this device. Contact your administrator."
            )

        return provider.readCaptureResult(result, context)
    }

    fun isSignatureAnswer(answer: String): Boolean {
        return SignatureCaptureRegistry.providerForAnswer(answer) != null
    }

    fun extractVisibleSignaturePngBase64(answer: String): String? {
        return SignatureCaptureRegistry.providerForAnswer(answer)
            ?.extractVisibleSignaturePngBase64(answer)
    }

    fun getSignatureDisplayText(answer: String): String {
        return SignatureCaptureRegistry.providerForAnswer(answer)
            ?.getSignatureDisplayText(answer)
            ?: "Signature captured"
    }
}
