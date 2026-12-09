# ADR 0018: Container images and the `app` compose profile

Status: accepted (2026-12-09)

## Context
Phase 5 asks that a teammate can run the whole system from scratch. The default `compose.yaml` must keep working for developers who run the backend and frontend from their IDE.

## Decision
- One Dockerfile per app: `backend/Dockerfile` (JDK 25 build stage, JRE 25 run stage) and `frontend/Dockerfile` (Next.js `output: "standalone"`). Both run as a non-root user.
- `backend` and `frontend` services sit behind the compose profile `app`, so `docker compose up` still starts only PostgreSQL and Adminer.
- The containerised backend runs the **`dev` profile** with compose integration off, so the demo seeds and the dev switcher work. This is a demo stack, not production.
- The frontend refuses to start in production with `INDENTIA_DEV_AUTO_LOGIN=true` (`instrumentation.ts`).

## Consequences
- The images are not built or run in the sandbox that produced them (TLS-intercepting proxy); the equivalent jar and standalone builds were run on the host. First real image build must be confirmed on a normal network.
- Production needs its own deployment ([deployment](../infrastructure/deployment.md)).
