# Permissions

> Part of the [implementation plan](../README.md). Source of truth for the prototype is `indent-edi/` (read-only).


Roles: `DEPARTMENT_EMPLOYEE, DEPARTMENT_HEAD, PURCHASE_EMPLOYEE, STORE_EMPLOYEE, ADMIN`. Keep the legacy enum constants `USER, APPROVER, STORE_KEEPER` so that old rows still load, but give them **no** matrix entries (deny by default). Scopes: `none < own < department < all`; with several roles the widest wins (one role per user today).

| Role | view | create | edit | submit | delete | export | print |
|---|---|---|---|---|---|---|---|
| DEPARTMENT_EMPLOYEE | own | all | own | own | own | own | own |
| DEPARTMENT_HEAD | department | all | department | department | department | department | department |
| PURCHASE_EMPLOYEE | all | none | none | none | none | all | all |
| STORE_EMPLOYEE | all | none | none | none | none | all | all |
| ADMIN | all | all | all | all | all | all | all |

- `own`: `indent.created_by == user.email`. `department`: the header department or **any line's** department equals `user.departmentId` (no department → nothing).
- `can(user, action)` without an indent = the action is allowed on some indents (menus, buttons, list-level checks). With an indent, the scope is also checked.
- List, creators and export queries add the scope as a JPA Specification, so out-of-scope rows are never read.
- Out-of-scope or missing indent → `NOT_FOUND` (never reveal existence). Allowed scope but the action is not allowed → `FORBIDDEN`.
- `permissions` flags per indent: `canEdit = DRAFT && can(edit)`, `canSubmit = DRAFT && can(submit)`, `canDelete = DRAFT && can(delete)`, `canPrint = can(print)`.
- Port `indent-edi/client/lib/server/auth/permission-matrix.ts` and `authorize.ts` 1:1, and port `tests/unit/auth/authorize.test.ts` as a table-driven JUnit test.

