# Authentication (demo)

> **Status:** implemented. This goes **beyond SRS v2.0**, which puts login out of scope. It was added for the demo and for future role-based features.

## Capabilities
- Users sign in with **email and password** and get an access token valid for 60 minutes.
- Every user has exactly **one role**: `ADMIN`, `USER`, `APPROVER` or `STORE_KEEPER`.
- `GET /api/auth/me` returns the signed-in user.
- There is no self-registration. Users are seeded; admin user management comes later.

## Demo accounts (seeded locally only)
| Email | Password | Role |
|---|---|---|
| admin@ex.com | Admin@1234 | ADMIN |
| user1@ex.com | User1@1234 | USER |
| approver@ex.com | Approver@1234 | APPROVER |
| store@ex.com | Store@1234 | STORE_KEEPER |

Technical details: [security overview](../../technical/security/overview.md).
