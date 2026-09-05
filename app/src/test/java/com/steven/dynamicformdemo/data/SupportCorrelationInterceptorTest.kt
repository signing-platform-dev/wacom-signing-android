package com.steven.dynamicformdemo.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SupportCorrelationInterceptorTest {
    @Before
    fun resetState() {
        SupportCorrelationState.clearForTest()
    }

    @Test
    fun acceptsOnlyCloudCompatibleCorrelationIds() {
        assertTrue(SupportCorrelationInterceptor.isAcceptableCorrelationId("support-12345678"))
        assertTrue(SupportCorrelationInterceptor.isAcceptableCorrelationId("job:1234_abcd-5678"))
        assertTrue(SupportCorrelationInterceptor.isAcceptableCorrelationId("0123456789abcdef0123456789abcdef"))

        assertFalse(SupportCorrelationInterceptor.isAcceptableCorrelationId("short"))
        assertFalse(SupportCorrelationInterceptor.isAcceptableCorrelationId("contains space"))
        assertFalse(SupportCorrelationInterceptor.isAcceptableCorrelationId("contains/slash"))
        assertFalse(SupportCorrelationInterceptor.isAcceptableCorrelationId("contains?query"))
        assertFalse(SupportCorrelationInterceptor.isAcceptableCorrelationId("contains\nnewline"))
        assertFalse(SupportCorrelationInterceptor.isAcceptableCorrelationId("corr-é123456"))
    }

    @Test
    fun generatedCorrelationIdIsSafeAndOpaque() {
        val generated = SupportCorrelationInterceptor.newCorrelationId()

        assertEquals(32, generated.length)
        assertTrue(SupportCorrelationInterceptor.isAcceptableCorrelationId(generated))
        assertTrue(generated.all { it in '0'..'9' || it in 'a'..'f' })
    }

    @Test
    fun supportStateStoresOnlyValidOpaqueCodes() {
        assertNull(SupportCorrelationState.latest())

        SupportCorrelationState.record("bad value")
        assertNull(SupportCorrelationState.latest())

        SupportCorrelationState.record("support-12345678")
        assertEquals("support-12345678", SupportCorrelationState.latest())
    }
}
