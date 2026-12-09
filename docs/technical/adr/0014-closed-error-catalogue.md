# 0014. The closed error catalogue also covers framework errors
- Status: Accepted
- Date: 2026-12-09

## Context
[ADR 0009](0009-error-model.md) defines 11 error codes. Spring also raises errors that no feature throws: unknown routes, wrong methods, unreadable bodies, unknown JSON fields, type mismatches.

## Decision
`GlobalExceptionHandler` extends `ResponseEntityExceptionHandler` and maps every framework error into the existing catalogue: 404 and 405 become `NOT_FOUND`, other 4xx become `VALIDATION_FAILED` (unknown JSON fields report "This field is not allowed."), 5xx become `INTERNAL`. Jackson is configured to reject unknown properties. Exceptions never expose internal messages; `AppException` keeps its message for logs only.

## Consequences
- Clients see one error shape and one code set, whatever failed.
- No new codes appear without a plan change.
- `ResourceNotFoundException` and `BusinessRuleException` were transitional subclasses of `AppException`; Phase 2 removed them. Services throw `AppException` directly.
