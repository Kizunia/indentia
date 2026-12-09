# Rules for the implementation

> Part of the [implementation plan](README.md). Source of truth for the prototype is `indent-edi/` (read-only).


These rules come from the product owner. If a rule conflicts with anything else (including a doc inside either repository), **the rule wins**.

| # | Rule |
|---|---|
| **R1** | **Strictly ignore the `Sentinia/` folder.** Do not open, read, list, search, grep, glob, index, copy from or modify anything under it. Scope every search to `indent-edi/` or `indentia/` explicitly, and never run a recursive command from the project root without excluding `Sentinia/`. |
| **R2** | **Do not change any functional feature of the prototype.** `indent-edi/` is the functional source of truth. Every screen, field, button, rule, validation, message, confirmation, permission and flow it has must exist in `indentia/` and behave the same. The only allowed differences are those listed in `reference/schema-mapping.md` (forced by the schema), and those must be implemented exactly as described there. |
| **R3** | **The backend is Spring Boot** (`indentia/backend`, Java 25, Spring Boot 4.1, Maven). It owns every business rule. The frontend is Next.js in `indentia/frontend`. |
| **R4** | **Use the merged V2 domain schema as it is** (`indentia/backend/src/main/resources/db/migration/V2__create_indent_domain.sql`). Do not add, drop or alter domain tables or columns. Never edit a merged migration (V1, V2, V3). The **only** permitted new migration is `V4__add_user_department.sql`, which touches the auth-owned `users` table (`reference/schema-mapping.md`). If the product owner rejects V4, use the fallback in `reference/schema-mapping.md`. |
| **R5** | **Database is PostgreSQL 17**, as already configured in `indentia/compose.yaml`, the pom and Testcontainers. Any Indentia doc that still says "MySQL" is stale and must be corrected (Phase 1). |
| **R6** | **Auth is JWT login with the prototype's 5 roles**, a department per user, the prototype's permission matrix, and a dev-only "Signed in as (dev)" quick switcher (the permissions and decisions docs). |
| **R7** | **Frontend is SSR + BFF cookie** (reference/architecture.md). Pages stay Server Components; the JWT lives in an httpOnly cookie; the browser never sees the token. |
| **R8** | When the prototype and an Indentia doc disagree (for example `indentia/docs/software-engineering/srs/srs-v2-summary.md`, `product/rules/business-rules.md`, `product/features/*.md`), **the prototype's behaviour wins**, and you update the Indentia doc in the same change. |
| **R9** | **The prototype folder is read-only.** Never modify anything in `indent-edi/`. Copy from it into `indentia/` only. |
| **R10** | **Server owns the rules.** The UI only mirrors them. Clients never send `status`, `createdBy`, the indent number, date or time, stock values or item snapshots. The server rejects unknown request fields. |
| **R11** | **No raw errors reach users** (FR-22). Every failure is a ProblemDetail with a stable `code` and a plain-language message (`contracts/errors.md`). Stack traces, SQL and exception messages are logged, never returned. |
| **R12** | **Follow Indentia's conventions**: package by feature (ADR 0001), the coupling rules (`indentia/docs/technical/architecture/coupling-rules.md`), DTOs as `record`s, typed `@ConfigurationProperties` in `config/`, Flyway only, `./mvnw spotless:apply` before finishing, OpenAPI annotations on every controller, and docs updated in the same change (`indentia/docs/guides/contributing.md`). Docs stay small (about 150 lines per file). |
| **R13** | **If something is unclear, contradictory or missing, stop and ask the product owner**, with a recommended option and the reason. Record the answer as an ADR in `indentia/docs/technical/adr/`. Never guess silently. |
| **R14** | **Tests are part of done.** Integration tests run only on Testcontainers (never on a developer's real database). Never commit `.env` or secrets. **Do not commit, push or open PRs unless the product owner asks.** In `indentia/`, work against git remote `origin` only and ignore `upstream`. |
| **R15** | Anything the prototype marks **PROVISIONAL** (a value the SRS leaves TBD) keeps that label in code comments, config and docs, so it can be found and replaced later. |
| **R16** | Before writing Next.js code, read the relevant guide in `indentia/frontend/node_modules/next/dist/docs/`. This Next.js version (16.x) has breaking changes compared with older versions (see `indent-edi/client/AGENTS.md`). |

---

