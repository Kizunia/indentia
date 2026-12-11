# Indentia frontend

Next.js 16 (App Router, React 19), TypeScript, Tailwind 4, Zod, Vitest. It looks and behaves like the prototype (`indent-edi`) and is backed by the Spring API in [`../backend`](../backend). The browser never sees the JWT: Server Components and a same-origin proxy add it from an httpOnly cookie ([architecture](../docs/technical/architecture/frontend-structure.md)).

## Run
Start the backend first ([getting started](../docs/guides/getting-started.md)), then:
```bash
cp .env.example .env.local
npm ci
npm run dev          # http://localhost:3000
```
| Variable | Default | Meaning |
|---|---|---|
| `BACKEND_URL` | `http://localhost:8080` | Spring base URL (server side only) |
| `INDENTIA_DEV_SWITCHER` | `false` | Dev only: show the "Signed in as (dev)" role switcher. Hidden by default, ignored in production |
| `INDENTIA_DEV_AUTO_LOGIN` | `false` | Dev only: sign in as `dev-admin` when there is no cookie. Must be false in production |
| `SESSION_COOKIE_SECURE` | `false` | Secure session cookie. True in production |

In dev, **Signed in as (dev)** switches between the sample users. **Sign out** goes to `/login` (the demo accounts are in [getting started](../docs/guides/getting-started.md)); visiting a page again signs in as Dev Admin while the auto sign-in flag is on.

## Scripts
`npm run dev`, `build`, `start`, `lint`, `typecheck`, `test` (Vitest unit tests; no network or database). npm only.

## Structure
See [frontend-structure](../docs/technical/architecture/frontend-structure.md). Next.js 16 differs from older versions: read `node_modules/next/dist/docs/` before changing routing, cookies or the proxy (see `AGENTS.md`).
