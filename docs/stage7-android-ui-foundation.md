# Stage 7 Android UI preparation

This document records the Android/DTH-116 UI preparation workstream. It is intentionally independent of unfinished workflow, retry, callback, and final evidence behavior.

## Current screen and journey inventory

Primary authenticated routes currently include:

- Form Selection / work home
- Signing Jobs
- Submission History
- Pending Sync
- Drafts
- Settings
- Dynamic Form
- Draft Form
- Signing Job Form

Additional activity/screen surfaces include login, form preview, submission success, PDF preview, Wacom signature capture, and signing-job/PDF activity flows.

## Product journey

The current supported product journey is preserved:

1. Sign in with organisation, username, and password.
2. Enter the work home and choose a form or an existing signing job.
3. Complete the relevant form/signing flow.
4. Capture handwritten signature evidence through the existing Wacom integration where required.
5. Review/submit through the existing repository and API paths.
6. Use Drafts, Submission History, and Pending Sync for the existing local/offline records.

This UI batch does not redefine server job states or offline delivery semantics.

## Adaptive layout foundation

The shared UI now defines explicit layout thresholds rather than allowing tablet screens to stretch indefinitely:

- compact/mobile: existing single-column flow;
- expanded: 840 dp and wider;
- wide: 1100 dp and wider;
- general content cap: 1180 dp;
- login content cap: 640 dp.

The Form Selection/work-home screen uses the expanded layout to place the work menu and form search side by side and present matching forms in a two-column grid. Compact widths remain single-column.

The login journey uses the same bounded adaptive container, including scroll, keyboard/IME padding, and navigation-bar padding, so the fields remain usable without becoming excessively wide on a DTH-class display.

## Deliberate dependency boundaries

This preparation does **not** change:

- authentication, token storage, tenant/principal scoping, or permissions;
- Room entities, migrations, repositories, or sync workers;
- signing-job API contracts or authoritative state transitions;
- retry, replay, conflict, or offline delivery rules;
- Wacom signature capture behavior or evidence representation;
- PDF preview/cache/security behavior;
- Stage 3 evidence, KMS, timestamp, PAdES, or final-document semantics.

Status and retry wording that depends on the cross-client Stage 4 contract remains provisional. The UI must consume the accepted backend contract rather than invent a parallel state machine.

## Next Android UI slices

After the shared workflow contract is accepted, continue with:

1. definitive signing-job state language and allowed actions;
2. explicit delivery/offline state presentation separate from authoritative job state;
3. tablet treatment for Pending Sync, Signing Jobs, Drafts, and Submission History;
4. signature-capture and PDF-preview accessibility/layout review on physical DTH hardware;
5. Compose UI tests and screenshot/visual-regression coverage for compact and expanded widths.

No merge, release, device deployment, staging action, or production action is authorized by this document.
