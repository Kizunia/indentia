# Adding a role

Roles are stored as `VARCHAR(50)`, so **no database migration is needed**.

1. Add the constant to `user/Role.java`, e.g. `AUDITOR`.
2. Add its row to `indent/access/PermissionMatrix.java` (no row = deny by default) and extend `AccessPolicyTest`.
3. Grant route access in `security/SecurityConfig.java` if needed.
4. Optionally add a demo user in `user/seed/DemoUsers.java`, and a case in `RoleTest`.
5. Update the docs:
   - [roles-and-permissions](../../product/rules/roles-and-permissions.md)
   - [authorization](authorization.md)
   - [permissions contract](../../plan/contracts/permissions.md)
   - [features/authentication](../../product/features/authentication.md), if seeded

**Renaming or removing** a role *does* need a data migration that updates the existing `users.role` values.
