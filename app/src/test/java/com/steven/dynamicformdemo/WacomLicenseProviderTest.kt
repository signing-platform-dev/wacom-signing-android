package com.steven.dynamicformdemo

import com.steven.dynamicformdemo.wacom.WacomLicenseProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WacomLicenseProviderTest {
    @After
    fun cleanup() {
        WacomLicenseProvider.clear()
    }

    @Test
    fun startsUnconfiguredAndDoesNotInventALicense() {
        WacomLicenseProvider.clear()

        assertFalse(WacomLicenseProvider.isConfigured())
        assertNull(WacomLicenseProvider.currentOrNull())
    }

    @Test
    fun installsOnlyInProcessAndCanBeCleared() {
        WacomLicenseProvider.installRuntimeLicense("  evaluation-or-commercial-runtime-value  ")

        assertTrue(WacomLicenseProvider.isConfigured())
        assertEquals(
            "evaluation-or-commercial-runtime-value",
            WacomLicenseProvider.currentOrNull()
        )

        WacomLicenseProvider.clear()
        assertFalse(WacomLicenseProvider.isConfigured())
        assertNull(WacomLicenseProvider.currentOrNull())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBlankRuntimeLicense() {
        WacomLicenseProvider.installRuntimeLicense("   ")
    }
}
