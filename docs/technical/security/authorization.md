# Authorization

Rules live in `security.SecurityConfig`. The first match wins.

| Route | Access |
|---|---|
| `POST /api/auth/login` | Public |
| `/actuator/health/**` | Public |
| `/swagger-ui.html`, `/swagger-ui/**`, `/v3/api-docs/**` | Public ([OpenAPI](../api/openapi.md)) |
| `/api/admin/**`, `/api/demo/admin` | ADMIN |
| `/api/demo/approver` | APPROVER, ADMIN |
| `/api/demo/store` | STORE_KEEPER, ADMIN |
| Everything else | Any authenticated user |

## Method-level rules
`@EnableMethodSecurity` is on, so services can use `@PreAuthorize("hasRole('APPROVER')")` for finer rules, such as "only the creator can edit a Draft".

## Conventions for new features
- Put coarse rules (path → role) in `SecurityConfig`.
- Put ownership and status rules (own Indent, Draft-only) in the service layer, not just the UI.
