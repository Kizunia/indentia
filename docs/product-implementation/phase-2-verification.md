# Phase 2: verification

`./mvnw -Pquality verify`: **480 tests, 0 failures**, ArchUnit and Spotless clean.

## Tests added (package `indent.domain`, own Spring context and database, settable clock)
| Class | Covers |
|---|---|
| `IndentCreateIntegrationTest` (20) | Draft and submit-on-create, permissions, server-set date/time/creator/status, midnight in IST, stock snapshot and BR-04, unknown/inactive masters with field paths, quantity and date rules, duplicates, 10 parallel creates, failed create, preview, numbers never reused |
| `IndentEditIntegrationTest` (17) | Remark, every line field, add/delete line, last line, stale version, `NOT_EDITABLE` before `VERSION_CONFLICT` (also for Admin), `NOT_FOUND` vs `FORBIDDEN`, submit stores fresh stock, delete, edit/submit race |
| `IndentListIntegrationTest` (13) | Scope per role (incl. line-only department), each filter and combinations, date vs range, exact-first paging with shifted offsets, `%`/`_`/`\`, page size, out-of-range page, creators |
| `ItemMetaMeIntegrationTest` (13) | Item search modes, `hasMore`, inactive items, stock entries, meta, `GET /api/me` |
| `IndentDuplicatesAllowedIntegrationTest`, `StockProviderSeamIntegrationTest` | The flag, a replaceable and failing stock source |
| `DomainPureTest`, `StockServiceTest` | Pure helpers, the stock provider |

## Tests changed or removed (the behaviour they asserted is intentionally gone)
- `IndentServiceTest` removed with the old `IndentService`: it asserted a caller-supplied date, `BusinessRuleException` messages and an unlocked hard delete of a Submitted indent.
- `IndentPersistenceIntegrationTest`: the two tests that drove the old service (concurrent edit/submit, snapshot/hard-delete of a Submitted indent) were replaced by the tests above; the schema tests stay, now saving through repositories, and Flyway expects V1 to V4.
- `ItemServiceTest` follows the new constructor (zero stock written through the repository).

## Exit gate: domain-rules section 3
| Rule | Test |
|---|---|
| BR-01 | `noItemsIsIndentEmpty`, `deletingALineRenumbersAndTheLastLineIsProtected` |
| BR-02 | numbering tests in `IndentCreateIntegrationTest` |
| BR-03 | Not exposed (no inline item creation); `ItemServiceTest` for the code |
| BR-04 | `stockSnapshotIsReadByTheServerAndStockMasterIsNeverWritten`, `submitStoresFreshStock…` |
| BR-05 | `createsADraft…`, `createWithSubmitMakesItSubmittedInOneStep` |
| BR-06 | request records have no header fields; unknown fields are rejected at the HTTP layer (Phase 1) |
| BR-07 | UI only |
| BR-08 | `anotherUsersIndentIsNotFound…`, `purchaseEmployeeCannotCreate`, `AccessPolicyTest` |
| BR-09 | duplicate tests, `IndentDuplicatesAllowedIntegrationTest` |
| BR-10 | client state in the prototype; the server side is `deletingALineRenumbers…` |
| BR-11 / BR-12 | `eachLineFieldCanBePatched`, `everyWriteOnASubmittedIndentIsNotEditable…` |
| BR-13 | search and paging tests in `IndentListIntegrationTest` |
| BR-14 | UI notice; live stock is `ItemMetaMeIntegrationTest.stockReturns…` |

## Deviations
- Required-date and duplicate errors on create are reported for the first offending line; master errors stop at the first failure (as the prototype).
- The unit check is case-insensitive and stores the canonical spelling.
