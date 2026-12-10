# Prototype parity audit (2026-12-09)

Scope: every item of the [parity checklist](../plan/parity-checklist.md), run against Indentia (Spring backend + Next.js frontend) in Chromium at **1280 px** and **375 px**, for all six dev users, plus print emulation. Prototype: `indent-edi`, branch `new` (read-only).

How: Playwright scripts against `spring-boot` jar + `next dev` (dev auto sign-in), PostgreSQL 17 from compose, the 21-indent sample data. Status: ✅ pass · 🔧 failed, fixed in this change · ➖ covered elsewhere (named).

## Result: no open fail

| Area | Evidence | 1280 | 375 |
|---|---|---|---|
| `/` → `/indents`, titles, skip link, brand, no console errors | scripted | ✅ | ✅ |
| Dev switcher lists the 6 users, switching reloads data | scripted, each user (when the switcher was on by default; since 2026-12-10 it is opt-in, see [ADR 0019](../technical/adr/0019-dev-switcher-hidden-by-default.md)) | ✅ | ✅ |
| Scope and permissions per role (rows, "New Indent", export checkbox, Delete buttons) | Employee 1: 8 rows, 2 Delete · Employee 2: 3 rows, 0 · Head: 9 rows, 1 · Purchase and Store: 21 total, no New Indent, no Delete · Admin: 21, 5 Delete | ✅ | ✅ |
| `/indents/new` for Purchase/Store → `/forbidden` text ("You do not have permission to do this", "Ask an administrator…", "Back to indents") | scripted | ✅ | ✅ |
| Unknown indent → "Indent not found" | scripted | ✅ | ✅ |
| Filters: all labels, date trigger text "Select 1 day or From – To range", Clear filters disabled then enabled, status in URL, search debounce into URL, `maxlength` 30 | scripted | ✅ | ✅ |
| Date picker: Done/Clear/Today, Monday-first, month/year dropdowns; future date and "to before from" messages | scripted | ✅ | ✅ |
| Empty state texts and "No records" | scripted | ✅ | ✅ |
| Pagination "Showing 1–10 of 21", Prev disabled at the start, one `aria-current` | scripted | ✅ | ✅ |
| Row expand (`aria-expanded`), select page → "All 10 indents on this page are selected. Select all 21 matching" → "All 21 matching…" → "Export all matching filters (21)" downloads `indents-YYYYMMDD-HHmm.xlsx` | scripted | ✅ | ✅ |
| Delete dialog "Delete indent" / "Are you sure you want to delete this Indent (IND-…)?" | scripted | ✅ | ✅ |
| New indent: headings, "Expected IND-…", hint, no radios, Save disabled with the hint, Save & Submit shown, Add validation dialog, item name list, pick fills the form | scripted | ✅ | ✅ |
| Detail (submitted): facts incl. Submitted At, only Print and Export, grid | scripted | ✅ | ✅ |
| Detail (draft): Edit, Submit, Delete, Print, Export; edit mode ("Done editing", "Update remark", "Add Item to indent"); submit dialog texts | scripted | ✅ | ✅ |
| Print: landscape `@page`, controls hidden (0 visible `.no-print`), "Printed on 2026-12-10 02:49 by <user>" | print emulation + PDF | ✅ | ➖ print is paper-only |
| Save, Save & Submit, success modal, discard, stale-stock callout, version-conflict dialog, "Update stock values" | Phase 4 walkthrough ([verification](../product-implementation/phase-4-verification.md)) | ✅ | ➖ |
| Server rules: forged `status`/`createdBy`/`indentNumber`/stock/unknown fields → 400; Submitted writes → 409 `NOT_EDITABLE`; stale version → 409 `VERSION_CONFLICT`; Purchase/Store 403; foreign indent 404; creating does not touch `stock_master` | `IndentApiIntegrationTest`, `IndentEditIntegrationTest`, `IndentCreateIntegrationTest`, `RoleGatingIntegrationTest` (494 backend tests) | ✅ | n/a |

## Findings
| # | Finding | Status |
|---|---|---|
| PA-1 | At 375 px the whole page scrolled sideways (document 992 px wide): `sr-only` spans in table cells escaped the scrolling table wrapper. Fix: `position: relative` on `.table-scroll` (`globals.css`). Re-measured: 375 px. | 🔧 Fixed |
| PA-2 | Detail "Indent Details"/"Created At" looked missing in `innerText` checks: the labels are upper-cased by CSS. `textContent` confirms all facts are present. | ✅ Script artefact, no change |

| PA-3 | axe: scrollable tables were not keyboard reachable (WCAG 2.1.1). Fix: `tabIndex=0`, `role=region` and a label on the scroll frames. | 🔧 Fixed |

## Side-by-side with the prototype
The prototype could not be run next to Indentia in this environment (its MySQL on port 3307 needs a Docker Hub image pull, which the sandbox rate-limits). Instead the user-visible text was compared **statically**: every string literal in the prototype `client/components` and `client/app` against Indentia's `frontend/components` and `frontend/app`. The sets are identical except the accepted differences: the login screen ("Use your work email and password.", "Email or password is incorrect.", "Signing in…") and "Sign out", which the prototype has no equivalent for (R7, `reference/schema-mapping.md`), and import paths. **Follow-up for the product owner:** a visual side-by-side with the live prototype before sign-off.

## Not done
- ~~Playwright E2E suite and axe check~~ **Done on request** (2026-12-10): 28 tests, see [E2E](../technical/testing/e2e.md). axe found one issue (PA-3 below), fixed.
- ~~Docker image builds~~ **Verified in GitHub Actions on 2026-12-10** (CI run on `db6c022`: backend, frontend and `e2e` jobs green; the `e2e` job builds both images and runs the suite against them). They still cannot be built inside this sandbox: the Dockerfiles are written, but `docker compose --profile app build` fails here with `PKIX path building failed` / npm certificate errors, because the sandbox proxy re-signs TLS. The same steps were run on the host: `./mvnw -o package` (85 MB jar) and `next build` with `output: "standalone"` (`node server.js` serves `/login`). Re-run the build on a normal network.
- ~~GitHub Actions workflow not yet run~~ **Ran green** (see above). The first run, on the Phase 5 commit, failed on a flaky MockMvc header race in `IndentExportIntegrationTest`; fixed in the test helper (`db6c022`).
