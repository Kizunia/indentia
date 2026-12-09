# Target architecture

> Part of the [implementation plan](../README.md). Source of truth for the prototype is `indent-edi/` (read-only).


## Overview

```
Browser
  │  (same origin; cookie "indentia_session", httpOnly)
  ▼
Next.js 16 (indentia/frontend, :3000)
  ├─ Server Components (pages) ──fetch + Bearer──┐
  ├─ /api/session/login|logout  (sets/clears cookie)
  ├─ /api/dev/session           (dev switcher; sets cookie)
  └─ /api/[...path] proxy ───────fetch + Bearer──┤
                                                 ▼
                         Spring Boot (indentia/backend, :8080)
                         Security (JWT) → Controller → Service → Repository
                                                 ▼
                                        PostgreSQL 17 (compose)
```

## Backend layout (`com.indentia.backend`)

Keep package-by-feature. Add the new code to the existing `indent` feature, to avoid package cycles (the entities already live there):

```
security/   + CurrentUser (record: id, email, name, role, departmentId), CurrentUserArgumentResolver (@CurrentUser param from JwtAuthenticationToken)
auth/       AuthService: adds JWT claims name, dept; + dev/DevSessionController (@Profile dev/test)
user/       Role (+5 prototype roles, legacy kept), User (+departmentId), seed/DemoUserSeeder (6 prototype users)
config/     + IndentProperties (@ConfigurationProperties "app.indent"), + DevSessionProperties if needed
common/     error/GlobalExceptionHandler (rewritten), exception/AppException + ErrorCode, web/RequestIdFilter
indent/
  access/   Action, Scope, PermissionMatrix (PROVISIONAL), AccessPolicy (scopeFor/can/authorize/allowedActions), AuthorizableIndent, IndentScopeSpecs (JPA Specifications)
  entity/   (existing; Indent: remove @UpdateTimestamp, add markUpdated, setRemark use; IndentDetail: setters already exist)
  enums/    IndentStatus (+display name, isEditable)
  repository/ (existing + JpaSpecificationExecutor on IndentRepository; queries below)
  service/  IndentCommandService, IndentQueryService, ItemSearchService (in ItemService), StockService (StockProvider), MetaService, NumberingService (adapted CodeGeneratorService), IndentMapper, UserDirectory (email→name via UserService)
  export/   IndentWorkbookWriter (POI SXSSF), ExportService
  dto/      request/response records (`contracts/api.md`)
  web/      IndentController, ItemController, StockController, MetaController, MeController, IndentExportController (package-private)
  seed/     SampleDataSeeder (@Profile dev/test, @ConditionalOnBooleanProperty app.seed.enabled)
demo/       DELETE in Phase 3 (move its role-gating test to real endpoints first)
```

The `indent` feature may call `user` through `UserService` only (coupling rule 3). `security` must not depend on any feature package (ArchUnit). The `indent.access` code never imports Spring Security.

## Frontend layout (`indentia/frontend`)

Created by copying `indent-edi/client` and then removing the server-side data layer:

```
app/
  layout.tsx, page.tsx (redirect /indents), error.tsx, not-found.tsx, forbidden/page.tsx
  login/page.tsx                      NEW (replaces not-signed-in for JWT)
  indents/page.tsx, indents/new/page.tsx, indents/[indentNumber]/page.tsx, indents/loading.tsx
  api/session/login/route.ts          NEW: POST {email,password} → Spring /api/auth/login → set cookie
  api/session/logout/route.ts         NEW: clear cookie
  api/dev/session/route.ts            NEW: GET/POST proxy to Spring dev session; POST sets cookie
  api/[...path]/route.ts              NEW: generic proxy to Spring /api/** with Bearer (streams bodies, keeps status, headers incl. Content-Disposition)
components/                           copied verbatim from the prototype, then the adaptations in Phase 4, task 6
lib/
  client/api.ts                       prototype apiFetch/apiDownload, error parsing adapted to ProblemDetail
  server/session.ts                   NEW: cookie read/write (cookies() is async in Next 16)
  server/backend.ts                   NEW: server-only backendFetch (Bearer, no-store, connection(), 401→/login, 403→/forbidden, 404→notFound())
  server/current-user.ts              NEW: cached getSession() → GET /api/me
  shared/                             prototype datetime.ts, format.ts, messages.ts, schemas/ (adapted: 3 decimals, string units, string version)
  types.ts                            the response types of `contracts/api.md` (was lib/services/types.ts)
middleware.ts (or proxy per Next 16 docs)  NEW: dev auto sign-in (Phase 4)
```

Removed from the copy: `prisma/`, `lib/db/`, `lib/services/`, `lib/server/auth/`, `lib/server/export/`, `lib/server/http/`, `lib/server/config.ts` (replace with a tiny frontend config: `BACKEND_URL`, `INDENTIA_DEV_AUTO_LOGIN`), `tests/integration/`, `scripts/`, the old `app/api/**` routes, `app/not-signed-in/`. Dependencies removed: `@prisma/client`, `prisma`, `exceljs`, `tsx`. Everything else (Tailwind 4, Zod, react-day-picker, date-fns, lucide-react, Vitest) stays at the prototype's versions.

## Request flows

- **Login:** `/login` form → `POST /api/session/login` (Next) → `POST {BACKEND}/api/auth/login` → `Set-Cookie: indentia_session=<jwt>; HttpOnly; SameSite=Lax; Path=/; Secure (prod); Max-Age=<expiry>` → redirect to `/indents`.
- **Page render:** a Server Component calls `backendFetch('/api/indents?…')`, which reads the cookie and sends `Authorization: Bearer`. A 401 redirects to `/login`.
- **Browser mutation or lookup:** `apiFetch('/api/indents/…')` → Next proxy → Spring. The same paths as the prototype, so client components barely change.
- **Dev switcher:** `GET /api/dev/session` lists the dev users and the current user; `POST {userId}` → Spring issues a token for that demo user without a password (dev/test profile only) → Next sets the cookie → `router.refresh()`.
- **Export:** `POST /api/indents/export` through the proxy; the `.xlsx` body and `Content-Disposition` are passed through unchanged.

---

