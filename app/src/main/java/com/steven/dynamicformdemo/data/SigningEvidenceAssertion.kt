package com.steven.dynamicformdemo.data

import kotlinx.serialization.Serializable

/**
 * Optional assertions sent to the cloud terminal-evidence context.
 *
 * These are assertions only. They do not replace the JWT-authenticated
 * FieldOfficer and must not be interpreted as independently verified signer,
 * consent or device identity.
 */
@Serializable
data class SigningEvidenceAssertion(
    val humanSigner: SigningHumanSignerAssertion? = null,
    val device: SigningDeviceAssertion? = null,
    val consentIntent: SigningConsentIntentAssertion? = null,
    val wacomCapture: SigningWacomCaptureAssertion? = null
)

@Serializable
data class SigningHumanSignerAssertion(
    val signerId: String,
    val identityScheme: String,
    val capacityCode: String? = null,
    val identityEvidenceSha256: String? = null
)

@Serializable
data class SigningDeviceAssertion(
    val deviceId: String,
    val installationId: String,
    val deviceType: String
)

@Serializable
data class SigningConsentIntentAssertion(
    val statementId: String,
    val statementVersion: String,
    val statementSha256: String,
    val acknowledgementMethod: String,
    val acknowledgedAtUtc: String
)

@Serializable
data class SigningWacomCaptureAssertion(
    val format: String,
    val evidenceSha256: String,
    val visibleRepresentationSha256: String? = null,
    val evidenceReference: String? = null
)
