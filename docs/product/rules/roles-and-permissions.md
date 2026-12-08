# Roles and permissions

> Roles exist today. Permissions on Indent features are **proposed** and will be enforced as those features are built.

| Capability | USER | APPROVER | STORE_KEEPER | ADMIN |
|---|:-:|:-:|:-:|:-:|
| Sign in, view own profile | ✅ | ✅ | ✅ | ✅ |
| Create / edit own Draft Indents | ✅ | – | – | ✅ |
| View Indents | own | all | all | all |
| Submit Indent | ✅ | – | – | ✅ |
| Approve / reject (future) | – | ✅ | – | ✅ |
| Maintain Item Master and stock (future) | – | – | ✅ | ✅ |
| Manage users and master data (future) | – | – | – | ✅ |

## Adding a role
Roles are stored as text, so a new role needs no database change. See [adding a role](../../technical/security/adding-a-role.md).
