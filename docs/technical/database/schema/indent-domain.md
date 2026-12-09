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
- **Item codes (`ITM-000001`):** Generated atomically via PostgreSQL sequence `seq_item_code` (`SELECT nextval('seq_item_code')`).
- **Daily indent numbers (`IND-YYYYMMDD-####`):** Generated atomically per `indent_date` using `INSERT INTO indent_number_counter (counter_date, last_value) VALUES (?, 1) ON CONFLICT (counter_date) DO UPDATE SET last_value = indent_number_counter.last_value + 1 RETURNING last_value`.

## Stock & Snapshot Behavior
- Creating an `Item` initializes a `Stock` row with `current_quantity = 0.000` in the same transaction.
- An item without a `stock_master` row is treated as having `0` stock.
- `IndentDetail` snapshots all five `ItemMaster` attributes (`item_code`, `item_name`, `specification`, `drawing_number`, `unit`) plus `current_stock_at_entry` so later `ItemMaster` updates do not rewrite historical indents.
- Indent creation and submission **never** modify `stock_master`.

## Lifecycle & Editable Fields
- New indents start in `DRAFT` status; `submitIndent` transitions `DRAFT` → `SUBMITTED` under a pessimistic write lock (`SELECT ... FOR UPDATE`).
- **Editable in `DRAFT`:** Detail-level `purpose`, `required_quantity` (`> 0`, max 3 decimal places), `required_date`, and `unit` (changes only the detail snapshot, not `item_master`), plus adding/removing details (except the last detail row).
- **Immutable after creation:** Indent header fields (`indent_number`, `indent_type_id`, `indent_date`, `indent_time`, `department_id`, `created_by`, `remark`).
- **Submitted indents:** Cannot be edited, cannot add/remove details, and cannot be re-submitted.

## Unresolved Decisions
1. **Master seed data:** `indent_type_master` and `department_master` have no confirmed company values yet; no seed rows were fabricated in V2.
2. **Submitted indent deletion:** `IndentService.deleteIndent` currently allows hard deletion (cascading to `indent_details_master`) for both `DRAFT` and `SUBMITTED` indents pending final company confirmation.
