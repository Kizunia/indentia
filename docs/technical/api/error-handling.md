# Error handling

Every error is an [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) **ProblemDetail** (`application/problem+json`):

```json
{
  "title": "Validation failed",
  "status": 400,
  "detail": "One or more fields are invalid.",
  "instance": "/api/dev/session",
  "code": "VALIDATION_FAILED",
  "fieldErrors": { "userId": "Select a valid user." },
  "requestId": "3f2a..."
}
```

`type` is omitted when it would be `about:blank`. `fieldErrors` is present only when non-empty. `requestId` echoes the `X-Request-Id` response header (see below). The contract is [errors](../../plan/contracts/errors.md); the decision is [ADR 0009](../adr/0009-error-model.md) and [ADR 0014](../adr/0014-closed-error-catalogue.md).

## Code catalogue
Closed set of 11 codes in `common.exception.ErrorCode`, each with status, title and a fixed message. Clients branch on `code`, never on text. Exceptions never put internal messages in the response.

## Where errors are mapped
| Source | Result |
|---|---|
| `AppException` (carries an `ErrorCode`, optional field errors) | its code and status |
| Bean validation (body, params, method) | 400 `VALIDATION_FAILED` with `fieldErrors` (`items[0].x` is reported as `items.0.x`) |
| Unreadable JSON, unknown field, wrong type, missing parameter | 400 `VALIDATION_FAILED` ("This field is not allowed." for unknown fields) |
| `AuthenticationException`, no or bad token | 401 `UNAUTHENTICATED` |
| `AccessDeniedException`, wrong role | 403 `FORBIDDEN` |
| Unknown route (404) or method (405) | `NOT_FOUND` |
| Anything else unhandled | 500 `INTERNAL`, logged with stack trace, generic message to the client |

Security-filter errors go `ProblemDetailSecurityHandler` → `GlobalExceptionHandler`, so they share the same shape.

## Request id
`common.web.RequestIdFilter` (highest precedence) reads `X-Request-Id` if it matches `[A-Za-z0-9._-]{1,64}`, otherwise generates a UUID. It sets the response header and the MDC key `requestId`, which the log pattern prints.

## Adding an error
Add a constant to `ErrorCode` only through a plan change (the catalogue is closed). Throw `AppException` from the service layer; do not add handlers.
