# API conventions

- **Base path:** `/api/<feature>`, using plural nouns: `/api/indents`, `/api/items`.
- **Versioning:** none for now. Add `/api/v2` only for breaking changes.
- **Format:** JSON with camelCase fields. Timestamps are ISO-8601 in UTC (`2026-12-08T06:45:41Z`).
- **Auth:** `Authorization: Bearer <token>` on every non-public endpoint.
- **Status codes:**

| Code | When |
|---|---|
| 200 | OK (read, update) |
| 201 | Created (also return a `Location` header) |
| 204 | Deleted, no body |
| 400 | Validation failed |
| 401 | Missing, invalid or expired token; bad credentials |
| 403 | Authenticated but not allowed |
| 404 | Resource not found |
| 409 | Conflict (duplicate, wrong state) |

- **Pagination (planned):** `?page=0&size=10&sort=createdAt,desc`, returning Spring `Page`-style metadata.
- **Errors:** always a ProblemDetail. See [error-handling](error-handling.md).
