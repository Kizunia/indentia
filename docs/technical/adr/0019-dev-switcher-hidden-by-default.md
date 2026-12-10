# ADR 0019: The dev role switcher is hidden by default

Status: accepted (2026-12-10). Refines R6 / DEC-003 of the plan (a dev-only "Signed in as (dev)" switcher).

## Context
The switcher signs in as a demo user without a password. It was shown whenever the backend had the dev session endpoint. With real sign-in now working, it confused people: after a real login it could show a different user than the one signed in.

## Decision
- Real sign-in (`/login`, email and password) is the only default way in, in every environment.
- The switcher appears only when `INDENTIA_DEV_SWITCHER=true` **and** the frontend is not a production build. Without the flag, the frontend route `/api/dev/session` answers 404.
- `INDENTIA_DEV_AUTO_LOGIN` is also off by default (`frontend/.env.example`).
- The backend dev session endpoint is unchanged (dev/test profiles only, 404 in prod).

## Consequences
- Demos and screenshots show the real login. Switching roles quickly is opt-in for developers.
- A deliberate difference from the prototype, whose switcher was always on in dev. The parity checklist items for the switcher apply when the flag is on.
