# Phase 5: Verification, hardening, delivery

> Part of the [implementation plan](../README.md). Source of truth for the prototype is `indent-edi/` (read-only).


**Goal:** prove there is no functional regression, close the gaps the prototype itself left open, and make the product runnable by a teammate from scratch.

Tasks:

1. **Full parity pass:** go through **every** item of parity-checklist.md for every role in the switcher, in a real browser at 1280 px and 375 px, plus print preview (landscape, header block, controls hidden, all lines). Record the results in `indentia/docs/audits/2026-12-XX-prototype-parity.md` (pass/fail per item, with evidence). Fix the failures.
2. **Side-by-side check:** run the prototype (`indent-edi`, `npm run dev` on port 3100, Docker MySQL on 3307) next to Indentia on the same sample data. Compare each screen's texts, buttons, dialogs and confirmation wording. The only accepted differences are those of `reference/schema-mapping.md`.
3. **Playwright E2E (ask the product owner first; the prototype deferred it):** if approved, add `frontend/e2e/` smoke flows per role (create → save draft → edit → submit; list filter/search/paginate; export download; delete draft; forbidden for Purchase) and an axe check on the three pages.
4. **Security pass:** cookie flags; the dev session and dev auto-login are impossible in prod (test: `SPRING_PROFILES_ACTIVE=prod` → `/api/dev/session` 404; frontend with `NODE_ENV=production` refuses `INDENTIA_DEV_AUTO_LOGIN=true` at startup); no stack traces in prod responses; `npm audit --omit=dev` reviewed (upgrade Next.js to the latest 16.x patch, at least 16.4.6, which fixes a critical advisory the prototype noted, then re-run all checks).
5. **Run from scratch:** a backend `Dockerfile`, a frontend `Dockerfile` (standalone output), and `compose.yaml` services `backend` and `frontend` behind a compose profile (`app`), so `docker compose --profile app up` runs everything. In compose, the backend uses `dev` for demos (seeded) and `prod` documented separately (ADR 0006 note). Update `technical/infrastructure/*`.
6. **CI** (GitHub Actions in `indentia/.github/workflows/ci.yml`): backend `./mvnw -Pquality verify`; frontend `npm ci`, lint, typecheck, test, build. Do not push; the product owner decides.
7. **Final docs:** root `indentia/README.md` (status table: backend and frontend done), `traceability.md` (every FR/BR/UC row → class, endpoint, test), `functional-requirements.md` statuses, `use-cases.md`, the audit follow-ups ticked, and a short `docs/guides/demo-script.md` adapted from `indent-edi/docs/presentation/06-demo-and-qa.md`.

**Exit gate:** the parity audit has no open fail; all checks green; a teammate can follow `getting-started.md` on a clean machine.

---

