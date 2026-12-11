# End-to-end tests (Playwright)

Browser tests in `frontend/e2e/` drive the real product: Next.js production build → Spring API → PostgreSQL with the demo data. They use the real login form and the six demo accounts.

| Spec | Covers |
|---|---|
| `auth.spec.ts` | Redirect to login, wrong password, sign in/out, httpOnly cookie and no token in page scripts |
| `journey.spec.ts` | One indent end to end: new form, validation, item search, Save Draft, edit remark, Submit, print view, Excel export, delete a draft, discard |
| `list.spec.ts` | Columns, pagination, filters in the URL, date picker, future-date message, row expand, selection and export-all, empty state, not found |
| `roles.spec.ts` | Employee, Head, Purchase, Store scopes and forbidden page, no access to another user's indent, dev switcher hidden by default (the opt-in switcher test runs with `E2E_DEV_SWITCHER=1` and a frontend started with `INDENTIA_DEV_SWITCHER=true`) |
| `accessibility.spec.ts` | axe (WCAG 2.1 A/AA): no serious or critical issue on login, list, new indent, detail |
| `mobile.spec.ts` | 375 px project: no sideways page scroll, new-indent and detail work |

29 tests, one opt-in (desktop 1280 px, mobile 375 px). The specs share one database and run in order (1 worker). They create their own indents and delete the drafts they make; the submitted one stays, so the list grows by a few rows per run.

## Run locally
```bash
docker compose up -d postgres
cd backend && ./mvnw spring-boot:run          # dev profile: seeds demo data
cd frontend && npm run build && npm start     # http://localhost:3000
cd frontend && npx playwright install chromium   # once
npm run e2e                                    # E2E_BASE_URL overrides the address
```
Use an existing Chromium with `PW_CHROMIUM_PATH=/path/to/chromium`.

## Screenshots for the manual
`npm run e2e:screenshots` rewrites `docs/guides/user-manual/screenshots/` (`E2E_SHOT_DIR` changes the target; phone shots are prefixed `m-`). Commit them when the UI changes.

## CI
The `e2e` job in `.github/workflows/ci.yml` builds the images, starts the stack with `docker compose --profile app up --build --wait`, runs the suite and uploads the screenshots and report as an artifact. It also proves the Dockerfiles build on a normal network.

## Findings the suite already produced
- axe: scrollable tables were not keyboard reachable. Fixed: the scroll frames are focusable regions with a label.
