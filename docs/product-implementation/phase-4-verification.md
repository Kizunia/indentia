# Phase 4: verification

`npm run lint`, `npm run typecheck`, `npm test` (102 tests in 5 files) and `npm run build` pass.

## Unit tests (`frontend/tests/unit`)
`shared/datetime`, `shared/format` (3-decimal, 12-digit quantity), `shared/schemas` (string units and versions, `status` filter, no `newItem`), `services/pure` (display helpers, `diffStock`, `matchOption`, inline line validation) and `client/api` (ProblemDetail and legacy envelope, network and abort, 204, download name, `EXPORT_FAILED`). Tests for deleted server modules were dropped.

## Exit gate: walkthrough against the real backend (Playwright, Chromium)
Backend with `spring-boot:run` (PostgreSQL from compose), frontend with `next start`.
- **Admin** (dev auto sign-in): list with filters and creators, new-indent form, the save-and-submit confirmation.
- **Employee (Dept 1)** via the dev switcher: default department and created-by prefilled, item picker and stock, add two items, Save Draft, "Indent saved" dialog, detail page, Submit (Draft actions disappear), Export (`indents-YYYYMMDD-HHmm.xlsx`, 20 headers, rows as expected), Delete a Draft (then "Indent not found").
- **Purchase**: only "All Indents", detail shows only Print and Export, `/indents/new` goes to `/forbidden`.
- **Employee (Dept 2)** opening another user's indent: "Indent not found".
- Status filter, the future-date message, a missing indent, sign out, a wrong password ("Email or password is incorrect."), a successful sign-in.
- **No console errors.** The only cookie is `indentia_session` (httpOnly, SameSite=Lax); `document.cookie`, localStorage, sessionStorage and the page HTML contain no token.
