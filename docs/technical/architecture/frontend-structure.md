# Frontend structure

`frontend/` is the prototype client with its server data layer replaced by calls to Spring (R7: SSR + BFF cookie).

```
frontend/
├── instrumentation.ts        startup guard: refuses INDENTIA_DEV_AUTO_LOGIN=true in production
├── proxy.ts                  dev auto sign-in (Next 16 "proxy", the renamed middleware)
├── app/
│   ├── layout.tsx, page.tsx (→ /indents), error.tsx, not-found.tsx, forbidden/
│   ├── login/                /login page (heading "You are not signed in" when redirected)
│   ├── indents/              list, new, [indentNumber] (Server Components)
│   └── api/
│       ├── session/login|logout   set / clear the httpOnly cookie
│       ├── dev/session            dev switcher (404 unless `INDENTIA_DEV_SWITCHER=true`; Spring also answers 404 outside dev/test)
│       └── [...path]              proxy to Spring (indents, items, stock, meta, me)
├── components/               prototype components, adapted (units are strings, version is a string)
├── lib/
│   ├── client/api.ts         apiFetch / apiDownload; parses ProblemDetail
│   ├── server/               config, session (cookie), backend (backendFetch, guarded), current-user (getSession, can)
│   ├── shared/               datetime, format, messages, schemas (3 decimals, string units)
│   └── types.ts              response types of the API contract
└── tests/unit/               Vitest
```

## Rules
- **Cookie:** `indentia_session`, httpOnly, SameSite=Lax, `Secure` in production, Max-Age from the token expiry. Only route handlers and `proxy.ts` set it (a page cannot). The browser's cookies are never forwarded to Spring.
- **Page size:** `indentia_page_size` remembers "Rows per page" (10, 20, 50) in this browser for a year. The Server Action `app/indents/actions.ts` sets it and the list page reads it ([ADR 0020](../adr/0020-selectable-page-size.md)).
- **Pages** call `backendFetch` (Bearer from the cookie, `no-store`, `connection()`), so nothing about a user is cached. `guarded()` maps 401 → `/login?expired=1`, 403 → `/forbidden`, 404 → `notFound()`; anything else reaches `error.tsx`.
- **Proxy `/api/[...path]`:** only `indents`, `items`, `stock`, `meta`, `me`. It forwards method, query and body, streams the response and copies only `Content-Type`, `Content-Disposition`, `Content-Length`, `X-Request-Id`. The `.xlsx` export passes through unchanged.
- **Session:** `getSession()` (React `cache`) calls `GET /api/me`; `can(session, "indent.edit")` checks the returned `actions`. The server still checks every request.
- **Dev auto sign-in:** `proxy.ts` calls Spring's dev session for `dev-admin` when the flag is on (and `NODE_ENV` is not production, `lib/dev-auto-login.ts`) and there is no cookie, and hands the cookie to the page it is about to render. The matcher skips `/api`, static files, `/login` and `/forbidden`.
- **Errors:** `lib/client/api.ts` turns a ProblemDetail (`code`, `detail`, `fieldErrors`, `requestId`) into `ApiError`; the old `{error}` shape is still accepted.
