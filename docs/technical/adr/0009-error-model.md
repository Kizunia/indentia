# 0009. Error model: ProblemDetail with code, fieldErrors and requestId
- Status: Accepted
- Date: 2026-12-09

## Context
FR-22 forbids raw errors; Indentia already uses RFC 9457; the prototype uses stable error codes and messages.

## Decision
Responses are ProblemDetail plus `code`, `fieldErrors` (keyed by request path) and `requestId` (also `X-Request-Id`). The code list, HTTP statuses and user messages are copied from the prototype ([errors](../../plan/contracts/errors.md)). `AppException(ErrorCode)` replaces `BusinessRuleException`/`ResourceNotFoundException`. Unknown errors are logged and returned as INTERNAL.

## Consequences
The frontend's `apiFetch` parses ProblemDetail. Supersedes the error table in [error-handling](../api/error-handling.md) once implemented.
