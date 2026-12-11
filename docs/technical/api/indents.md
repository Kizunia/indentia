# Indents API

All routes need a Bearer token ([auth](auth.md)). Errors are always a ProblemDetail ([error handling](error-handling.md)). The server owns number, date, time, creator, status and stock; unknown request fields are rejected with `400`.

`version` is the concurrency token returned with every indent (`updated_at`, ISO UTC, 6 decimals). Send it back on every change; a stale one gives `409 VERSION_CONFLICT`.

| Route | Needs | Success |
|---|---|---|
| `GET /api/indents` | view | 200 page |
| `GET /api/indents/creators` | view | 200 |
| `GET /api/indents/next-number` | create | 200 (a preview, reserves nothing) |
| `POST /api/indents` | create (+ submit if `submit:true`) | 201 + `Location` |
| `GET /api/indents/{number}` | view | 200 |
| `PATCH /api/indents/{number}` | edit | 200 |
| `POST /api/indents/{number}/items` | edit | 200 |
| `PATCH /api/indents/{number}/items/{lineId}` | edit | 200 |
| `DELETE /api/indents/{number}/items/{lineId}?version=` | edit | 200 |
| `POST /api/indents/{number}/submit` | submit | 200 |
| `DELETE /api/indents/{number}?version=` | delete | 204 |

Rules: an indent outside the user's scope is `404 NOT_FOUND`; a visible one with a disallowed action is `403 FORBIDDEN`; a Submitted indent gives `409 NOT_EDITABLE` before `VERSION_CONFLICT`. Roles and scopes: [permissions](../product/rules/roles-and-permissions.md) (provisional).

## `GET /api/indents`
Query (all optional, combined with AND): `search` (partial number, exact match listed first on page 1), `indentTypeId`, `departmentId`, `status` (`DRAFT` | `SUBMITTED`), `createdBy` (email), `date`, `dateFrom`, `dateTo`, `size` (10, 20 or 50; default 10, anything else is 400), `page` (from 1; newest first).
```json
{ "items": [ { "indentNumber": "IND-20261209-0001", "version": "2026-12-09T10:00:00.123456Z",
    "indentType": { "id": 1, "code": "GENERAL", "name": "General" },
    "department": { "id": 1, "code": "PRODUCTION", "name": "Production" },
    "status": { "code": "DRAFT", "name": "Draft", "isEditable": true },
    "indentDate": "2026-12-09", "indentTime": "15:30:00",
    "createdBy": { "id": "amit.patil@ex.com", "name": "Amit Patil" },
    "remark": null, "itemCount": 2, "createdAt": "2026-12-09T10:00:00Z", "submittedAt": null,
    "permissions": { "canEdit": true, "canSubmit": true, "canDelete": true, "canPrint": true } } ],
  "total": 1, "page": 1, "pageSize": 10 }
```

## `POST /api/indents`
```json
{ "indentTypeId": 1, "departmentId": 1, "remark": "For the line", "submit": false,
  "items": [ { "itemId": 7, "departmentId": 1, "purpose": "Spares", "requiredQuantity": "12.5",
               "unit": "NOS", "requiredDate": "2026-12-20" } ] }
```
`201` returns the detail (header fields as above plus `items`), with `Location: /api/indents/IND-20261209-0001`. Each line has `id`, `lineNumber`, `itemId`, `itemCode`, `itemName`, `specification`, `drawingNumber`, `department`, `purpose`, `currentStock` (a string such as `"40.000"` or `null`), `stockCheckedAt`, `requiredQuantity` (`"12.500"`), `unit`, `requiredDate`.

Errors: `400 INDENT_EMPTY` (no items), `400 VALIDATION_FAILED` (`fieldErrors` keyed by path, e.g. `items.0.requiredQuantity`), `409 DUPLICATE_ITEM`.

## Changing a Draft
```json
PATCH  /api/indents/{n}                  { "version": "...", "remark": "new" }
POST   /api/indents/{n}/items            { "version": "...", "line": { "itemId": 9, "requiredQuantity": "3", "unit": "NOS", "requiredDate": "2026-12-20" } }
PATCH  /api/indents/{n}/items/{lineId}   { "version": "...", "requiredQuantity": "7.5", "purpose": "x" }   // at least one field besides version
DELETE /api/indents/{n}/items/{lineId}?version=...                                                         // the last line: 400 INDENT_EMPTY
POST   /api/indents/{n}/submit           { "version": "..." }                                              // re-reads stock for every line
DELETE /api/indents/{n}?version=...                                                                        // 204
```
Each change returns the full detail with the new `version`. A missing `version` is `400 VALIDATION_FAILED`.

## Example error
```json
{ "type": "about:blank", "title": "Indent was changed", "status": 409,
  "detail": "This indent was changed by someone else. Reload to see the latest version.",
  "instance": "/api/indents/IND-20261209-0001", "code": "VERSION_CONFLICT",
  "requestId": "0c09ee2c-54ba-4731-b963-a6f905756beb" }
```

## Try it
```bash
TOKEN=$(curl -s localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"amit.patil@ex.com","password":"Emp1@1234"}' | jq -r .accessToken)
curl -s localhost:8080/api/indents -H "Authorization: Bearer $TOKEN"
```
