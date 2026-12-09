# Demo API (role-gated samples)

Shows the authorization pattern. **Delete `demo/` once real features exist.**

| Endpoint | Allowed roles |
|---|---|
| `GET /api/demo/user` | Any authenticated user |
| `GET /api/demo/admin` | ADMIN |
| `GET /api/demo/approver` | APPROVER, ADMIN |
| `GET /api/demo/store` | STORE_KEEPER, ADMIN |

**200 response:**
```json
{ "requires": "ADMIN", "user": "admin@ex.com", "roles": ["ROLE_ADMIN"] }
```
A disallowed role gets 403.

The demo gates use the legacy roles (`APPROVER`, `STORE_KEEPER`), which no seeded user holds any more, so only ADMIN passes them.
