# Wacom Signature SDK runtime activation boundary

## Product requirement

The Wacom Signature SDK licence is vendor-controlled configuration. It must not be committed to Git, compiled into Android `BuildConfig`, placed in the APK as a build constant, logged, shown in customer/admin UI, or stored in ordinary application data.

A customer buying or receiving Wacom-enabled Signy should see only whether the Wacom signing capability is enabled for that tenant/device. The raw Wacom licence remains an operator/vendor concern.

## Current release behaviour

The Android application can be built and signed without a Wacom commercial licence. All non-Wacom application functions remain available. Wacom signature capture fails closed with a clear administrator-facing message until a runtime licence has been installed through `WacomLicenseProvider`.

`WacomLicenseProvider` is intentionally memory-only. It does not persist the licence to Room, shared preferences or a file and it has no customer-facing input screen.

This lets us finish and package the Android application before purchasing the final commercial Wacom licence, without inventing or embedding a placeholder licence.

## Intended commercial activation model

The target Signy model is:

1. The commercial Wacom licence is controlled by Signy and stored outside the Android repository and customer tenant database, ideally in a managed server-side secret store.
2. The customer tenant receives an entitlement such as `WacomSignatureEnabled`; that entitlement contains no licence string.
3. Only an authenticated, authorised Signy device/session for an entitled tenant may request activation.
4. A future activation transport may deliver an authorised runtime value to the Android process, which installs it in `WacomLicenseProvider` and never displays or logs it.
5. Logout, tenant change, revocation and other trust-boundary changes clear the in-memory value.
6. Customer-facing administration can enable/disable entitlement but must never return the raw Wacom licence.

## Important Wacom/vendor boundary

The Wacom Signature SDK documentation describes its licence as a JWT text string and states that licences must be included in application code. Android commercial licensing is tied to the Android application ID and is arranged through Wacom Sales.

Our desired runtime-provisioning model therefore requires explicit confirmation from Wacom before commercial enablement. We must ask Wacom whether an application-ID-bound commercial Signature SDK licence may be provisioned at runtime from a vendor-controlled service to installations used by multiple customer tenants, and what restrictions apply to redistributing or exposing the licence value.

Until Wacom confirms that model, this repository does **not** implement a server endpoint that transmits a commercial licence to customer devices. The memory-only provider is an architectural boundary, not a claim that remote provisioning is contractually approved.

If Wacom requires the licence to be compiled into the distributed Android application, the fallback is a protected vendor-only release build that injects the licence from a secret store. That keeps it out of source control and customer UI, but it does **not** make it impossible for a determined owner of a client device to extract the value from the APK or process memory.

## Security reality

Any licence string that the Wacom Android SDK must consume on a customer-controlled device eventually exists in that device's process. We can prevent ordinary users/admins from seeing it, avoid persistence/logging, use encrypted/device-bound delivery, and limit entitlement, but we cannot honestly promise that a rooted or instrumented client device can never extract a client-side secret.

## Development and acceptance

- Repository CI and ordinary Android development do not require a Wacom licence.
- An evaluation licence may later be used for controlled Wacom physical testing if permitted by Wacom.
- Commercial Wacom physical acceptance should be repeated against the final authorised commercial licensing model before Signy claims commercial Wacom signing readiness.
- Android application signing is separate from Wacom SDK licensing. A stable Android release keystore is still required to create commercial APK/AAB artifacts.
