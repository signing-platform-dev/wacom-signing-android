# Signy licensing and signature-provider boundary

## Two different commercial relationships

Signy has two separate licensing concerns and they must never be mixed.

### 1. Signy tenant entitlement

A bank, hospital, company, or other customer buys the right to use Signy.

For the hosted Signy service, that right belongs to the tenant account on the
server. The Android APK does not contain a customer licence key. The customer
logs in to its tenant and the Signy server decides whether the tenant is active,
which plan it has, and which Signy capabilities it is entitled to use.

The customer should only see Signy concepts such as:

- account/subscription active or suspended;
- plan;
- handwritten signature capture enabled or disabled;
- device/user limits;
- other Signy product capabilities.

A tenant must never receive, enter, store, or manage a Wacom licence.

For a future offline/on-premise edition, Signy may need a signed Signy licence
file or token because the installation cannot always ask the hosted control
plane. That is a separate licensing track and must still remain independent of
vendor SDK credentials.

### 2. Vendor SDK commercial licence

Wacom is currently the signature-capture vendor used by the Android app. The
Wacom commercial licence is a Signy-to-Wacom credential. It exists only so
Signy can legally/technically use the Wacom SDK inside the product.

The Wacom licence must remain behind the Wacom adapter and its runtime licence
provider. It must not be:

- a tenant licence;
- compiled into BuildConfig;
- committed to Git;
- displayed in customer UI;
- logged;
- saved in the app's Room database or shared preferences;
- copied into tenant configuration.

Commercial runtime provisioning must not be enabled until Wacom confirms the
permitted distribution/provisioning model for Signy's Android application.

## Vendor-neutral product architecture

The Signy product flow depends on `SignatureCapture` and
`SignatureCaptureProvider`, not on a Wacom-specific workflow.

Current shape:

```text
Signy form / preview / workflow
            |
            v
      SignatureCapture
            |
            v
 SignatureCaptureRegistry
            |
            +---- WacomSignatureCaptureProvider
            |          |
            |          +---- WacomLicenseProvider (Signy-owned vendor secret)
            |
            +---- FutureVendorSignatureProvider
```

The registry selects a provider at runtime. If Signy explicitly selects a
provider that is not configured, capture fails closed instead of silently using
a different vendor.

Existing Wacom evidence prefixes are retained inside the Wacom adapter so old
captured signatures remain readable.

## Changing from Wacom later

Changing hardware vendors should require one provider adapter for the new SDK,
not a rewrite of forms, previews, submission logic, tenant licensing, or the
customer workflow.

Some vendor-specific integration code will always exist because different
hardware SDKs have different APIs. What must stay outside that code is the
customer's Signy commercial entitlement and the actual commercial licence value
issued by the vendor.

## Intended commercial activation flow

```text
Customer buys/renews Signy
        |
        v
Signy control plane marks tenant active and grants generic capabilities
        |
        v
Android user signs in to that tenant
        |
        v
Signy confirms "handwritten signature capture" entitlement
        |
        v
Signy selects an approved capture provider for the device
        |
        v
Provider uses its own Signy-managed vendor credential internally
        |
        v
Customer sees only Signy signature capture
```

The customer never needs to know which commercial SDK licence Signy holds.
