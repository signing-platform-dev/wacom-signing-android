# Stage 7 Android UI foundation

This document records the Android/DTH-116 Stage-7 structural and functional UI work. It does not authorize merge, release or device deployment.

## Product journey

The supported operator journey is:

1. sign in with organisation, username and password;
2. enter the work home and choose a direct form or an assigned signing request;
3. complete the relevant form/signing flow;
4. capture handwritten Wacom evidence where required;
5. review before submission;
6. submit through the existing repository/API path;
7. use Drafts and Pending Sync for local/offline work;
8. use Submission History for server submission records;
9. treat a `SavedOffline` receipt as local-only until later sync rather than as server success.

## Stage-7 coverage

The branch now provides structural/adaptive treatment for all major operator journeys:

- login;
- Form Selection / work home;
- Drafts;
- Pending Sync;
- Submission History;
- Dynamic Form;
- review-before-submit;
- submission receipt;
- Signing Requests list;
- Signing Request form entry.

## Frozen workflow vocabulary used by Signing Requests

The Signing Requests UI now consumes the reviewed Stage-4 workflow vocabulary instead of maintaining a parallel client state machine.

Authoritative server lifecycle states presented by this UI are:

- `Pending`;
- `InProgress`;
- `Completed`;
- `Failed`;
- `Cancelled`.

`Completed`, `Failed` and `Cancelled` are terminal. The UI does not present terminal records as reopenable or retryable in place.

The list no longer treats `PendingSync` as a server signing-request status. Local/offline submission delivery remains a separate Drafts/Pending Sync concern. Legacy or unexpected signing-request statuses are shown as unrecognized and are not opened automatically.

The route into an assigned form now fails closed:

- only `Pending` and `InProgress` may enter the signing form;
- `Pending -> InProgress` must be confirmed by the authoritative repository/server path before the form opens;
- a failed pickup request is not swallowed and locally relabelled as In Progress;
- Completed/Failed/Cancelled or unknown states do not enter the form;
- a submission/transport exception does not automatically invent a terminal `Failed` server transition.

The last point is deliberate: an exception can represent an offline or unknown-delivery outcome. Stage-4E owns the eventual durable offline/retry/conflict implementation; Stage 7 must not convert transport uncertainty into false terminal business state.

## Adaptive layout foundation

Shared layout thresholds remain:

- compact/mobile: single-column flow;
- expanded: 840 dp and wider;
- wide: 1100 dp and wider;
- general content cap: 1180 dp;
- login content cap: 640 dp.

The Signing Requests list now uses the shared adaptive lazy-screen shell rather than an unbounded legacy scroll column. Major cards and metrics remain readable at DTH-class widths while compact widths retain a single-column work flow.

Initial load failure and refresh failure are separate: a failed refresh leaves the already loaded signing requests visible and clearly says that the displayed data may not be current.

## Truthful presentation corrections

Stage 7 removes or avoids claims/actions stronger than the available state/evidence:

- `SavedOffline` is not described as a successful backend submission;
- server PDF is not presented as available for local-only submission IDs;
- Submission History does not label every row `PDF Ready` before retrieval;
- developer Wacom configuration instructions are not shown to field operators;
- generic `Secure Form` / `secure signature` wording is removed where the screen cannot establish that assurance;
- no-op clickable status chips were replaced by static status presentation;
- Failed signing requests no longer expose `Retry Job`;
- legacy `Assigned` and `PendingSync` are not normalized into the authoritative server lifecycle;
- terminal signing requests explicitly explain that a new traceable request is required where new work is needed.

## Deliberate dependency boundaries

This Stage-7 branch does **not** implement or alter:

- authentication/token/tenant/principal security semantics;
- the Stage-4E durable Android offline queue, replay, conflict or unknown-outcome algorithm;
- Stage-4 callback delivery;
- Wacom capture/evidence representation;
- Stage-3 KMS/timestamp/PAdES/final-document semantics.

The UI consumes the accepted state vocabulary but does not pretend the remaining Stage-4E runtime mechanics are complete.

## Remaining Android Stage-7 gates

Repository-side Stage-7 structure is substantially complete. Remaining acceptance gates are:

1. exact-head hosted CI green after the Signing Requests reconciliation;
2. independent review, including the open Stage-1 Android security dependency;
3. physical DTH-A116 regression of compact/expanded layout, keyboard/input, signature-capture handoff, review, receipt, Drafts, Pending Sync, Submission History and Signing Requests;
4. targeted Compose UI/screenshot regression coverage if required by the final acceptance policy.

No merge, release signing, staging/production deployment, real customer/patient data or production authorization is granted by this document.
