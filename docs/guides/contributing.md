# Contributing

## Branches and commits
- Branch from `main`: `feat/<topic>`, `fix/<topic>`, `docs/<topic>`, `chore/<topic>`.
- Use [Conventional Commits](https://www.conventionalcommits.org/): `feat(indent): add draft submission`.
- Keep PRs small: one feature or fix each.

## Code
- Follow the [coupling rules](../technical/architecture/coupling-rules.md) and the [backend structure](../technical/architecture/backend-structure.md).
- Schema changes go only through new Flyway migrations ([rules](../technical/database/migrations.md)).
- Never commit `.env` or other secrets.
- Format with `./mvnw spotless:apply` ([code style](code-style.md)).
- Before opening a PR, run `./mvnw -Pquality verify` (tests, [architecture rules](../technical/architecture/architecture-tests.md), formatting).
- Document new endpoints with OpenAPI annotations ([conventions](../technical/api/openapi.md#conventions-for-new-controllers)).

## Docs are part of the change ✅
A PR is not complete until the docs match the code. Check this list:

| You changed… | Update… |
|---|---|
| An endpoint | `technical/api/<feature>.md` |
| A table or migration | `technical/database/schema/<table>.md`, `database/overview.md`, `database/migrations.md` |
| Config, a profile or an env var | `technical/configuration/*`, `.env.example` |
| A new feature package | `FEATURE_PACKAGES` in `ArchitectureTest`, `architecture/backend-structure.md` |
| Security rules or roles | `technical/security/authorization.md`, `product/rules/roles-and-permissions.md` |
| A requirement implemented | `software-engineering/functional-requirements.md`, `traceability.md` |
| A significant decision | A new ADR in `technical/adr/` |
| A business rule or decision resolved | `product/rules/*`, `product/decisions/open-decisions.md` |

## Writing docs
- One topic per file, about 150 lines at most. Split a file when it grows.
- Put each file in the right section: product (business), software-engineering (requirements), technical (implementation), guides (how-to), audits (reviews).
- Use relative links, and add every new file to its section `README.md`.
