# Phase 4: Frontend port

> Part of the [implementation plan](../README.md). Source of truth for the prototype is `indent-edi/` (read-only).


**Goal:** `indentia/frontend` looks and behaves exactly like the prototype, backed by Spring.

Tasks:

1. **Scaffold by copying** `indent-edi/client` → `indentia/frontend` (without `node_modules`, `.next`, `.env`, `tsconfig.tsbuildinfo`). Then delete the server data layer listed `reference/architecture.md`. Update `package.json` (name `indentia-frontend`; remove the Prisma, ExcelJS and tsx deps and the `db:*`, `test:int` and `postinstall` scripts). `npm install`, then `npm ci` works. Use npm only. Keep `AGENTS.md`/`CLAUDE.md` of the client (Next.js agent rules). Add `.env.example` for the frontend variables (`contracts/configuration.md`).
2. **Read the Next.js 16 docs** in `node_modules/next/dist/docs/` for cookies, route handlers, middleware/proxy, `connection()`, `redirect`, `notFound`, before writing 3 to 6.
3. **Session and BFF:** `lib/server/session.ts`, `lib/server/backend.ts`, `lib/server/current-user.ts` (React `cache`), and the routes `api/session/login`, `api/session/logout`, `api/dev/session`, `api/[...path]` (reference/architecture.md). The proxy forwards method, query, JSON body and status; streams the response body; copies `Content-Type`, `Content-Disposition` and `X-Request-Id`; and never forwards the browser's cookies to Spring. All pages stay dynamic (no caching of user data).
4. **Login page** `/login`: email + password, a plain error on 401 ("Email or password is incorrect."), redirect to `/indents`. Style with the existing tokens and classes. **Dev auto sign-in:** when `INDENTIA_DEV_AUTO_LOGIN=true` and there is no cookie, sign in as `dev-admin` through the dev session endpoint before rendering (this keeps the prototype's "no login needed in dev, default Dev Admin" behaviour). In production the flag is false and `/login` is used. Add **Sign out** under the user label in the sidebar (new, additive).
5. **Data layer swap in pages:** replace every `lib/services/*` call with `backendFetch` to the endpoint `contracts/api.md`; replace `getCurrentUser()`/`can()` with `getSession()` (user + `actions`); `pageUser()`/`guarded()` become backend error mapping (401 → `/login`, 403 → `/forbidden`, 404 → `notFound()`, else throw to `error.tsx`).
6. **Adaptations** (the only code changes allowed in the copied components; keep everything else byte-for-byte):
   - `lib/client/api.ts` `errorFrom`: parse ProblemDetail (`code`, `detail` → message, `fieldErrors`, `requestId`), still accept the old `{error:{…}}` shape, and keep the `NETWORK` and `ABORTED` handling.
   - Types: `version: string`; `unit: string`; `Meta.units: string[]`; `ItemOption.defaultUnit: string | null`; `StatusRef` keyed by `code`; `department: Ref` (not null).
   - `draft.ts`: `requiredUnitId` → `requiredUnit` (string); `toCreateLine` sends `unit`; `LineEdit.unitId` → `unit`; `validateLineFields` messages unchanged; quantity validation uses the 3-dp pattern and the new message (schema-mapping item 8).
   - Unit `<select>`s (ItemEntryForm, CurrentItemList): options from `meta.units`, value = the unit string; stock suffix uses `item.defaultUnit`.
   - FilterBar: the `statusId` key → `status`, option value = `s.code`; the search placeholder `e.g. IND-20261209-0001`; `maxDate` from `meta.settings.today`.
   - The list page builds its query from the URL and calls `/api/indents`; `today` and the future-date check use `meta.settings.today`; export filters pass `status`.
   - New page: `expectedNumber`, `indentDate`, `indentTime` from `/api/indents/next-number`; `createdBy` = session user name; `defaultDepartmentId` = session user department; `canSubmit` = actions include `indent.submit`; `allowDuplicates` from `meta.settings`.
   - Detail page: "Printed on" uses `meta.settings.appTimezone`; `canExport` from actions; the "View only" pill when the indent is Draft and the user lacks `indent.edit`.
   - `IndentDetailView`/`IndentListTable`: send `version` (string) in bodies and `?version=` (URL-encoded) on DELETE; line PATCH uses `unit`.
   - AppNav: built from `getSession()` (links "All Indents" if `indent.view`, "New Indent" if `indent.create`; label `"<name> · <Role Label>"`); `DevUserSwitcher` unchanged apart from calling the Next `/api/dev/session` (it renders nothing on 404).
   - `/not-signed-in` → removed in favour of `/login`; keep its wording on the login page heading ("You are not signed in" when redirected).
7. **Port frontend unit tests** (Vitest): `tests/unit/shared/*` (datetime, format, schemas adapted to 3 dp and string units), `tests/unit/services/pure.test.ts` parts that test `draft.ts` (diffStock, validateLineFields, validateLineEdit, matchOption), plus new tests for the ProblemDetail parsing in `api.ts`. Drop tests for deleted server modules.
8. Docs: `indentia/frontend/README.md` (run, env, structure), `docs/technical/architecture/frontend-structure.md` (new), `system-overview.md` (frontend running), `docs/guides/getting-started.md` (start backend, then `cd frontend && npm ci && npm run dev`).

**Exit gate:** frontend checks green; with the backend in dev, the manual parity walkthrough of parity-checklist.md passes for at least Admin, Employee (Dept 1) and Purchase; no console errors; no token visible in browser storage or JS.

