# Stage 5 — Android correlation and support diagnostics

## Purpose

The Android client participates in the same `X-Correlation-ID` contract as the Cloud API and Admin Portal. Every Retrofit/OkHttp request receives an opaque correlation identifier before authentication is added.

The Cloud echoes the accepted identifier in the response. Android retains only the most recent valid opaque correlation identifier in process memory through `SupportCorrelationState` so a later support surface can display or copy it without retaining request payloads.

## Redaction and safety boundary

The interceptor does not log or persist:

- JWTs or other Authorization values;
- form answers;
- PDFs;
- signature images or Wacom evidence;
- biometric/signature payloads;
- request or response bodies; or
- tenant/customer identifiers.

The correlation ID contains no business data. It uses the Cloud-compatible 8–128 character ASCII alphabet and newly generated Android IDs are 32-character random UUID-derived hexadecimal values.

`SupportCorrelationState.latest()` is diagnostic metadata only. It is not authentication, authorization or legal evidence and must never be treated as proof of identity.

## Support procedure

When an Android operation fails and a support UI exposes the latest support code:

1. record that opaque support code and approximate UTC time;
2. do not collect the operator JWT, password, form answers, PDF or signature/evidence payload merely to correlate the request;
3. search Cloud structured logs by exact `CorrelationId`;
4. use normal authenticated domain records only after the request has been located; and
5. remember that offline work that has not yet attempted a Cloud request has no server correlation event yet.

## Formal Stage 5 boundary

This slice supplies Android -> Cloud propagation and a safe in-memory diagnostic hook. It does not claim formal Stage 5 cross-component observability. Android durable offline integrity/recovery remains a Stage 4 dependency, and end-to-end acceptance still requires Windows/agent, callbacks/database/audit correlation, a separately administered telemetry/SIEM destination and a representative cross-component trace test.
