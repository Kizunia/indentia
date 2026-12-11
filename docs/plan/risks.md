# Risks and mitigations

> Part of the [implementation plan](README.md). Source of truth for the prototype is `indent-edi/` (read-only).


| Risk | Mitigation |
|---|---|
| The version token loses precision (Java nanoseconds vs PostgreSQL microseconds) and every write conflicts | Truncate to micros before saving and before comparing; a unit test round-trips a token through the DB |
| `@UpdateTimestamp` left in place overrides the token, or detail-only edits do not touch the header | Remove it; every write path calls `markUpdated`; test each write path changes `version` |
| Daily counter rows lock under concurrent creates | Allocate the number last (short lock); the parallel-create test |
| Spring Boot 4 / Jackson 3 property names differ from older docs | Verify against the Boot 4.1 reference before configuring; a test that an unknown field gives 400 |
| Next.js 16 API differences (async `cookies()`, middleware renamed, `connection()`) | R16: read the bundled docs; keep the prototype's patterns |
| Token expiry (60 min) mid-session | 401 → redirect to `/login` (dev: silent auto sign-in again); `apiFetch` maps 401 to the "Not signed in" dialog for client actions |
| Hidden behaviour drift while porting components | Copy files verbatim, apply only the Phase 4 task 6 adaptations, and diff each ported file against the prototype in the parity pass |
| Product owner rejects V4 | Fallback `reference/schema-mapping.md`, decided by asking (R13) |

---

