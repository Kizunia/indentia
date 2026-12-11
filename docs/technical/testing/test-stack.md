# Test stack at a glance

| Layer | Tool | What it checks | Run |
|---|---|---|---|
| **Backend unit** | JUnit 5, AssertJ | Pure rules: access policy, numbering, version token, clock, config | `./mvnw test` |
| **Backend integration** | Spring Boot Test, MockMvc, Testcontainers (PostgreSQL 17) | Services and the REST API against a real database: roles, validation, errors, export | `./mvnw test` (needs Docker) |
| **Architecture and style** | ArchUnit, Spotless (Palantir) | Package coupling rules, formatting | `./mvnw -Pquality verify` |
| **Frontend unit** | Vitest | Helpers: formatting, schemas, API client, dev-login guards | `npm test` |
| **Static checks** | ESLint, TypeScript | Code quality and types | `npm run lint`, `npm run typecheck` |
| **End to end** | Playwright (Chromium) | The real product in a browser: sign in, full indent journey, roles, 375 px phone layout | `npm run e2e` |
| **Accessibility** | axe-core (inside Playwright) | WCAG 2.1 A/AA: no serious or critical issues | part of `npm run e2e` |
| **Security scan** | `npm audit` | Known vulnerable dependencies (CI fails on high) | `npm audit --omit=dev` |

## Numbers (latest run)
- Backend: **495** tests, all passing.
- Frontend unit: **106** tests, all passing.
- End to end: **29** tests (28 run by default, 1 opt-in), plus axe checks.

## CI (GitHub Actions)
Three jobs run on every push and pull request:
1. **backend**: `./mvnw -Pquality verify`
2. **frontend**: install, lint, typecheck, unit tests, build, audit
3. **e2e**: builds the Docker images, starts the stack, runs Playwright, uploads screenshots

More detail: [strategy](strategy.md) · [end-to-end tests](e2e.md)
