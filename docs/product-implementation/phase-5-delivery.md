# Phase 5: delivery

What was added to verify, harden and ship. Plan: [phase 5](../plan/phases/phase-5-verification.md). Results: [verification](phase-5-verification.md).

## Security and hardening
- **Next.js 16.5.1** (from 16.x with a critical advisory) and `eslint-config-next`; `npm audit fix` for `sharp`. `npm audit --omit=dev` reports 0.
- **Dev auto sign-in guard:** `frontend/lib/dev-auto-login.ts` (`devAutoLoginEnabled`, `assertDevAutoLoginSafe`), called from `instrumentation.ts` at startup and from `proxy.ts`. `NODE_ENV=production` plus `INDENTIA_DEV_AUTO_LOGIN=true` stops the server with a clear message.
- Checklist and evidence: [hardening](../technical/security/hardening.md).

## Containers
- `backend/Dockerfile`, `frontend/Dockerfile` (`output: "standalone"` in `next.config.ts`), `.dockerignore` files.
- `compose.yaml`: services `backend` and `frontend` in profile `app`. See [Docker Compose](../technical/infrastructure/docker-compose.md) and [ADR 0018](../technical/adr/0018-container-images-and-profile-app.md).

## CI
`.github/workflows/ci.yml`: backend `./mvnw -Pquality verify`; frontend `npm ci`, lint, typecheck, test, build, `npm audit`. Per the plan the product owner decides about publishing it; it was committed because the project owner asked for everything to be pushed.

## Fix found by the parity pass
`.table-scroll` got `position: relative` so `sr-only` spans no longer widen the page at 375 px (`app/globals.css`).

## Docs
Parity audit, hardening, deployment, demo script, FR/UC statuses, traceability, root README.
