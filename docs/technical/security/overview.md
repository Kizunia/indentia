# Security overview

| Aspect | Choice |
|---|---|
| Authentication | Email and password at `POST /api/auth/login` → JWT access token |
| Token | HS256-signed JWT, 60 min, no refresh token ([ADR 0002](../adr/0002-jwt-hs256-access-token-only.md)) |
| Sessions | Stateless. No server session, no cookies. |
| CSRF | Disabled. This is safe because tokens are sent in the `Authorization` header, not cookies. |
| CORS | Allowed origins from `CORS_ALLOWED_ORIGINS` (default `http://localhost:3000`; patterns allowed, `*` opens it to any origin) |
| Passwords | Delegating encoder, BCrypt by default (stored with a `{bcrypt}` prefix) |
| Authorization | Role-based, one role per user ([ADR 0003](../adr/0003-role-as-varchar-column.md)) |
| Errors | 401 and 403 returned as ProblemDetail JSON |
| HTTP Basic / form login | Disabled |

## Threat notes
- **The JWT secret is critical.** Anyone with it can forge tokens. Keep it in `.env` or a secret store, and rotate it if it leaks; rotating signs everyone out.
- **There is no token revocation** before expiry. Keep the expiry short.
- **Demo users have known passwords.** Seeding runs only in the `dev` and `test` profiles. The `prod` profile never seeds, even with `APP_SEED_ENABLED=true`.
- **The API docs are public** in every profile. See [OpenAPI](../api/openapi.md#security-note) for how to turn them off in prod.

Details: [hardening checklist](hardening.md) · [authentication](authentication.md) · [jwt](jwt.md) · [authorization](authorization.md)
