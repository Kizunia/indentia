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
| [0007](0007-prototype-parity-is-the-contract.md) | Prototype parity is the functional contract | Accepted |
| [0008](0008-roles-departments-permission-matrix.md) | Roles, user department and permission matrix | Accepted |
| [0009](0009-error-model.md) | Error model: ProblemDetail with code, fieldErrors and requestId | Accepted |
| [0010](0010-version-token-from-updated-at.md) | Version token derived from updated_at | Accepted |
| [0011](0011-frontend-ssr-bff-cookie.md) | Frontend: Next.js SSR with a BFF cookie | Accepted |
| [0012](0012-created-by-stores-email.md) | created_by stores the creator's email | Accepted |
| [0013](0013-excel-export-apache-poi.md) | Excel export with Apache POI | Accepted |
| [0014](0014-closed-error-catalogue.md) | Closed error catalogue also covers framework errors | Accepted |
| [0015](0015-ordered-seeders-and-department-directory.md) | Ordered seeders and the DepartmentDirectory seam | Accepted |
| [0016](0016-write-lock-rereads-the-row.md) | The write lock re-reads the row instead of refreshing it | Accepted |
| [0017](0017-export-temp-file-then-stream.md) | Export: write a temp file first, then stream it | Accepted |
| [0018](0018-container-images-and-profile-app.md) | Container images and the `app` compose profile | Accepted |
| [0019](0019-dev-switcher-hidden-by-default.md) | The dev role switcher is hidden by default | Accepted |
| [0020](0020-selectable-page-size.md) | Users choose the page size of the indent list | Accepted |

## Template
```markdown
# NNNN. Title
- Status: Proposed | Accepted | Superseded by NNNN
- Date: YYYY-MM-DD

## Context
## Decision
## Consequences
```
