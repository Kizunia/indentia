# Architecture Decision Records

An ADR records one significant decision. ADRs are **immutable** once accepted. To change a decision, write a new ADR that supersedes the old one.

| # | Title | Status |
|---|---|---|
| [0001](0001-package-by-feature.md) | Package by feature | Accepted |
| [0002](0002-jwt-hs256-access-token-only.md) | JWT (HS256), access token only | Accepted |
| [0003](0003-role-as-varchar-column.md) | Single role stored as VARCHAR | Accepted |
| [0004](0004-flyway-for-schema-migrations.md) | Flyway owns the schema | Accepted |
| [0005](0005-palantir-java-format.md) | Palantir Java Format via Spotless (warn-only) | Accepted |
| [0006](0006-dev-prod-profiles.md) | dev/prod profiles, YAML config, Docker Compose integration | Accepted |

## Template
```markdown
# NNNN. Title
- Status: Proposed | Accepted | Superseded by NNNN
- Date: YYYY-MM-DD

## Context
## Decision
## Consequences
```
