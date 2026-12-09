# Phase 2: persistence layer

No schema change (R4). Hibernate still validates the schema.

- **`Indent`:** `@UpdateTimestamp` removed. `markUpdated(Instant)` cuts to microseconds and always moves `updated_at` forward, because it is the [version token](../technical/adr/0010-version-token-from-updated-at.md). A `@PrePersist` sets it if a caller (the seeders) saves without touching it. Lines are ordered by `id`.
- **`IndentDetail`:** a setter for `current_stock_at_entry`, used by submit.
- **`IndentStatus`:** carries its label and `isEditable` (Draft yes, Submitted no).
- **Repositories:** `IndentRepository` adds a fetch-graph `findOne(Specification)`, a paged `findAll` that loads type and department, and `findDistinctCreators` (a Spring Data fragment). `ItemRepository` adds active lookups and `findDistinctActiveUnits`. `StockRepository.findAllByItemCodeIn`. Query conditions are `Specification`s: `IndentScopeSpecs` (Phase 1), `IndentFilterSpecs`, `ItemSpecs`. `LIKE` input goes through `common.persistence.LikePatterns` (escape `\`).
- **`NumberingService`** (was `CodeGeneratorService`): `nextIndentNumber` needs a surrounding transaction; `previewIndentNumber` reads `last_value + 1`.
- **`StockProvider` / `StockService`:** read-only; a missing row is `null`; a database failure is `STOCK_UNAVAILABLE`. `getCurrentQuantity` is gone; the zero stock row of a new item is written by `ItemService`. Tests can replace the provider (`@MockitoBean StockProvider`).
- **Config:** `hibernate.default_batch_fetch_size=50` so a list page does not issue a query per row.
