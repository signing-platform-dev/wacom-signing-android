package com.steven.dynamicformdemo.evidence

import android.content.Context
import android.os.Build
import com.steven.dynamicformdemo.BuildConfig
import java.util.UUID

/**
 * Stable, client-reported provenance for authenticated signing requests.
 *
 * These values are correlation evidence only. They are not hardware attestation
 * and the cloud must never substitute them for authenticated operator identity
 * or a policy-approved signer/authentication event.
 */
object ClientProvenanceHeaders {
    const val HEADER_INSTALLATION_ID = "X-Signing-Installation-Id"
    const val HEADER_CLIENT_TYPE = "X-Signing-Client-Type"
    const val HEADER_APP_VERSION = "X-Signing-App-Version"
    const val HEADER_DEVICE_MANUFACTURER = "X-Signing-Device-Manufacturer"
    const val HEADER_DEVICE_MODEL = "X-Signing-Device-Model"
    const val HEADER_OS_VERSION = "X-Signing-OS-Version"

    private const val PREFS_NAME = "signing_platform_client_provenance"
    private const val KEY_INSTALLATION_ID = "installation_id_v1"
    private const val CLIENT_TYPE = "android-signing-app"

    @Volatile
    private var installationId: String? = null

    fun initialize(context: Context) {
        if (installationId != null) return
        synchronized(this) {
            if (installationId != null) return

            val prefs = context.applicationContext.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )
            val existing = prefs.getString(KEY_INSTALLATION_ID, null)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }

            installationId = existing ?: UUID.randomUUID().toString().also { created ->
                prefs.edit().putString(KEY_INSTALLATION_ID, created).apply()
            }
        }
    }

    fun headers(): Map<String, String> {
        val id = installationId
            ?: throw IllegalStateException(
                "ClientProvenanceHeaders is not initialized. Initialize it with application context first."
            )

        return linkedMapOf(
            HEADER_INSTALLATION_ID to id,
            HEADER_CLIENT_TYPE to CLIENT_TYPE,
            HEADER_APP_VERSION to "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
            HEADER_DEVICE_MANUFACTURER to sanitizeHeaderValue(Build.MANUFACTURER),
            HEADER_DEVICE_MODEL to sanitizeHeaderValue(Build.MODEL),
            HEADER_OS_VERSION to sanitizeHeaderValue("Android ${Build.VERSION.RELEASE}; SDK ${Build.VERSION.SDK_INT}")
        )
    }

    internal fun sanitizeHeaderValue(value: String?): String {
        return value.orEmpty()
            .replace('\r', ' ')
            .replace('\n', ' ')
            .trim()
            .take(200)
    }
}
