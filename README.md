# Indentia

Indentia is the Organize Indent System. Departments use it to raise **Indents** (requests for materials) and to see current stock while doing so. Indents are saved as Drafts, submitted for approval, searched, exported and printed.

| Part | Path | Status |
|---|---|---|
| Backend API (Spring Boot 4, Java 25) | [`backend/`](backend/) | Phases 1 to 3 of the [plan](docs/plan/README.md) done: JWT auth, roles, domain services, REST API, Excel export |
| Database (PostgreSQL 17) | [`compose.yaml`](compose.yaml) | Running in Docker Compose |
| Frontend (Next.js 16) | [`frontend/`](frontend/) | Phase 4 done: the prototype UI on the Spring API (login, BFF cookie, dev switcher) |

**Start here:** [Getting started](docs/guides/getting-started.md) · [Documentation](docs/README.md)
