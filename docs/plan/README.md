# Implementation plan: prototype → Indentia

Goal: re-implement the working prototype `indent-edi/` as Indentia (Spring Boot backend + Next.js frontend) **without changing any functional feature**. File paths inside this folder are relative to `docs/plan/`.

Start with [rules.md](rules.md), then [reference/current-state.md](reference/current-state.md). The whole plan in one file (the original): `<project root>/docs/IMPLEMENTATION-PLAN.md`.

## Phases (do in order, each ends with an exit gate)
| # | Phase | Outcome |
|---|---|---|
| 1 | [Foundation](phases/phase-1-foundation.md) | Roles, user department (V4), dev session, error model, config, access policy, sample data, docs truth pass |
| 2 | [Domain services](phases/phase-2-domain-services.md) | Every prototype rule on the V2 schema, proven by integration tests |
| 3 | [REST API](phases/phase-3-rest-api.md) | Full endpoint contract, Excel export (POI), route-level tests |
| 4 | [Frontend port](phases/phase-4-frontend.md) | Next.js SSR + BFF cookie, prototype UI copied with a short list of adaptations |
| 5 | [Verification](phases/phase-5-verification.md) | Parity audit, security pass, Docker, CI, final docs |

## Contracts
[API](contracts/api.md) · [Permissions](contracts/permissions.md) · [Errors](contracts/errors.md) · [Validation](contracts/validation.md) · [Domain rules](contracts/domain-rules.md) · [Excel export](contracts/export.md) · [Configuration](contracts/configuration.md)

## Reference
[Current state](reference/current-state.md) · [Schema mapping and lost features](reference/schema-mapping.md) · [Target architecture](reference/architecture.md) · [Requirement coverage](reference/requirement-coverage.md) · [Prototype index](reference/prototype-index.md)

## Checks and risks
[Parity checklist](parity-checklist.md) · [Risks](risks.md)

## Technical decisions
Recorded as ADRs: [0007](../technical/adr/0007-prototype-parity-is-the-contract.md) parity, [0008](../technical/adr/0008-roles-departments-permission-matrix.md) roles and permissions, [0009](../technical/adr/0009-error-model.md) errors, [0010](../technical/adr/0010-version-token-from-updated-at.md) version token, [0011](../technical/adr/0011-frontend-ssr-bff-cookie.md) frontend, [0012](../technical/adr/0012-created-by-stores-email.md) created_by, [0013](../technical/adr/0013-excel-export-apache-poi.md) Excel. Schema consequences: [schema-constraints](../product/decisions/schema-constraints.md).
