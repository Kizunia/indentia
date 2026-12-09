# 0015. Ordered seeders and the DepartmentDirectory seam
- Status: Accepted
- Date: 2026-12-09

## Context
Phase 1 seeds reference data, demo users (who need a department) and sample Indents (who need users and items). The `user` package needs department lookups, while `indent` already depends on `user`; a direct dependency would create a package cycle forbidden by the coupling rules.

## Decision
- Three `ApplicationRunner` seeders run in order: `ReferenceDataSeeder` (10), `DemoUserSeeder` (20), `SampleIndentSeeder` (30). All are `@Profile({"dev","test"})` and `@ConditionalOnBooleanProperty("app.seed.enabled")`, and idempotent. Sample Indents are keyed by date + time + creator.
- `user.DepartmentDirectory` is an interface owned by `user`; `indent.service.DepartmentLookupService` implements it, so dependencies point from `indent` to `user` only.

## Consequences
- Seeding is safe to repeat; prod never seeds.
- The plan named a single `SampleDataSeeder`; the plan allowed ordered runners, so three smaller classes were used.
