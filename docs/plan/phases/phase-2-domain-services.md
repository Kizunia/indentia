# Phase 2: Domain services

> Part of the [implementation plan](../README.md). Source of truth for the prototype is `indent-edi/` (read-only).


**Goal:** every rule of `contracts/domain-rules.md` lives in services and is proven by integration tests. No controllers yet, except `/api/me`.

Tasks:

1. **Entity adjustments (no schema change):** `Indent`: remove `@UpdateTimestamp`, add `markUpdated(Instant)`, keep `@CreationTimestamp`; keep the `remark` setter for Draft edits; `submit()` stays. `IndentDetail`: add a setter used by submit to refresh `currentStockAtEntry`. Hibernate `ddl-auto=validate` must still pass.
2. **Repositories:** `IndentRepository extends JpaSpecificationExecutor<Indent>`; `findByIndentNumber`; a fetch-graph detail load; `ItemRepository` queries for startsWith/contains by name or code (ILIKE with `ESCAPE '\'`), and `findDistinctActiveUnits()`; `StockRepository.findAllByItemCodeIn`; `DepartmentRepository`/`IndentTypeRepository` active lists; an `indent_number_counter` read for the preview (native query).
3. **NumberingService** (adapted `CodeGeneratorService`): `nextIndentNumber(LocalDate)` with the configured prefix, `previewIndentNumber(LocalDate)` (read-only).
4. **StockService as StockProvider:** an interface `StockProvider { Map<Long, StockEntry> getStock(Collection<Long> itemIds) }`; the default implementation reads `item_master` codes → `stock_master`; a missing row → quantity null; a DB failure → `STOCK_UNAVAILABLE`. A test seam to swap it. Delete `initializeZeroStock` usage from any indent path. `getCurrentQuantity` returning 0 is removed or kept only for item creation.
5. **IndentCommandService:** `create(user, CreateIndentRequest)`, `updateRemark`, `addLine`, `updateLine`, `deleteLine`, `submit`, `delete`, implementing `contracts/validation.md` and `contracts/domain-rules.md` exactly. Port the logic of `indent-edi/client/lib/services/indents.ts` function by function (`createIndent`, `updateRemark`, `addLine`, `updateLine`, `deleteLine`, `submitIndent`, `deleteIndent`, `assertNoDuplicates`, `lockedUpdate` → a `lockForWrite(indent, versionToken)` helper).
6. **IndentQueryService:** `get`, `list` (exact-first paging), `creators`, `expectedNumber` (with `indentDate`, `indentTime`). Specifications: scope (`contracts/permissions.md`), filters (`contracts/domain-rules.md`), search with escaping.
7. **ItemService.search** (`contracts/domain-rules.md`) and **MetaService** (departments, types, units, statuses, settings with `today`).
8. **IndentMapper:** entity → DTOs: decimals as 3-dp strings, line numbers by position, `submittedAt` and `version` derivations, permissions flags, creator names through `UserService` (batched).
9. **`GET /api/me`** (`MeController`) so Phase 4 can start early.
10. **Tests** (`@SpringBootTest` + Testcontainers PostgreSQL; port `indent-edi/client/tests/integration/indents-read.test.ts` and `indents-write.test.ts` case by case, plus `tests/unit/services/pure.test.ts`):
    - create: Draft; with submit (both permissions needed; Purchase cannot); server sets date, time, creator and status; date near midnight IST (fixed `Clock`); stock snapshot read server-side; stock_master unchanged (BR-04); empty → INDENT_EMPTY; inactive or unknown type/department/item/unit → VALIDATION_FAILED with the right field path; required date before today → error; duplicate item → DUPLICATE_ITEM (and allowed when the flag is on).
    - numbering: parallel creates (e.g. 10 threads) → distinct, consecutive numbers; a failed create consumes no number; preview = last + 1 and reserves nothing.
    - list: scope per role (employee own, head department incl. a line-only department, purchase/store/admin all); each filter and combinations; single date vs range; exact-first on page 1 with correct totals and page 2 offset; `%`/`_` literal; page size 10; out-of-range page; creators scoped.
    - edits: remark; patch each line field; add line (duplicate check, date rule); delete line, renumbered, last line blocked; every write on a Submitted indent → NOT_EDITABLE; stale version → VERSION_CONFLICT; NOT_EDITABLE takes precedence over VERSION_CONFLICT; other user's indent → NOT_FOUND for a no-view role, FORBIDDEN where the user can view but not edit.
    - submit stores fresh stock; delete Draft removes it (then 404); delete Submitted → NOT_EDITABLE.
    - Update the existing `IndentServiceTest` and `IndentPersistenceIntegrationTest` to the new behaviour (some of their current assertions, such as hard-deleting a Submitted indent or a caller-supplied indent date, must change). Remove tests only when the behaviour they assert is intentionally gone, and say so in the report.
11. Docs: `technical/database/schema/indent-domain.md` (the behaviour section now matches 6.5; "Unresolved decisions" updated), `traceability.md`.

**Exit gate:** backend checks green; every rule row of `indent-edi/docs/spec/domain-rules.md` section 3 has a passing test, or a documented `reference/schema-mapping.md` exception.

