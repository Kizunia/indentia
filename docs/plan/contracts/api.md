# API contract

> Part of the [implementation plan](../README.md). Source of truth for the prototype is `indent-edi/` (read-only).


Conventions: dates `YYYY-MM-DD`, times `HH:mm:ss`, instants ISO-8601 UTC; quantities are **strings** with 3 decimals; ids are integers (`Long`); an indent is addressed by `indentNumber`; `version` is the token string from `reference/schema-mapping.md`; request bodies are strict (unknown fields → `VALIDATION_FAILED`; set Jackson `FAIL_ON_UNKNOWN_PROPERTIES` for the API). Every endpoint except login, health, docs and dev session requires a Bearer token.

**Shapes** (TypeScript notation; implement as Java records):

```ts
type Ref = { id: number; code: string; name: string };               // department: code=department_code; indent type: code=name
type StatusRef = { code: "DRAFT" | "SUBMITTED"; name: string; isEditable: boolean };
type Line = {
  id: number; lineNumber: number; itemId: number;
  itemCode: string; itemName: string; specification: string | null; drawingNumber: string | null;
  department: Ref; purpose: string | null;
  currentStock: string | null; stockCheckedAt: string | null;       // snapshot; stockCheckedAt `reference/schema-mapping.md`
  requiredQuantity: string; unit: string; requiredDate: string;
};
type IndentSummary = {
  indentNumber: string; version: string;
  indentType: Ref; department: Ref; status: StatusRef;
  indentDate: string; indentTime: string; createdBy: { id: string /*email*/; name: string };
  remark: string | null; itemCount: number; createdAt: string; submittedAt: string | null;
  permissions: { canEdit: boolean; canSubmit: boolean; canDelete: boolean; canPrint: boolean };
};
type IndentDetail = IndentSummary & { items: Line[] };
type IndentPage = { items: IndentSummary[]; total: number; page: number; pageSize: 10 | 20 | 50 };
type ItemOption = { id: number; itemCode: string; itemName: string; specification: string | null; drawingNumber: string | null; defaultUnit: string | null };
type StockEntry = { itemId: number; quantity: string | null; updatedAt: string | null };   // null = "Not available"
type Meta = { departments: Ref[]; indentTypes: Ref[]; units: string[]; statuses: StatusRef[];
              settings: { appTimezone: string; allowDuplicateItems: boolean; today: string } };
```

**Endpoints:**

| Method and path | Permission | Request | Response |
|---|---|---|---|
| `POST /api/auth/login` | public | `{email, password}` | `{accessToken, tokenType, expiresAt}` (existing) |
| `GET /api/auth/me` | signed in | | existing, plus `departmentId` |
| `GET /api/me` | signed in | | `{ user: {id: email, name, roles: [role], departmentId}, actions: ["indent.view", …] }` |
| `GET /api/dev/session` | public, **dev/test profile only** (404 otherwise) | optional Bearer | `{ users: [{id, name /*switcher label*/}], currentUserId }` |
| `POST /api/dev/session` | public, dev/test only | `{userId}` | token response (as login) |
| `GET /api/meta` | `indent.view` | | `Meta` (active masters only) |
| `GET /api/indents` | `indent.view` (scope) | query: `search, indentTypeId, departmentId, status, createdBy, date, dateFrom, dateTo, page` (1-based), `size` (10, 20 or 50; default 10) | `IndentPage`, ordered `indent_date DESC, id DESC`, exact number match first on page 1 |
| `GET /api/indents/creators` | `indent.view` | | `{ creators: [{id: email, name}] }`, distinct within the view scope, sorted by name |
| `GET /api/indents/next-number` | `indent.create` | | `{ expectedNumber, indentDate, indentTime }` (server clock, business zone) |
| `POST /api/indents` | `indent.create` (+ `indent.submit` if `submit`) | `{ indentTypeId, departmentId, remark?, submit?, items: [{ itemId, departmentId?, purpose?, requiredQuantity, unit, requiredDate }] }` | `201` + `Location`, `IndentDetail` |
| `GET /api/indents/{indentNumber}` | `indent.view` (scope) | | `IndentDetail` |
| `PATCH /api/indents/{indentNumber}` | `indent.edit` | `{ version, remark }` | `IndentDetail` |
| `POST /api/indents/{indentNumber}/items` | `indent.edit` | `{ version, line: {itemId, departmentId?, purpose?, requiredQuantity, unit, requiredDate} }` | `IndentDetail` |
| `PATCH /api/indents/{indentNumber}/items/{lineId}` | `indent.edit` | `{ version, purpose?, requiredQuantity?, requiredDate?, unit?, departmentId? }` (at least one) | `IndentDetail` |
| `DELETE /api/indents/{indentNumber}/items/{lineId}?version=` | `indent.edit` | | `IndentDetail` |
| `POST /api/indents/{indentNumber}/submit` | `indent.submit` | `{ version }` | `IndentDetail` (re-reads and stores stock on every line) |
| `DELETE /api/indents/{indentNumber}?version=` | `indent.delete` | | `204` |
| `GET /api/items?q=&field=name\|code` | `indent.create` or `indent.edit` | | `{ items: ItemOption[], hasMore }` (max 20) |
| `GET /api/stock?itemIds=1,2,3` | `indent.create` or `indent.edit` | max 200 ids | `{ stock: StockEntry[] }` (one entry per requested id, in order) |
| `POST /api/indents/export` | `indent.export` (scope) | `{ indentNumbers: string[] }` or `{ mode: "filtered", filters: {…list filters…} }` | `.xlsx` stream, `Content-Disposition: attachment; filename="indents-YYYYMMDD-HHmm.xlsx"` |

