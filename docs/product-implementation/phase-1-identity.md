# Phase 1: identity

- **V4** `V4__add_user_department.sql`: `users.department_id` BIGINT, FK `fk_users_department` to `department_master(id)` ON DELETE RESTRICT, index `ix_users_department_id`. V1 to V3 untouched.
- **Roles:** `Role` has the five prototype roles plus legacy `USER`, `APPROVER`, `STORE_KEEPER` (kept so old rows load; no permissions). `Role.fromName` is exact-match.
- **User:** `departmentId` on `User` and `UserResponse`; `AppUserPrincipal` carries full name and department.
- **JWT claims:** `sub`=email, `role`, `uid`, `name`, `dept` (omitted when null), built in `AuthService.issueToken`. See [jwt](../technical/security/jwt.md).
- **CurrentUser:** record resolved into controller parameters by `CurrentUserArgumentResolver` (registered in `CurrentUserWebConfig`). `security` does not depend on feature packages.
- **Dev session:** `auth.dev` (`DevSessionController`, `DevSessionService`, DTOs), `@Profile({"dev","test"})`, so it is a 404 in prod. Six users from the plan, default `dev-admin`. `DemoUsers` is the single source for ids, labels, emails and passwords; `DemoUserSeeder` and the session service both use it.
- **Department seam:** `user.DepartmentDirectory` is implemented by `indent.service.DepartmentLookupService` to avoid a `user`↔`indent` cycle ([ADR 0015](../technical/adr/0015-ordered-seeders-and-department-directory.md)).
