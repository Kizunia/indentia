# Phase 1: platform

## Error model ([ADR 0009](../technical/adr/0009-error-model.md), [0014](../technical/adr/0014-closed-error-catalogue.md))
- `ErrorCode`: the 11 codes with status, title and message taken from the contract.
- `AppException` (code, field errors; internal message is log-only). `BusinessRuleException` and `ResourceNotFoundException` were transitional subclasses; Phase 2 removed them.
- `GlobalExceptionHandler` + `ProblemDetails` builder: every framework and application error becomes `code`, `fieldErrors`, `requestId`. Unknown JSON fields are rejected (`fail-on-unknown-properties`).
- `RequestIdFilter`: accepts a valid `X-Request-Id` or generates a UUID; response header and MDC `requestId`; the log pattern prints it.

## Configuration
- `IndentProperties` (`app.indent.*`), validated at startup; an invalid `APP_TIMEZONE` fails with a message naming the variable.
- `ClockConfig` (UTC `Clock` bean) and `BusinessClock` (`today()`, `nowTime()`, `fileStamp()`, `now()`) in the configured zone.
- `CodeGeneratorService` now reads the Indent number prefix from `IndentProperties`.
- `.env.example` mirrors `APP_TIMEZONE`, `ALLOW_DUPLICATE_ITEMS`, `INDENT_NUMBER_PREFIX`.
