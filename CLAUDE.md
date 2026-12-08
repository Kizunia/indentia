# Indentia: notes for AI assistants and contributors

- Monorepo: `backend/` (Spring Boot 4.1, Java 25, Maven), `compose.yaml` (MySQL 8.4 + Adminer), `frontend/` (not started), `docs/`.
- Git remotes: work against `origin` only. **Ignore `upstream`** (the old Kibootia fork); never push to it or fetch from it.
- Backend is packaged by feature under `com.indentia.backend`. Follow `docs/technical/architecture/coupling-rules.md`.
- Schema changes only through new Flyway migrations in `backend/src/main/resources/db/migration`. Never edit merged migrations.
- Secrets live in the root `.env` (git-ignored). Mirror every new variable in `.env.example`.
- Tests: `cd backend && ./mvnw test` (needs Docker for Testcontainers).

## Docs must stay current
Every code change updates the matching docs in the same change. Use the checklist in `docs/guides/contributing.md`.
- Keep docs split into small, single-topic files (~150 lines max) in the correct section: `product/`, `software-engineering/`, `technical/`, `guides/`, `audits/`.
- Record significant decisions as a new ADR in `docs/technical/adr/`.
- Update `docs/software-engineering/traceability.md` when a requirement is implemented.
