# Phase 1: access policy and sample data

## Access policy (`indent.access`)
`Action`, `Scope`, `PermissionMatrix` (the contract table, provisional), `AccessPolicy` (`scopeFor`, `can`, `authorize`, `allowedActions`, `permissionsFor`), `IndentPermissions` (per-indent flags) and `IndentScopeSpecs` (scope as JPA Specification; department = header OR any line). `IndentRepository` gained `JpaSpecificationExecutor`. Out-of-scope → `NOT_FOUND`; allowed scope but not the action → `FORBIDDEN`. See [authorization](../technical/security/authorization.md).

## Seeders (`indent.seed`, `user.seed`)
| Order | Class | Seeds |
|---|---|---|
| 10 | `ReferenceDataSeeder` | 5 departments, 4 indent types, 28 items, 28 stock rows |
| 20 | `DemoUserSeeder` | 6 users with departments |
| 30 | `SampleIndentSeeder` | 18 Indents (34 lines) copied from the prototype's sample data, `SampleData` holds the values |

All run only in dev/test with `app.seed.enabled=true` and are idempotent (Indents keyed by date + time + creator; numbers come from the daily counter). Draft samples become `DRAFT`, every other status becomes `SUBMITTED`.
