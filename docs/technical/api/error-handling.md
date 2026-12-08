# Error handling

Every error is an [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) **ProblemDetail** (`application/problem+json`):

```json
{
  "type": "about:blank",
  "title": "Unauthorized",
  "status": 401,
  "detail": "Authentication failed or is required",
  "instance": "/api/auth/login"
}
```

## Where errors are mapped
| Source | Handler | Status |
|---|---|---|
| Bean validation (`@Valid`) | `ResponseEntityExceptionHandler` (base class) | 400 |
| `AuthenticationException` | `GlobalExceptionHandler` | 401 |
| `AccessDeniedException` | `GlobalExceptionHandler` | 403 |
| `ResourceNotFoundException` | `GlobalExceptionHandler` | 404 |
| Security filter chain (no or bad token, wrong role) | `ProblemDetailSecurityHandler` → `GlobalExceptionHandler` | 401 / 403 |

## Adding an error type
Create an exception in `common/exception/`, add an `@ExceptionHandler` to `GlobalExceptionHandler`, and add a row to the table above.
