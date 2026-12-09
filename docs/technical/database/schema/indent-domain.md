# Domain Schema: Indent, Item, Stock, and Master Tables

Migration: `V2__create_indent_domain.sql` · Package: `com.indentia.backend.indent`

## Tables & Relationships
| Logical Name | SQL Table | Entity | Key Relationships |
|---|---|---|---|
| `ItemMaster` | `item_master` | `Item` | Referenced by `indent_details_master` (`RESTRICT`) and `stock_master` (`RESTRICT`) |
| `IndentTypeMaster` | `indent_type_master` | `IndentType` | Referenced by `indent_master` (`RESTRICT`) |
| `DepartmentMaster` | `department_master` | `Department` | Referenced by `indent_master` (`RESTRICT`) and `indent_details_master` (`RESTRICT`) |
| `IndentMaster` | `indent_master` | `Indent` | References `indent_type_master`, `department_master`; parent of `indent_details_master` (`CASCADE`) |
| `IndentDetailsMaster` | `indent_details_master` | `IndentDetail` | References `indent_master` (`CASCADE`), `item_master` (`RESTRICT`), `department_master` (`RESTRICT`) |
| `StockMaster` | `stock_master` | `Stock` | `item_code` unique FK to `item_master(item_code)` (`RESTRICT`) |
| `IndentNumberCounter` | `indent_number_counter` | *(technical table)* | `counter_date` PK, atomic `last_value` counter |

## Code & Number Generation
- **Item codes (`ITM-000001`):** Generated atomically via PostgreSQL sequence `seq_item_code` (`NumberingService.nextItemCode`).
- **Daily indent numbers (`IND-YYYYMMDD-####`):** `NumberingService.nextIndentNumber(date)` runs `INSERT INTO indent_number_counter (counter_date, last_value) VALUES (?, 1) ON CONFLICT (counter_date) DO UPDATE SET last_value = indent_number_counter.last_value + 1 RETURNING last_value` and **must run inside the transaction that saves the indent**: a rollback gives the number back (no gaps from failed creates). The prefix is `app.indent.indent-number-prefix`.
- **Preview:** `previewIndentNumber(date)` reads `last_value + 1` (0 if no row) and reserves nothing.
- The create is retried once if the unique key on `indent_number` is violated.

## Stock & Snapshot Behavior
- Live stock comes from a `StockProvider` (default `StockService`: item id → `item_master.item_code` → `stock_master`). It is read-only. A missing row is `null` ("Not available"); a database failure is `STOCK_UNAVAILABLE`.
- Create reads stock **before** its transaction. Submit re-reads stock for every line and overwrites `current_stock_at_entry`. Add line reads stock for that item.
- The snapshot column is `NOT NULL`, so an unknown stock is stored as `0.000` ([schema constraints](../../../product/decisions/schema-constraints.md)).
- `IndentDetail` snapshots `item_code`, `item_name`, `specification`, `drawing_number` from the item master; the unit is the line's own (validated against the active item units).
- Indent creation and submission **never** modify `stock_master` (BR-04).

## Lifecycle & Editable Fields
- Create gives a `DRAFT`, or `DRAFT` then `SUBMITTED` in one transaction when `submit=true` (needs create and submit permission). Date, time (business zone) and creator (lower-case email) are set by the server.
- **Write order** of every edit, submit and delete: load inside the view scope (`NOT_FOUND`) → authorize (`FORBIDDEN`) → `SELECT … FOR UPDATE` → not a Draft (`NOT_EDITABLE`) → version mismatch (`VERSION_CONFLICT`) → change → touch the header. `NOT_EDITABLE` wins over `VERSION_CONFLICT`. See [ADR 0016](../../adr/0016-write-lock-rereads-the-row.md).
- **Version token:** `indent_master.updated_at` as ISO-8601 UTC with six fractional digits ([ADR 0010](../../adr/0010-version-token-from-updated-at.md)). `Indent.markUpdated` guarantees it moves forward on every write; Hibernate no longer updates the column by itself.
- **Editable in `DRAFT`:** remark; per line `purpose`, `required_quantity` (`> 0`, max 12 integer and 3 decimal digits), `required_date` (not before the indent date), `unit`, `department`; adding a line (duplicate rule) and removing a line (never the last: `INDENT_EMPTY`).
- **Immutable:** number, type, date, time, header department, creator, status, and a line's item and snapshots.
- **Submitted indents** are read-only for everyone, including Admin.
- **Delete** is a hard delete of a Draft (cascade to lines); a Submitted indent gives `NOT_EDITABLE`. Numbers are never reused.
- Line numbers are the 1-based position by `id`; `submittedAt` = `updated_at` of a Submitted indent.
- Transitions are logged as `indent_status number=… from=… to=… actor=…` (no history table).

## Unresolved Decisions
1. **Master data:** departments, indent types and items are sample data in dev/test only; production values await the company ([open decisions](../../../product/decisions/open-decisions.md)).
2. **Permission matrix and timezone** are PROVISIONAL (open decisions 11 and 12).
