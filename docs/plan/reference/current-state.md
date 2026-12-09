# Current state: prototype and Indentia

> Part of the [implementation plan](../README.md). Source of truth for the prototype is `indent-edi/` (read-only).


## Prototype: `indent-edi/` (functional source of truth, read-only)

A complete, working app: Next.js 16.3.4 (App Router, React 19), TypeScript, Tailwind 4, Prisma 6 + MySQL 8, Zod, ExcelJS, Vitest. The UI and all business logic live in `indent-edi/client/`.

Read these to understand behaviour (in this order):

| What | Where |
|---|---|
| Agent guide and quick facts | `indent-edi/AGENTS.md` |
| Business rules, lifecycle, editable fields, invariants | `indent-edi/docs/spec/domain-rules.md` |
| API contract (shapes, endpoints, errors) | `indent-edi/docs/spec/api.md` |
| Permissions model and matrix | `indent-edi/docs/spec/permissions.md` |
| Validation rules | `indent-edi/docs/spec/validation.md` |
| Screens, texts, confirmations, dialogs | `indent-edi/docs/spec/ui.md` |
| Excel and print | `indent-edi/docs/spec/export-print.md` |
| Decisions DEC-001..DEC-027 | `indent-edi/docs/decisions/` |
| **Latest UI changes 01..09 (all active, must be kept)** | `indent-edi/new_changes/*.md` |
| Changes that were removed (must **not** come back) | `indent-edi/new_changes/removed_changes.md` |
| Domain services (the real rules) | `indent-edi/client/lib/services/*.ts` |
| Schemas and messages | `indent-edi/client/lib/shared/` |
| Auth, matrix, dev users | `indent-edi/client/lib/server/auth/*.ts` |
| Excel writer | `indent-edi/client/lib/server/export/indents-xlsx.ts` |
| Pages and components | `indent-edi/client/app/`, `indent-edi/client/components/` |
| Sample data | `indent-edi/client/prisma/seed.ts`, `seed-lib.ts`, `seed-sample.ts` |
| Tests to port | `indent-edi/client/tests/unit/**`, `indent-edi/client/tests/integration/**` |

Important facts about the **current** prototype (after `new_changes/` 01..09):

- The "New item" mode and the item-source radio group were **removed** from "Add an item" (change 02). Only existing items from the Item Master can be added.
- The Item Name dropdown shows only names, and the Item Code dropdown shows only codes, sorted by code (change 01).
- Date and Date Range are **one** picker, "Indent Creation Date (Single or Range)", with a Done button and no future dates (changes 06..09).
- The bottom "Update" button, bulk row editing and the Required Quantity dropdown were removed (`removed_changes.md`). Do **not** re-add them.

## Final product: `indentia/` (target)

| Part | State |
|---|---|
| `backend/` | Spring Boot 4.1.1, Java 25. Working: JWT login (`POST /api/auth/login`, `GET /api/auth/me`), users table, 4 roles (`ADMIN, USER, APPROVER, STORE_KEEPER`), ProblemDetail errors, Swagger, ArchUnit, Spotless, Testcontainers PostgreSQL. **Domain:** entities, repositories and services for indents, items, stock and masters (V2 schema), but **no controllers**, and the services do **not** follow the prototype's rules (see 2.3). |
| `compose.yaml` | PostgreSQL 17 + Adminer |
| `frontend/` | Does not exist yet |
| `docs/` | Product, software-engineering and technical docs, ADRs 0001..0006, one audit |

## Gaps in the existing Indentia domain code (must be fixed)

| Existing behaviour (`indent/service/*.java`) | Required (prototype) |
|---|---|
| `createDraftIndent` takes `indentDate`, `indentTime`, `createdBy` from the caller | Server assigns date and time in `Asia/Kolkata`; creator from the JWT |
| `LocalTime.now()` uses the JVM time zone | Business time in the configured zone (`app.indent.timezone`) |
| Indent number allocated before the lines are built | Allocate **last** in the transaction (DEC-010) |
| `deleteIndent` hard-deletes Draft **and Submitted** | Draft only; Submitted gives `NOT_EDITABLE` |
| No authorization or ownership checks | Permission matrix + scope on every call |
| No optimistic locking | Version token on every write (`reference/schema-mapping.md`) |
| Remark immutable | Remark editable while Draft (DEC-007) |
| Duplicate items allowed | Blocked unless `allowDuplicateItems` (DEC-009) |
| No "required date ≥ indent date" rule | Enforced (errata E-12) |
| Missing stock row = 0 | "Not available" (null) in live lookups (`reference/schema-mapping.md`) |
| `BusinessRuleException` → 400 with the raw message | Stable codes and catalogue messages (`contracts/errors.md`) |
| `updateDraftIndent` replaces the whole detail list | One endpoint per change: remark, add line, patch line, delete line |

---

