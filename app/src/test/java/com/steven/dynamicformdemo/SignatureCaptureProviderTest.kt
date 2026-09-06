package com.steven.dynamicformdemo

import com.steven.dynamicformdemo.signature.SignatureCapture
import com.steven.dynamicformdemo.signature.SignatureCaptureRegistry
import com.steven.dynamicformdemo.wacom.WacomLicenseProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SignatureCaptureProviderTest {
    @After
    fun resetProviderState() {
        WacomLicenseProvider.clear()
        SignatureCaptureRegistry.clearSelection()
    }

    @Test
    fun `capture fails closed when no vendor credential is activated`() {
        WacomLicenseProvider.clear()

        assertFalse(SignatureCapture.isConfigured())
    }

    @Test
    fun `registry exposes stable provider id without exposing a licence`() {
        assertTrue(
            SignatureCaptureRegistry.registeredProviderIds()
                .contains("wacom-signature-sdk")
        )
    }

    @Test
    fun `legacy Wacom evidence is readable through generic capture facade`() {
        val answer = "WACOM_SIGNATURE_BASE64:dGVzdA=="

        assertTrue(SignatureCapture.isSignatureAnswer(answer))
        assertEquals("Signature captured securely", SignatureCapture.getSignatureDisplayText(answer))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `unknown provider cannot be selected`() {
        SignatureCapture.selectProvider("unknown-vendor")
    }
}
