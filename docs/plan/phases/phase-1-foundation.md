# Phase 1: Foundation

> Part of the [implementation plan](../README.md). Source of truth for the prototype is `indent-edi/` (read-only).


**Goal:** the backend knows the prototype's users, roles, departments and permission rules, speaks the error model, has realistic sample data, and the docs tell the truth.

Tasks:

1. **Docs truth pass.** Fix every stale MySQL reference to PostgreSQL 17: `docs/technical/architecture/tech-stack.md`, `system-overview.md`, `request-lifecycle.md`, `docs/technical/configuration/environment-variables.md`, `docs/technical/infrastructure/deployment.md`, `docs/technical/testing/strategy.md`, `docs/product/decisions/assumptions-and-constraints.md`, and `indentia/CLAUDE.md` (it says "MySQL 8.4 + Adminer").
2. **Parity docs** (ADRs 0007-0013 and `product/decisions/schema-constraints.md` already exist: review, correct if needed, and do the product-doc updates below) (each about 150 lines or less, linked from the section READMEs):
   - `docs/product/decisions/schema-constraints.md`: the schema mapping.
   - ADR 0007 "Prototype parity is the functional contract" (R2, R8, precedence).
   - ADR 0008 "Roles, departments and permission matrix" (`contracts/permissions.md`, V4).
   - ADR 0009 "Error model: ProblemDetail + code + fieldErrors + requestId" (`contracts/errors.md`).
   - ADR 0010 "Version token from updated_at" (`reference/schema-mapping.md`).
   - ADR 0011 "Frontend: Next.js SSR with BFF cookie" (reference/architecture.md).
   - ADR 0012 "created_by stores the user's email".
   - ADR 0013 "Excel export with Apache POI".
   - Update the product docs to the prototype's behaviour (R8): `product/rules/business-rules.md` (BR-09 duplicates **blocked**, BR-11 adds Department, BR-12 none, BR-13 exact-first then partial, BR-14 stock warning shown and non-blocking), `product/rules/validation-rules.md`, `product/rules/roles-and-permissions.md` (the matrix of `contracts/permissions.md`), `product/domain/indent-lifecycle.md` (Remark editable in Draft; Save & Submit = Draft + Submit in one transaction), `product/domain/master-data.md` (no inline item creation; units come from the item master), `product/features/*.md` (item management: duplicates blocked, no new items; current stock: "Not available", not 0; search and filter: the single Date/Range picker, exact-first search), `product/decisions/open-decisions.md` (current choices from the prototype's `open-questions.md`, plus the format `reference/schema-mapping.md`).
3. **V4 migration** (`reference/schema-mapping.md`) and docs `technical/database/schema/users.md`, `database/migrations.md`.
4. **Roles:** extend `user.Role` with the 5 prototype roles (keep the legacy ones), and add `departmentId` (`Long`, nullable, column `department_id`) to `User` and to `UserResponse`. Update `technical/security/adding-a-role.md` and `authorization.md`.
5. **JWT claims:** `AuthService.login` issues `sub`=email, `role`, `uid`, `name`=fullName, `dept`=departmentId (omitted when null). `security/CurrentUser` + an argument resolver builds the user from `JwtAuthenticationToken`. Update `technical/security/jwt.md`.
6. **Dev session:** `auth/dev/DevSessionController`, `@Profile({"dev","test"})` (absent in prod → 404). `GET /api/dev/session` → `{users:[{id,name}], currentUserId}`; `POST /api/dev/session {userId}` → token for that seeded user, no password. Permit both paths in `SecurityConfig` (the beans exist only in dev/test). The ids and labels are the prototype's dev users:

   | userId | label (switcher) | email | full name (shown as Created By) | role | department code | password |
   |---|---|---|---|---|---|---|
   | dev-emp-1 | Dev Employee (Dept 1) | amit.patil@ex.com | Amit Patil | DEPARTMENT_EMPLOYEE | PRODUCTION | Emp1@1234 |
   | dev-emp-2 | Dev Employee (Dept 2) | neha.kulkarni@ex.com | Neha Kulkarni | DEPARTMENT_EMPLOYEE | MAINTENANCE | Emp2@1234 |
   | dev-head-1 | Dev Department Head (Dept 1) | sneha.joshi@ex.com | Sneha Joshi | DEPARTMENT_HEAD | PRODUCTION | Head1@1234 |
   | dev-purchase | Dev Purchase Employee | soham.kale@ex.com | Soham Kale | PURCHASE_EMPLOYEE | – | Purchase@1234 |
   | dev-store | Dev Store Employee | vikram.rane@ex.com | Vikram Rane | STORE_EMPLOYEE | – | Store@1234 |
   | dev-admin (default) | Dev Admin | rohit.deshmukh@ex.com | Rohit Deshmukh | ADMIN | – | Admin@1234 |

   Replace the list in `DemoUserSeeder` with these users (it must run **after** the departments exist; use `@Order` or one orchestrating seeder). Update `docs/guides/getting-started.md` and `product/features/authentication.md` (demo accounts).
7. **Error model:** `common/exception/ErrorCode` (the codes, HTTP statuses, titles and messages of `contracts/errors.md`), `AppException`, a rewritten `GlobalExceptionHandler`, `common/web/RequestIdFilter` (accepts or creates `X-Request-Id`, puts it in MDC and in the response header), `ProblemDetailSecurityHandler` emitting the same shape. Strict JSON (`FAIL_ON_UNKNOWN_PROPERTIES`; check the property name for the Jackson version Spring Boot 4.1 ships). Update `technical/api/error-handling.md`.
8. **Config:** `config/IndentProperties` (`contracts/configuration.md`), registered and validated (an unknown time zone fails startup with a clear message). `BusinessClock` helper (`today()`, `nowTime()`, `fileStamp()`), backed by an injectable `java.time.Clock` bean (UTC).
9. **Access policy:** `indent/access/*` (`contracts/permissions.md`), with a pure, Spring-free table-driven unit test covering every role × action × (own / other user same department / other department) × (DRAFT / SUBMITTED) for the permission flags. Also test: unknown role → nothing; no department → department scope matches nothing.
10. **Sample data seeder** (`indent/seed/SampleDataSeeder`, `@Profile({"dev","test"})`, enabled by `app.seed.enabled`, idempotent, every value commented `SAMPLE`):
    - Departments (code, name): PRODUCTION Production, MAINTENANCE Maintenance, QUALITY_CONTROL Quality Control, STORES Stores, ADMINISTRATION Administration.
    - Indent types: Purchase, Maintenance, Production, Consumables.
    - Items: the 8 `BASE_ITEMS` of `indent-edi/client/prisma/seed.ts` and the 20 `NEW_ITEMS` of `seed-sample.ts` (name, specification, drawing number or null, unit), with codes from `seq_item_code` and a `stock_master` row each with the given quantity (keep the zero and low stocks).
    - Indents: the 2 `DEMO_INDENTS` plus every `SPECS` entry of `seed-sample.ts`, on their original dates and times. Numbers come from `indent_number_counter` for **that date**. Status mapping: Draft → DRAFT; Submitted, Pending Approval, Approved, Rejected, Cancelled → SUBMITTED (schema-mapping item 3). Creator = the email of the dev user named in `CREATORS`. Keep the deliberately stale stock snapshot (SRS 9.6 demo). Indents are matched by (date, creator, remark/first item) so re-running adds nothing.
    - Order: departments → types → items/stock → users (6 above) → indents.
11. Update `docs/software-engineering/traceability.md` with what landed.

**Exit gate:** backend checks green; `AccessPolicyTest` covers the full matrix; a dev start seeds everything twice without duplicates; login works for all 6 users; the `/api/dev/session` endpoints exist in dev and return 404 under `prod`; docs updated.

