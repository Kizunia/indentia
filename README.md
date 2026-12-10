# Indentia

Indentia is the Organize Indent System. Departments use it to raise **Indents** (requests for materials) and to see current stock while doing so. Indents are saved as Drafts, submitted for approval, searched, exported and printed.

| Part | Path | Status |
|---|---|---|
| Backend API (Spring Boot 4, Java 25) | [`backend/`](backend/) | Done (plan phases 1 to 3): JWT auth, roles, domain services, REST API, Excel export. Dockerfile included |
| Database (PostgreSQL 17) | [`compose.yaml`](compose.yaml) | Running in Docker Compose |
| Frontend (Next.js 16) | [`frontend/`](frontend/) | Done (plan phase 4): the prototype UI on the Spring API (login, BFF cookie, dev switcher). Dockerfile included |
| Delivery (plan phase 5) | [`.github/workflows/ci.yml`](.github/workflows/ci.yml), `docker compose --profile app` | Parity audit with no open fail, security pass, Next.js 16.5.1, CI written. E2E suite (28 Playwright tests + axe) and a [user manual](docs/guides/user-manual/README.md) added. CI green. Open: live side-by-side with the prototype |

**Start here:** [User manual](docs/guides/user-manual/README.md) · [Getting started](docs/guides/getting-started.md) · [Documentation](docs/README.md)
