# Authorization

Two layers. Coarse route rules live in `security.SecurityConfig` (first match wins). Per-Indent rules live in `indent.access` (Phase 1).

| Route | Access |
|---|---|
| `POST /api/auth/login` | Public |
| `GET/POST /api/dev/session` | Public, but exists only in dev/test profiles |
| `/actuator/health/**` | Public |
| `/swagger-ui.html`, `/swagger-ui/**`, `/v3/api-docs/**` | Public ([OpenAPI](../api/openapi.md)) |
| `/api/admin/**`, `/api/demo/admin` | ADMIN |
| `/api/demo/approver` | APPROVER, ADMIN |
| `/api/demo/store` | STORE_KEEPER, ADMIN |
| Everything else | Any authenticated user |

## Per-Indent access (`indent.access`)
| Class | Job |
|---|---|
| `Action` | VIEW, CREATE, EDIT, SUBMIT, DELETE, EXPORT, PRINT |
| `Scope` | NONE < OWN < DEPARTMENT < ALL |
| `PermissionMatrix` | Role → action → scope table (provisional, see [roles](../../product/rules/roles-and-permissions.md)) |
| `AccessPolicy` | `scopeFor`, `can`, `authorize`, `allowedActions`, `permissionsFor` |
| `IndentScopeSpecs` | Turns a scope into a JPA Specification so out-of-scope rows are never read |

`authorize` throws `NOT_FOUND` when the Indent is outside the view scope and `FORBIDDEN` when it is visible but the action is not allowed. `AccessPolicy` takes a `CurrentUser` and an `AuthorizableIndent`, so it does not depend on the entity.

## Conventions for new features
- Controllers resolve `CurrentUser` as a parameter (`CurrentUserArgumentResolver`); never read the security context by hand.
- Put ownership, department and status rules in the service layer through `AccessPolicy`, not just the UI.
