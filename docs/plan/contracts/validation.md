# Validation

> Part of the [implementation plan](../README.md). Source of truth for the prototype is `indent-edi/` (read-only).


| Field | Rule |
|---|---|
| indentTypeId, departmentId (header) | required positive integer; exists **and** is active |
| remark | optional; control characters stripped; trimmed; max 16,383 chars; empty → null |
| items | at least 1 → else `INDENT_EMPTY` |
| line.itemId | required; an existing active item ("Select a valid item.") |
| line.departmentId | optional (defaults to the header department); exists and is active |
| line.purpose | optional text, max 16,383 |
| line.requiredQuantity | string `^\d{1,12}(\.\d{1,3})?$`, > 0 |
| line.unit | required; one of the active item units (`reference/schema-mapping.md`); max 30 |
| line.requiredDate | a valid calendar date, ≥ the indent date (create: today in the business zone; edit: the indent's own date) |
| duplicates | same `itemId` twice in an indent → `DUPLICATE_ITEM` unless `app.indent.allow-duplicate-items=true` |
| PATCH indent | `{version, remark}` only |
| PATCH line | any non-empty subset of purpose, requiredQuantity, requiredDate, unit, departmentId, plus version |
| list `search` | trimmed, max 30; `%`, `_` and `\` match literally; case-insensitive |
| list ids | positive integers; `status` ∈ {DRAFT, SUBMITTED}; `createdBy` max 255 |
| `date`, `dateFrom`, `dateTo` | valid dates; `dateFrom ≤ dateTo`. Future dates are rejected by the **list page** (message "Indent creation date cannot be in the future."), as in the prototype (change 09) |
| `page` | integer ≥ 1; an out-of-range page returns no items, with the totals |
| `size` | optional; 10, 20 or 50 (default 10), anything else is rejected ([ADR 0020](../../technical/adr/0020-selectable-page-size.md)) |
| item search `q` | max 100; `field` ∈ {name, code} |
| stock `itemIds` | 1..200 positive integers |

