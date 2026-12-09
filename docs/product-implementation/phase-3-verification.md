# Phase 3: verification

`./mvnw -Pquality verify`: **494 tests, 0 failures**, ArchUnit and Spotless clean.

## Tests added (package `indent.web`; own Spring context and database, `app.test.context=api`)
| Class | Covers |
|---|---|
| `IndentApiIntegrationTest` (9) | 401 on every route; meta, items, stock; create 201 + `Location`; 400 for invalid bodies and unknown fields (`status`, `createdBy`, `indentNumber`); `INDENT_EMPTY`; 403 for Purchase on every write; 404 for another user's or a missing indent; the whole Draft edit flow with `VERSION_CONFLICT`, `DUPLICATE_ITEM`, `NOT_EDITABLE` on every write after submit; delete 204; scoped list and creators; list filters and bad parameters. Every error asserts `code`, the catalogue `detail`, `requestId` and no exception text |
| `IndentExportIntegrationTest` (5) | Read back with POI: 20 headers in order, bold frozen header, autofilter, numeric/date/time cell types and `#,##0.000`, one row per line, filename pattern, formula guard (`'=1+1`), scope (404 for another user's indent), filtered export, empty filtered export, bad bodies, 401, and a 200 indents x 25 lines (5,000 rows) export in order |
| `RoleGatingIntegrationTest` | Purchase 403 / Admin 201 on `POST /api/indents`; `/api/admin/**` is ADMIN only |
| `ApiDocsIntegrationTest` | The new endpoints appear in `/v3/api-docs` |

`ErrorHandlingIntegrationTest` now uses `/api/admin/anything` for its 403 case.

## Exit gate: curl walkthrough (real `spring-boot:run`, PostgreSQL from compose)
- Employee: `GET /api/meta`, `/api/items`, `/api/stock`, create a Draft (201 + `Location`), add a line, duplicate add (`DUPLICATE_ITEM`), submit (stock stored), edit and delete after submit (`NOT_EDITABLE`), export own indent (`.xlsx`).
- Purchase: create and edit give 403; read the Employee's indent (`canEdit:false`), export it, `GET /api/me` lists only view, export and print.
- Admin: list, filtered export, create a Draft and delete it (204).
- No token gives 401. `/v3/api-docs` lists all 11 indent, item, stock and meta paths.
