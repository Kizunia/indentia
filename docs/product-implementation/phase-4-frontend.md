# Phase 4: frontend

Plan: [phase-4-frontend](../plan/phases/phase-4-frontend.md). Structure: [frontend-structure](../technical/architecture/frontend-structure.md). Verification: [phase-4-verification](phase-4-verification.md).

## What was built
| Task | Result |
|---|---|
| 1 Scaffold | `indent-edi/client` copied to `frontend/` without Prisma, ExcelJS, tsx, `lib/db`, `lib/services`, the old server auth/http/export code, `app/api`, `not-signed-in`, integration tests and the `db:*` scripts. `package.json` is `indentia-frontend`; npm only; `AGENTS.md`/`CLAUDE.md` kept |
| 2 Next.js 16 docs | Read `cookies`, `proxy`, `connection`, route handlers before coding |
| 3 Session and BFF | `lib/server/{config,session,backend,current-user}.ts`; routes `api/session/login|logout`, `api/dev/session`, `api/[...path]` |
| 4 Login | `/login` (plain 401 message "Email or password is incorrect."), dev auto sign-in in `proxy.ts`, **Sign out** under the user label |
| 5 Pages | List, new and detail pages use `backendFetch`; `getSession()`/`can()` replace the old user and permission helpers |
| 6 Adaptations | `api.ts` ProblemDetail parsing; types (`version` string, `unit` string, `Meta.units`, `defaultUnit`, `StatusRef` by code); `draft.ts`, unit selects, FilterBar (`status`), 3-decimal quantity; version URL-encoded on DELETE |
| 7 Tests | Ported `shared/*` and the `draft.ts` parts of `pure.test.ts`; new `client/api.test.ts` |
| 8 Docs | frontend README, frontend-structure, system overview, getting started, environment variables |

## Decisions and deviations
- Dev auto sign-in lives in `proxy.ts` because a Server Component cannot set a cookie.
- The `/api` proxy is an allow-list (`indents`, `items`, `stock`, `meta`, `me`); login and the dev session have their own handlers.
- The "New item" path (`newItem`) is removed from `draft.ts` and the line schema: the backend does not create items.
- `app/login` shows "You are not signed in" only when redirected (`?expired=1`), otherwise "Sign in".
- With the auto sign-in flag on, signing out and opening a page signs in as Dev Admin again; `/login` itself never auto-signs in.
