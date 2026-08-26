@file:OptIn(kotlinx.serialization.InternalSerializationApi::class)
package com.steven.dynamicformdemo.evidence

import kotlinx.serialization.Serializable

/**
 * Client-observed evidence sent with a form submission.
 *
 * This is deliberately NOT the authoritative terminal evidence contract. The
 * cloud must derive/verify authenticated operator and tenant context from its
 * own authenticated request and policy. Signer data here is explicitly a
 * client/form claim unless a later approved assurance mechanism proves more.
 */
@Serializable
data class ClientSubmissionEvidence(
    val version: Int = 1,
    val humanSignerClaim: HumanSignerClaim? = null,
    val clientOperatorObservation: ClientOperatorObservation? = null,
    val workload: ClientWorkloadEvidence,
    val device: ClientDeviceEvidence,
    val wacomCaptures: List<ClientWacomCaptureEvidence> = emptyList(),
    val submissionInteraction: ClientSubmissionInteractionEvidence
)

@Serializable
data class HumanSignerClaim(
    val displayName: String,
    val claimSource: String = "form-entered-unverified"
)

@Serializable
data class ClientOperatorObservation(
    val username: String,
    val role: String,
    val source: String = "local-auth-session-observation"
)

@Serializable
data class ClientWorkloadEvidence(
    val workloadType: String = "android-signing-app",
    val applicationId: String,
    val versionName: String,
    val versionCode: Long
)

@Serializable
data class ClientDeviceEvidence(
    val installationId: String,
    val deviceType: String = "android-signing-device",
    val manufacturer: String,
    val model: String,
    val osRelease: String,
    val sdkInt: Int
)

@Serializable
data class ClientWacomCaptureEvidence(
    val answerFieldId: String,
    val evidenceFormat: String,
    val evidenceSha256: String,
    val visibleRepresentationSha256: String? = null,
    val evidenceReference: String,
    val payloadVersion: Int
)

@Serializable
data class ClientSubmissionInteractionEvidence(
    val interaction: String = "review-confirm-submit",
    val observedAtUtc: String,
    val assurance: String = "client-observed-interaction-not-legal-consent"
)
