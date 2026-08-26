package com.steven.dynamicformdemo.evidence

import android.content.Context
import android.os.Build
import com.steven.dynamicformdemo.BuildConfig
import com.steven.dynamicformdemo.auth.AuthSessionManager
import com.steven.dynamicformdemo.wacom.WacomSignatureCapture
import java.security.MessageDigest
import java.time.Instant
import java.util.Base64
import java.util.UUID

object ClientSubmissionEvidenceFactory {
    private const val PREFS_NAME = "signing_platform_client_evidence"
    private const val KEY_INSTALLATION_ID = "installation_id_v1"

    fun create(
        context: Context,
        answers: Map<String, String>,
        signerDisplayName: String?
    ): ClientSubmissionEvidence {
        val user = AuthSessionManager.currentUser
        val normalizedSigner = signerDisplayName?.trim()?.takeIf { it.isNotEmpty() }

        return ClientSubmissionEvidence(
            humanSignerClaim = normalizedSigner?.let {
                HumanSignerClaim(displayName = it)
            },
            clientOperatorObservation = user?.let {
                ClientOperatorObservation(
                    username = it.username,
                    role = it.role
                )
            },
            workload = ClientWorkloadEvidence(
                applicationId = BuildConfig.APPLICATION_ID,
                versionName = BuildConfig.VERSION_NAME,
                versionCode = BuildConfig.VERSION_CODE.toLong()
            ),
            device = ClientDeviceEvidence(
                installationId = getOrCreateInstallationId(context.applicationContext),
                manufacturer = Build.MANUFACTURER.orEmpty(),
                model = Build.MODEL.orEmpty(),
                osRelease = Build.VERSION.RELEASE.orEmpty(),
                sdkInt = Build.VERSION.SDK_INT
            ),
            wacomCaptures = extractWacomEvidence(answers),
            submissionInteraction = ClientSubmissionInteractionEvidence(
                observedAtUtc = Instant.now().toString()
            )
        )
    }

    internal fun extractWacomEvidence(
        answers: Map<String, String>
    ): List<ClientWacomCaptureEvidence> {
        return answers.entries.mapNotNull { (fieldId, answer) ->
            val payload = WacomSignatureCapture.parseSignatureAnswer(answer) ?: return@mapNotNull null
            val evidenceBytes = decodeBase64(payload.evidenceBase64) ?: return@mapNotNull null
            if (evidenceBytes.isEmpty()) return@mapNotNull null

            val imageSha = payload.imageBase64
                ?.let(::decodeBase64)
                ?.takeIf { it.isNotEmpty() }
                ?.let(::sha256)

            ClientWacomCaptureEvidence(
                answerFieldId = fieldId,
                evidenceFormat = payload.evidenceFormat,
                evidenceSha256 = sha256(evidenceBytes),
                visibleRepresentationSha256 = imageSha,
                evidenceReference = "answer:$fieldId",
                payloadVersion = payload.version
            )
        }.sortedBy { it.answerFieldId }
    }

    internal fun sha256(bytes: ByteArray): String {
        return MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString(separator = "") { byte -> "%02x".format(byte) }
    }

    private fun decodeBase64(value: String): ByteArray? {
        if (value.isBlank()) return null
        return runCatching {
            Base64.getDecoder().decode(value)
        }.getOrNull()
    }

    private fun getOrCreateInstallationId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_INSTALLATION_ID, null)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
        if (existing != null) return existing

        val created = UUID.randomUUID().toString()
        prefs.edit().putString(KEY_INSTALLATION_ID, created).apply()
        return created
    }
}
