# Schema constraints (merged V2 schema vs prototype)

Decision: keep the merged V2 domain schema unchanged (only `V4__add_user_department.sql` touches `users`). See [ADR 0007](../../technical/adr/0007-prototype-parity-is-the-contract.md).


Complete list of prototype features lost or changed because the merged V2 schema is kept. Workarounds: [schema mapping](../../plan/reference/schema-mapping.md).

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

