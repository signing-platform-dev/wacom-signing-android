package com.steven.dynamicformdemo.wacom

/**
 * Runtime-only boundary for the Wacom Signature SDK licence.
 *
 * The licence must never be compiled into BuildConfig, committed to Git,
 * logged, displayed in customer UI, or written to Room/shared preferences.
 * A future vendor-controlled activation client may install an authorised
 * licence for the authenticated device/session after the server confirms the
 * tenant entitlement and Wacom licensing model.
 *
 * Keeping the value in process memory does not make a client-side secret
 * impossible to extract from a compromised/rooted device. Commercial
 * provisioning must therefore be enabled only after Wacom confirms the
 * permitted distribution/provisioning model for this Android application.
 */
object WacomLicenseProvider {
    @Volatile
    private var runtimeLicense: String? = null

    fun isConfigured(): Boolean = !runtimeLicense.isNullOrBlank()

    fun currentOrNull(): String? = runtimeLicense?.takeIf { it.isNotBlank() }

    /**
     * Installs an already-authorised runtime licence without persisting it.
     * This is deliberately not exposed through any customer-facing settings UI.
     */
    fun installRuntimeLicense(license: String) {
        val normalized = license.trim()
        require(normalized.isNotEmpty()) { "Wacom runtime licence must not be blank." }
        runtimeLicense = normalized
    }

    /** Clears the in-memory licence on logout/revocation/process lifecycle boundaries. */
    fun clear() {
        runtimeLicense = null
    }
}
