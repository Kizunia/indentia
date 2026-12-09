# 0011. Frontend: Next.js SSR with a BFF cookie
- Status: Accepted
- Date: 2026-12-09

## Context
The prototype uses Server Components and URL-driven filters (NFR-04). Indentia authenticates with a JWT.

## Decision
Next.js 16 in `frontend/`. The JWT is stored in an httpOnly cookie. Server Components call Spring with the Bearer token; the browser calls a Next proxy `/api/[...path]`. Login/logout/dev-session are Next route handlers. Dev auto sign-in as Dev Admin only when `INDENTIA_DEV_AUTO_LOGIN=true`.

## Consequences
The token never reaches browser JS. Supersedes the "Frontend: planned" note in the system overview.
