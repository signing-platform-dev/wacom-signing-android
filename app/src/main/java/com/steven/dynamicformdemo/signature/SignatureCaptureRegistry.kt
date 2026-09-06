package com.steven.dynamicformdemo.signature

import com.steven.dynamicformdemo.wacom.WacomSignatureCaptureProvider

/**
 * Signy-controlled registry for signature capture integrations.
 *
 * The tenant sees the Signy capability "handwritten signature capture". The
 * tenant never selects, receives, or manages a vendor SDK licence. A future
 * Signy-controlled activation/configuration client may select a provider by
 * providerId after checking tenant entitlement and vendor availability.
 */
object SignatureCaptureRegistry {
    private val providers: List<SignatureCaptureProvider> = listOf(
        WacomSignatureCaptureProvider
    )

    @Volatile
    private var preferredProviderId: String? = null

    /**
     * Selects the provider Signy wants this app process to use.
     *
     * This is intentionally a runtime setting, not a build-time constant. An
     * explicitly selected but unavailable provider fails closed rather than
     * silently falling back to another vendor.
     */
    fun selectProvider(providerId: String?) {
        val normalized = providerId?.trim()?.takeIf { it.isNotEmpty() }
        require(normalized == null || providers.any { it.providerId == normalized }) {
            "Unknown signature capture provider."
        }
        preferredProviderId = normalized
    }

    fun activeProvider(): SignatureCaptureProvider? {
        val preferred = preferredProviderId
        if (preferred != null) {
            return providers.firstOrNull {
                it.providerId == preferred && it.isConfigured()
            }
        }

        return providers.firstOrNull { it.isConfigured() }
    }

    fun providerForAnswer(answer: String): SignatureCaptureProvider? {
        return providers.firstOrNull { it.canReadSignatureAnswer(answer) }
    }

    fun registeredProviderIds(): Set<String> = providers.map { it.providerId }.toSet()

    /** Clears only the provider preference. Vendor credentials have their own lifecycle. */
    fun clearSelection() {
        preferredProviderId = null
    }
}
