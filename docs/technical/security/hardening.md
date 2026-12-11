# Hardening checklist (Phase 5)

What was checked before delivery and where it is enforced.

| Check | Result | Where |
|---|---|---|
| Session cookie `indentia_session`: httpOnly, SameSite=Lax, `Secure` when `SESSION_COOKIE_SECURE=true`, Max-Age = token expiry | ✅ Browser check: not readable by JS, no token in `document.cookie`, storage or HTML | `frontend/lib/server/session.ts` |
| Preference cookie `indentia_page_size`: holds only 10, 20 or 50; httpOnly, SameSite=Lax. The Server Action checks both of its arguments and only redirects to the indent list | ✅ Unit test | `frontend/app/indents/actions.ts` |
| Dev session impossible in prod (backend) | ✅ `/api/dev/session` is 404 | `DevSessionAbsentInProdIntegrationTest` |
| Dev role switcher hidden by default, never in prod | ✅ needs `INDENTIA_DEV_SWITCHER=true` and a non-production build; the frontend route answers 404 otherwise | `lib/dev-auto-login.ts`, `AppNav.tsx`, `app/api/dev/session`, unit tests |
| Dev auto sign-in impossible in prod (frontend) | ✅ the production server refuses to start with `INDENTIA_DEV_AUTO_LOGIN=true`; `proxy.ts` also checks `NODE_ENV` | `instrumentation.ts`, `lib/dev-auto-login.ts`, `tests/unit/server/dev-auto-login.test.ts` |
| No stack traces or exception text in prod responses | ✅ `server.error.include-stacktrace: never`, `include-message: never`; all errors are ProblemDetail with a closed code set | `application-prod.yml`, [ADR 0014](../adr/0014-closed-error-catalogue.md) |
| Browser never sees the token or Spring | ✅ BFF: cookie in, `Authorization: Bearer` out; proxy allow-list (`indents`, `items`, `stock`, `meta`, `me`) | [frontend structure](../architecture/frontend-structure.md) |
| Dependencies | ✅ `npm audit --omit=dev`: 0 vulnerabilities after upgrading Next.js 16.x to **16.5.1** (was 1 critical in Next, 1 high in `sharp`) and `npm audit fix`; CI fails on high or worse | `frontend/package.json`, `ci.yml` |
| Containers run as non-root | ✅ both Dockerfiles | `backend/Dockerfile`, `frontend/Dockerfile` |
| Secrets | ✅ only in the git-ignored `.env`; compose refuses to start without `JWT_SECRET` and `POSTGRES_PASSWORD` | `compose.yaml`, `.env.example` |

Open: login rate limiting and lockout, admin user management, token refresh (see the [audit](../../audits/2026-12-08-initial-backend-audit.md) follow-ups).
