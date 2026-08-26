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

Additional activity/screen surfaces include login, form preview, submission receipt, PDF preview, Wacom signature capture, and signing-job/PDF activity flows.

## Product journey

The current supported product journey is preserved:

1. Sign in with organisation, username, and password.
2. Enter the work home and choose a form or an existing signing job.
3. Complete the relevant form/signing flow.
4. Capture handwritten signature evidence through the existing Wacom integration where required.
5. Review and submit through the existing repository and API paths.
6. Use Drafts and Pending Sync for local/offline work.
7. Use Submission History for server submission records returned by the backend.
8. When a direct form submission cannot reach the backend and the repository returns `SavedOffline`, the receipt identifies the record as local and directs the operator toward later sync rather than presenting it as a server success.

This UI batch does not redefine server job states, retry rules, or offline delivery semantics.

## Current Stage 7 UI coverage

The Stage 7 branch now provides structural/adaptive treatment for these major journeys:

- login;
- Form Selection / work home;
- Drafts;
- Pending Sync;
- Submission History;
- Dynamic Form;
- review-before-submit;
- submission receipt.

The remaining major exception is Signing Jobs. Its legacy queue/activity presentation is still coupled to the authoritative Stage 4 job-state, retry, replay, conflict, and delivery contract. That surface must consume the accepted workflow contract rather than legitimizing a provisional state machine through UI work.

## Adaptive layout foundation

The shared UI defines explicit layout thresholds rather than allowing tablet screens to stretch indefinitely:

- compact/mobile: existing single-column flow;
- expanded: 840 dp and wider;
- wide: 1100 dp and wider;
- general content cap: 1180 dp;
- login content cap: 640 dp.

The Form Selection/work-home screen uses the expanded layout to place the work menu and form search side by side and present matching forms in a two-column grid. Compact widths remain single-column.

The login journey uses the same bounded adaptive container, including scroll, keyboard/IME padding, and navigation-bar padding, so the fields remain usable without becoming excessively wide on a DTH-class display.

Drafts uses a bounded lazy-list workspace and presents draft cards in two columns at expanded widths. Pending Sync uses the adaptive list shell and places sync controls and search/filter controls side by side on expanded widths without changing sync-state meanings.

Submission History uses the adaptive list shell, keeps compact widths single-column, and presents server-record cards in two columns on expanded widths. Initial load failure is separate from refresh failure so an unsuccessful refresh does not erase already displayed records.

Dynamic Form and review-before-submit use the shared bounded scroll container so long forms remain readable on tablet widths without changing validation, draft, Wacom capture, repository, or submission behavior.

## Truthful presentation corrections

This Stage 7 branch also removes presentation claims that were stronger than the available state/evidence:

- an offline `SavedOffline` submission is no longer described as successfully submitted to the backend;
- a server PDF action is not presented as available for a local-only submission ID before sync;
- Submission History no longer labels every record `PDF Ready` before PDF retrieval is attempted;
- Dynamic Form no longer exposes developer build instructions such as editing `local.properties` to a field operator;
- generic `Secure Form` and `secure signature` wording is removed where the screen itself does not establish that claim;
- review-before-submit explains that submission may be saved locally for later sync if the backend is unavailable;
- non-interactive status labels use static status presentation rather than no-op clickable chips.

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

## Remaining Android UI gates

The remaining work is no longer a generic tablet-layout backlog. The material gates are:

1. accept the authoritative Stage 4 signing-job state, delivery, retry, replay, and conflict contract;
2. apply that accepted contract to the legacy Signing Jobs queue/activity presentation and allowed actions;
3. complete independent review, including the still-open Stage-1 Android security dependency;
4. verify the final UI head on physical DTH hardware for layout, keyboard/input, accessibility, signature-capture handoff, review, receipt, Drafts, Pending Sync, and Submission History;
5. add Compose UI and screenshot/visual-regression coverage for compact and expanded widths where that coverage is required by the final Stage 7 acceptance gate.

No merge, release, device deployment, staging action, or production action is authorized by this document.
