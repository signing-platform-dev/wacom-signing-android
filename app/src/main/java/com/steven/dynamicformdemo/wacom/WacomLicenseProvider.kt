package com.steven.dynamicformdemo.wacom

/**
 * Runtime-only boundary for Signy's Wacom Signature SDK commercial licence.
 *
 * This is a vendor licence owned/managed by Signy. It is NOT the customer's
 * Signy subscription/licence and must never be given to a tenant or exposed as
 * a tenant setting.
 *
 * The Wacom licence must never be compiled into BuildConfig, committed to Git,
 * logged, displayed in customer UI, or written to Room/shared preferences.
 * A future Signy-controlled activation client may install an authorised
 * licence for the authenticated device/session after the server confirms the
 * tenant is entitled to handwritten signature capture and after Wacom confirms
 * the permitted commercial provisioning model.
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
