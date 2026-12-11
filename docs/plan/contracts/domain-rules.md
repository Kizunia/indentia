# Domain rules

> Part of the [implementation plan](../README.md). Source of truth for the prototype is `indent-edi/` (read-only).


- Lifecycle: create → DRAFT (or DRAFT + SUBMITTED in one transaction when `submit=true`, which needs both create and submit permission); DRAFT → SUBMITTED via submit; DRAFT → deleted. Nothing else. A Submitted indent is read-only for everyone, including Admin.
- Editable in Draft: remark; per line: purpose, requiredQuantity, requiredDate, unit, department; add a line; remove a line (never the last one → `INDENT_EMPTY`, checked after the row lock). Immutable: number, type, date, time, header department, created by, status, and a line's item and its snapshots.
- Every write order: load within the view scope (`NOT_FOUND`) → authorize the action on the indent (`FORBIDDEN`) → `SELECT … FOR UPDATE` → status not DRAFT → `NOT_EDITABLE` → version mismatch → `VERSION_CONFLICT` → change → `markUpdated`.
- Create transaction: validate the masters → build the lines (snapshots from the item master; stock from StockProvider, read **before** the transaction, never from the client) → **allocate the number last** → insert. If `submit`, set SUBMITTED in the same transaction. On a unique-number violation, retry the whole create once.
- Submit: re-read stock for all lines first, then in the transaction set SUBMITTED and overwrite each line's `current_stock_at_entry` (unknown → 0).
- Add line: stock read for that item, line inserted, header touched.
- Indent date and time = now in `app.indent.timezone` (default `Asia/Kolkata`, PROVISIONAL), never from the client. The JVM runs in UTC; `java.time.ZoneId` conversions happen only in one helper (`BusinessClock`).
- Creating or submitting an indent never writes `stock_master` (BR-04). StockProvider is read-only.
- List: the filters combine (AND). The department filter = header OR any line. `date` = exact; `dateFrom`/`dateTo` inclusive. Search = exact match first on page 1, then `ILIKE %term%` (escaped), ordered `indent_date DESC, id DESC`; the paging counts the combined set (copy the offset logic of `listIndents` in `indent-edi/client/lib/services/indents.ts`). Page size is 10 by default; the user can choose 20 or 50 ([ADR 0020](../../technical/adr/0020-selectable-page-size.md)).
- Item search (DEC-025, DEC-027, change 01): active items only; `startsWith` matches first, then `contains`; `field=name` matches names only, ordered by name then id; `field=code` matches codes only, ordered by code then id; no field matches both, ordered by name; max 20 plus `hasMore`; empty `q` returns the first 20.

