# Working with the V2 schema

> Part of the [implementation plan](../README.md). Source of truth for the prototype is `indent-edi/` (read-only).


## The V2 tables (read the SQL file itself as well)

`item_master` (item_code, item_name 150, specification TEXT, drawing_number 100, **unit VARCHAR(30) free text**, is_active), `indent_type_master` (**name only, no code**), `department_master` (department_code, department_name), `indent_master` (indent_number 30, indent_type_id, indent_date, indent_time, department_id NOT NULL, **created_by VARCHAR(150)**, remark TEXT, **status VARCHAR(20) CHECK IN ('DRAFT','SUBMITTED')**, created_at, updated_at), `indent_details_master` (indent_id, item_id, item_code, item_name, specification, drawing_number, department_id, purpose, **current_stock_at_entry NUMERIC(15,3) NOT NULL ≥ 0**, **required_quantity NUMERIC(15,3) > 0**, required_date, unit VARCHAR(30)), `stock_master` (item_code UNIQUE FK, current_quantity NUMERIC(15,3) NOT NULL DEFAULT 0 ≥ 0, updated_at), `indent_number_counter` (counter_date PK, last_value), sequence `seq_item_code`.

## `reference/schema-mapping.md` Mapping prototype concepts to V2 (the workarounds you must implement)

| Prototype concept | V2 reality | What to implement |
|---|---|---|
| `version` integer for optimistic locking (DEC-016) | No version column | **Version token = `indent_master.updated_at`** as an ISO-8601 UTC string with microseconds (e.g. `"2026-12-09T10:15:30.123456Z"`). Every write: lock the row (`findByIdForUpdate`, already exists), check status, compare tokens, then set `updatedAt` explicitly. Remove `@UpdateTimestamp` from `Indent.updatedAt` and add `Indent.markUpdated(Instant)`; set it from an injected `Clock`, truncated to microseconds. If the new value is not after the old one, use old + 1 µs. Every write (remark, add/patch/delete line, submit) must touch the header, even when only a detail row changes. API field name stays `version`, but its type is **string**. |
| `created_by_user_id` + `created_by_name` | `created_by VARCHAR(150)` only | Store the creator's **lower-case email** (unique, from the JWT `sub`). Ownership (`own` scope) compares emails. Display name: resolve `users.full_name` by email (one batched lookup per response), falling back to the email. The Created By filter value is the email. |
| `submitted_at` | No column | `submittedAt = status == SUBMITTED ? updatedAt : null`. This is exact, because a Submitted indent is never written again. |
| `line_number` + renumbering | No column | Order details by `id ASC`; `lineNumber` = 1-based position at read time. Hard-deleted lines and increasing ids give the same numbering the prototype shows. |
| `deleted_at` soft delete | No column | **Hard delete** of a Draft (cascade to details). The number is still never reused, because the counter only moves forward. |
| `indent_status_master` (statuses as data) | `status` enum, CHECK DRAFT/SUBMITTED | Java enum `IndentStatus {DRAFT("Draft", editable=true), SUBMITTED("Submitted", editable=false)}`. `/api/meta` returns `statuses: [{code, name, isEditable}]` from the enum. The list filter uses `status=<CODE>` instead of `statusId`. |
| `indent_status_history` | No table | Not stored. Log a structured INFO line per transition (indent number, from, to, actor email). |
| `unit_master` (id, code, name, symbol) | Free-text `unit` on item and detail | Units are **strings**. `meta.units` = distinct `unit` values of active items, sorted case-insensitively. A line's unit must be one of those values (otherwise `VALIDATION_FAILED`, "Select a valid unit."). `ItemOption.defaultUnit` = `item.unit`. |
| `number_sequence` INDENT, format `IND-000001` | `indent_number_counter` per day, format `IND-YYYYMMDD-####` | Use the existing daily counter (`CodeGeneratorService.generateIndentNumber`), with the prefix taken from config (default `IND-`). It is gap-free because the upsert runs inside the save transaction. Preview = `last_value + 1` for **today's** business date (0 if there is no row), formatted the same way; it reserves nothing. Retry the whole create once on a unique-number violation. |
| `current_stock_snapshot NULL` = "Not available" | `current_stock_at_entry NOT NULL` | Live lookups (`/api/stock`, the item form, the stock-change notices) still return `null` = "Not available" when there is no `stock_master` row. **Stored snapshots must be numeric**: store `0.000` when stock is unknown (see `reference/schema-mapping.md`). |
| `stock_checked_at` per line | No column | Not stored. Export column 17 "Stock Checked At" = the submission time for Submitted indents (submit re-reads all stock), empty for Drafts. |
| Quantity DECIMAL(18,4) | NUMERIC(15,3) | Max **3** decimals and **12** integer digits. Pattern `^\d{1,12}(\.\d{1,3})?$`, value > 0. Quantities cross the API as strings with 3 decimals (`"12.500"`). |
| `indent_type_master.code` | Name only | `Ref.code` for an indent type = its name. |
| Header department nullable | NOT NULL | Required by the form anyway (DEC-022). |
| New-item creation inside the save (DEC-025) | `seq_item_code` and `ItemService.createItem` exist | **Not exposed**: the current prototype UI removed "New item" (change 02). The create/add-line request accepts only `itemId`. |

## `reference/schema-mapping.md` Prototype features that are lost or changed because of the V2 schema

This is the complete list. It is also the answer to "what will not be of use if this schema is chosen". Each item must be written into `indentia/docs/product/decisions/schema-constraints.md` (new file) in Phase 1.

**Lost (not visible in today's UI, but gone):**

1. **Status history and audit trail** (`indent_status_history`: who moved an indent from which status to which, when, and from which source). Only a log line remains.
2. **Soft delete.** Deleted Drafts are physically removed, so there is no DB-level recovery or audit of deleted indents (the prototype hid them with `deleted_at`).
3. **Statuses as data.** The approval team cannot add statuses (Pending Approval, Approved, Rejected, Cancelled) without a migration, because of the CHECK constraint. The prototype's sample seed showed indents in those four statuses and the status filter listed them; the final product shows only Draft and Submitted. The badge colours for those statuses stay in CSS, unused.
4. **Audit columns** `updated_by_user_id`, `submitted_by_user_id`, `deleted_by_user_id`, and line-level `created_by`/`updated_by`. None is shown in the prototype UI.
5. **Creator name snapshot.** The prototype froze the creator's name on the indent. Now the name is read live from `users.full_name`; if a user is renamed, old indents show the new name, and a deleted user shows as their email.
6. **New-item creation path** in the API (already removed from the prototype UI by change 02).

**Changed (visible to users):**

7. **Indent Number format:** `IND-YYYYMMDD-####` (daily counter, e.g. `IND-20261209-0003`) instead of `IND-000001`. Uniqueness, read-only, server-assigned, gap-free and the "Expected …" preview all still work. The search placeholder changes from `e.g. IND-000124` to `e.g. IND-20261209-0001`.
8. **Quantity precision:** at most 3 decimal places instead of 4. The message becomes "Enter a quantity greater than 0 (up to 3 decimal places)."
9. **"Not available" stock in saved indents:** when an item has no stock row at save or submit time, the saved line stores `0`, so the detail page, print and Excel show `0` for that line instead of "Not available". The live stock shown while entering items still says "Not available". In practice every item created through Indentia gets a stock row, so this affects only items inserted outside the app.
10. **"Stock Checked At" export column** is filled only for Submitted indents (the submission time), empty for Drafts.
11. **Units** have no separate symbol: the unit text (for example `Kg`) is shown everywhere.

**Preserved through workarounds** (must behave exactly like the prototype): optimistic locking and the "changed by someone else / Reload" dialog, line numbers 1..n, "own" and "department" permission scopes, the Created By filter, Submitted At on the detail page, the unit dropdowns, the status filter and badges, the number preview, deleted indents never reappearing, and numbers never being reused.

## `reference/schema-mapping.md` The one migration: `V4__add_user_department.sql`

The Department Head scope and the default department on the Create form need a department per user. `users` is the auth module's table (not the domain schema), so this is the single schema addition:

```sql
-- V4: department of a user (prototype permission scope "department", default header department).
ALTER TABLE users ADD COLUMN department_id BIGINT;
ALTER TABLE users ADD CONSTRAINT fk_users_department
    FOREIGN KEY (department_id) REFERENCES department_master (id) ON DELETE RESTRICT;
CREATE INDEX ix_users_department_id ON users (department_id);
```

**Fallback if the product owner rejects V4:** a typed config map `app.security.user-departments` (email → department code) in `IndentProperties`, resolved when the token is issued. Ask before using the fallback.

---

