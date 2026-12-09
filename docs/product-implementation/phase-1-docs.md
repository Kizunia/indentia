# Phase 1: documentation

## Truth pass
Every stale MySQL reference now says PostgreSQL 17: `README.md`, `CLAUDE.md`, `non-functional-requirements.md`, `deployment.md`, `technical/README.md`, ADRs 0003 and 0006, `testing/strategy.md`, `request-lifecycle.md`, `tech-stack.md`, `system-overview.md`, `assumptions-and-constraints.md`, `environment-variables.md` (now `POSTGRES_PASSWORD` and the new `app.indent.*` variables).

## Parity docs
ADRs 0007 to 0013 and `schema-constraints.md` were reviewed and already matched the plan; they are unchanged. Two new ADRs record Phase 1 decisions: [0014](../technical/adr/0014-closed-error-catalogue.md) and [0015](../technical/adr/0015-ordered-seeders-and-department-directory.md).

## Product docs moved to prototype behaviour
Business rules (BR-09 duplicates blocked, BR-11 adds Department, BR-12, BR-13 exact-first search, BR-14 stock warning, new BR-16 scope), validation rules, [roles and permissions](../product/rules/roles-and-permissions.md) (five-role matrix), indent lifecycle (Remark editable in Draft, Save & Submit is one transaction), master data (no inline item creation), item management, current stock ("Not available"), search and filter, authentication (six demo accounts, dev session), and open decisions.

## Technical docs
`users` schema and migrations (V4), authorization, adding a role, JWT claims, error handling, auth API, demo API, application config, backend structure, testing strategy, getting started, traceability.
