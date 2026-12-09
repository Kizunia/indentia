# Roles and permissions

> Source of truth: [permissions contract](../../plan/contracts/permissions.md). Implemented in Phase 1 by `indent.access.AccessPolicy`; the matrix is **provisional** until the company confirms it.

Scopes: `none < own < department < all`. `own` = created by the user; `department` = the header or any line belongs to the user's department.

| Role | view | create | edit | submit | delete | export | print |
|---|---|---|---|---|---|---|---|
| DEPARTMENT_EMPLOYEE | own | all | own | own | own | own | own |
| DEPARTMENT_HEAD | department | all | department | department | department | department | department |
| PURCHASE_EMPLOYEE | all | none | none | none | none | all | all |
| STORE_EMPLOYEE | all | none | none | none | none | all | all |
| ADMIN | all | all | all | all | all | all | all |

- Legacy roles `USER`, `APPROVER`, `STORE_KEEPER` still load but have **no** permissions (deny by default).
- An Indent outside the user's view scope is reported as **not found**, never as forbidden.
- Edit, submit and delete additionally require the Indent to be a Draft.

## Adding a role
Roles are stored as text, so a new role needs no database change. See [adding a role](../../technical/security/adding-a-role.md).
