# Adding a role

Roles are stored as `VARCHAR(50)`, so **no database migration is needed**.

1. Add the constant to `user/Role.java`, e.g. `AUDITOR`.
2. Grant it access in `security/SecurityConfig.java`, e.g. `.requestMatchers("/api/audit/**").hasRole("AUDITOR")`.
3. Optionally add a demo user in `user/seed/DemoUserSeeder.java`.
4. Add a test case to `AuthFlowIntegrationTest.roleGating`.
5. Update the docs:
   - [roles-and-permissions](../../product/rules/roles-and-permissions.md)
   - [authorization](authorization.md)
   - [features/authentication](../../product/features/authentication.md), if seeded

**Renaming or removing** a role *does* need a data migration that updates the existing `users.role` values.
